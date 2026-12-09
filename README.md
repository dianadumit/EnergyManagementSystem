# Energy Management System

A distributed web application for monitoring the energy consumption of smart devices.
Clients see their devices' hourly consumption and get an instant alert when a device goes over its limit.
Administrators manage users, devices and assignments, and answer clients in a live support chat.

The backend is split into Spring Boot microservices that talk over REST and RabbitMQ.
A Traefik API gateway sits in front of them, and the whole system runs with a single `docker compose up`.

---

## Contents

- [Features](#features)
- [Tech stack](#tech-stack)
- [Architecture](#architecture)
- [How the main flows work](#how-the-main-flows-work)
- [Repository layout](#repository-layout)
- [Getting started](#getting-started)
- [Services, ports and URLs](#services-ports-and-urls)
- [API overview](#api-overview)
- [Messaging (RabbitMQ)](#messaging-rabbitmq)
- [Known limitations](#known-limitations)

---

## Features

**Authentication**
- Login with username and password, using JWT access tokens that expire after 1 hour.
- Passwords are stored as BCrypt hashes.
- Each role gets its own interface: `ADMIN` or `CLIENT`.

**Administrator**
- Create, edit and delete users.
- Create, edit and delete devices, each with a maximum hourly consumption.
- Assign devices to clients and remove assignments.
- Chat live with any client.

**Client**
- See the devices assigned to them.
- Pick a day and view hourly consumption as a line or bar chart.
- Get a real-time notification when a device exceeds its limit.
- Chat with support. Messages that start with `auto:` are answered by a rule-based chatbot.

**System**
- A Python simulator acts as a smart meter and sends readings through RabbitMQ.
- Services keep their own copies of shared data (users, devices) in sync through RabbitMQ events.

---

## Tech stack

| Area | Technologies |
|---|---|
| Backend | Java 21, Spring Boot 3, Spring Data JPA / Hibernate, Maven |
| Security | JWT (jjwt), BCrypt, Traefik ForwardAuth |
| Messaging | RabbitMQ (topic exchange and queues) |
| Real time | WebSocket, STOMP, SockJS |
| Databases | PostgreSQL 16, one database per service |
| Frontend | React 19, React Router, Bootstrap / Reactstrap, Recharts, React Toastify |
| Gateway / web server | Traefik (reverse proxy, API gateway), NGINX (serves the React build) |
| Simulator | Python 3.11, pika |
| Infrastructure | Docker, Docker Compose |
| API docs | Swagger / OpenAPI (springdoc) |

---

## Architecture

### Deployment diagram

Everything runs as Docker containers on one host, in the `ems-network` bridge network.
Each box shows the container name and the port it listens on inside that network.

```mermaid
flowchart LR
    Browser(["Browser<br/>localhost:80"])

    subgraph host["Docker host · network ems-network"]
        direction LR

        Traefik["<b>traefik</b><br/>API gateway<br/>:80 · dashboard :8080"]
        Frontend["<b>frontend</b><br/>NGINX + React<br/>:80"]

        subgraph services["Spring Boot microservices"]
            direction TB
            Auth["<b>auth-service</b><br/>:8083"]
            User["<b>user-service</b><br/>:8081"]
            Device["<b>device-service</b><br/>:8082"]
            Monitoring["<b>monitoring-service</b><br/>:8084"]
            WS["<b>websocket-service</b><br/>:8085"]
        end

        subgraph dbs["PostgreSQL 16 · :5432"]
            direction TB
            AuthDB[("auth-db")]
            UserDB[("user-db")]
            DeviceDB[("device-db")]
            MonDB[("monitoring-db")]
        end

        Rabbit{{"<b>rabbitmq</b><br/>AMQP :5672<br/>UI :15672"}}
        Sim["<b>device-simulator</b><br/>Python"]
    end

    Browser --> Traefik
    Traefik -->|"/"| Frontend
    Traefik -->|"/api/auth"| Auth
    Traefik -->|"/api/users"| User
    Traefik -->|"/api/devices"| Device
    Traefik -->|"/api/monitoring"| Monitoring
    Traefik -->|"/ws"| WS

    Auth --- AuthDB
    User --- UserDB
    Device --- DeviceDB
    Monitoring --- MonDB

    Auth -.-> Rabbit
    User <-.-> Rabbit
    Device <-.-> Rabbit
    Monitoring <-.-> Rabbit
    Rabbit -.-> WS
    Sim -.-> Rabbit

    classDef gateway fill:#fff4e6,stroke:#e8590c,color:#1a1a1a
    classDef web fill:#e6fcf5,stroke:#0ca678,color:#1a1a1a
    classDef svc fill:#e7f5ff,stroke:#1c7ed6,color:#1a1a1a
    classDef db fill:#ebfbee,stroke:#2f9e44,color:#1a1a1a
    classDef mq fill:#f3f0ff,stroke:#7048e8,color:#1a1a1a
    classDef client fill:#f8f9fa,stroke:#495057,color:#1a1a1a

    class Browser client
    class Traefik gateway
    class Frontend web
    class Auth,User,Device,Monitoring,WS svc
    class AuthDB,UserDB,DeviceDB,MonDB db
    class Rabbit,Sim mq

    linkStyle 0,1,2,3,4,5,6 stroke:#e8590c,stroke-width:2px
    linkStyle 7,8,9,10 stroke:#2f9e44,stroke-width:2px
    linkStyle 11,12,13,14,15,16 stroke:#7048e8,stroke-width:1.5px
```

**Legend:** orange = HTTP through Traefik · green = JDBC to the service's own database · dashed purple = AMQP messages through RabbitMQ.

Traefik also checks every protected `/api` request with AuthMS (`GET /auth/validate`, ForwardAuth) before forwarding it, and `/api/devices` covers `/api/user-devices` too.
Ports published on the host are listed in [Services, ports and URLs](#services-ports-and-urls).
Named Docker volumes keep data between restarts: one for each database (`ems_user_data`, `ems_device_data`, `ems_auth_data`, `ems_monitoring_data`) and `ems_rabbitmq_data` for the broker.

### Components

| Component | Responsibility | Database |
|---|---|---|
| **AuthMS** | Registration, login, issuing and validating JWTs; publishes `user.created` | `authdb` |
| **UserMS** | User CRUD (username, email, role) | `userdb` |
| **DeviceMS** | Device CRUD and user–device assignments | `devicedb` |
| **MonitoringMS** | Turns readings into hourly totals, detects overconsumption, serves consumption history | `monitoringdb` |
| **WebSocketMS** | Pushes alerts to the browser, routes support chat, runs the chatbot | none |
| **Device Simulator** | Generates a day of smart meter readings for one device | none |
| **Traefik** | Single entry point: routes traffic and checks JWTs for protected APIs | none |
| **Frontend** | React app served by NGINX | none |
| **LoadBalancerMS** | Spreads readings across several MonitoringMS replicas; *work in progress, disabled in Compose* | none |

---

## How the main flows work

### 1. Request and authentication
1. The browser sends a request with `Authorization: Bearer <token>` to `http://localhost/api/...`.
2. Traefik strips the `/api` prefix and, for protected routes, calls `AuthMS /auth/validate` (ForwardAuth).
3. If the token is valid, Traefik forwards the request to the right service.

### 2. Data synchronization
1. When an admin creates a user, AuthMS saves the credentials and publishes `user.created`.
2. UserMS and DeviceMS consume the event and store their own copy of the user.
3. When a device is created, updated or deleted, DeviceMS publishes `device.*` events.
4. MonitoringMS keeps a local copy of each device and its consumption limit.

### 3. Consumption monitoring
1. The simulator sends `{ timestamp, deviceId, userId, measurementValue }` to `data_collection_queue`.
2. MonitoringMS adds each reading to the total for that device, day and hour.
3. The client opens a device and picks a date, and the chart loads `GET /api/monitoring/{deviceId}/{yyyy-MM-dd}`.

### 4. Overconsumption alerts
1. If a reading is above the device's limit, MonitoringMS publishes an `overconsumption.alert` event.
2. WebSocketMS receives it and sends it to `/topic/alerts/{userId}`.
3. The client's **My Devices** page shows a notification immediately.

### 5. Support chat
1. Client and admin connect to `/ws` (STOMP over SockJS) and send messages to `/app/chat.send`.
2. Client messages go to the admin queue `/queue/chat.admin.{adminId}`, and admin replies go to `/queue/chat.client.{clientId}`.
3. Client messages that start with `auto:` are answered by the chatbot instead of the admin.

---

## Repository layout

```
EnergyManagementSystem/
├── README.md               ← this file
├── backend/
│   ├── AuthMS/             authentication service
│   ├── UserMS/             user service
│   ├── DeviceMS/           device and assignment service
│   ├── MonitoringMS/       consumption monitoring service
│   ├── WebSocketMS/        alerts, chat and chatbot
│   ├── LoadBalancerMS/     (work in progress)
│   ├── DeviceSimulator/    Python smart meter simulator
│   ├── traefik/            gateway config and routes
│   ├── docker-compose.yml  runs the whole system
│   ├── docker-swarm.yml    experimental scaling setup
│   ├── .env.example        template for secrets
│   └── README.md           backend notes
└── frontend/
    ├── src/api/            REST clients
    ├── src/components/     pages (users, devices, assignments, chat, charts)
    ├── src/utils/          auth helpers, WebSocket clients
    ├── nginx.conf
    ├── Dockerfile
    └── README.md           frontend notes
```

Docker Compose runs from `backend/` and builds the frontend from `../frontend`, so keep the two folders side by side.

---

## Getting started

### Requirements
- Docker with Docker Compose
- JDK 21 and Maven, to build the backend JARs. The Dockerfiles copy JARs that are already built.

### 1. Build the backend

```powershell
cd backend
mvn clean package -DskipTests
```

The remaining commands also run from `backend/`.

### 2. Configure secrets

Passwords and the JWT key are read from a `.env` file next to `docker-compose.yml`, which git ignores.

```powershell
Copy-Item .env.example .env
```

Then edit `.env` and set:

| Variable | Used for |
|---|---|
| `POSTGRES_USER`, `POSTGRES_PASSWORD` | all four PostgreSQL databases |
| `RABBITMQ_USER`, `RABBITMQ_PASSWORD` | the RabbitMQ broker and every service that connects to it |
| `JWT_SECRET` | signing tokens in AuthMS; at least 32 random characters |

Docker Compose stops with an error if any of them is missing.

> The database and RabbitMQ passwords are applied only when the Docker volumes are first created.
> To change them later, run `docker compose down -v` first. This **deletes all stored data**.

### 3. Point the simulator at a device

The simulator reads two IDs from `backend/DeviceSimulator/config/`:

- `device_id.txt`: the ID of an existing device
- `user_id.txt`: the ID of the client who owns it, so alerts reach the right user

### 4. Start everything

```powershell
docker compose up --build
```

Open **http://localhost**.

### 5. First login

The databases start empty, so you need an admin account to begin:

1. Create an admin with `POST http://localhost/api/auth/register`. The request needs an `Authorization` header.
   ```json
   { "username": "admin", "password": "...", "email": "admin@example.com", "role": "ADMIN" }
   ```
2. Log in as the admin, then create clients and devices and assign them.
3. For the support chat, the admin ID is hard-coded in `backend/WebSocketMS/src/main/java/org/websocketms/customersupport/controller/ChatWsController.java` and in `frontend/src/components/chat/AdminChat.jsx`. Set it to your admin's ID.

### Stop

```powershell
docker compose down
```

---

## Services, ports and URLs

| What | Address |
|---|---|
| Web app | http://localhost |
| Traefik dashboard | http://localhost:8080 |
| RabbitMQ management | http://localhost:15672 |
| AuthMS (direct) | http://localhost:8083 |
| Swagger: AuthMS | http://authms.localhost/swagger-ui/index.html |
| Swagger: UserMS | http://userms.localhost/swagger-ui/index.html |
| Swagger: DeviceMS | http://devicems.localhost/swagger-ui/index.html |
| PostgreSQL | `5435` authdb · `5434` userdb · `5433` devicedb · `5436` monitoringdb |

Other services are reachable only inside the Docker network, through Traefik.

---

## API overview

All routes go through Traefik under `/api`. Every route except `/api/auth` needs a valid JWT.

| Method | Route | Service | Purpose |
|---|---|---|---|
| POST | `/api/auth/login` | AuthMS | Log in, get a token |
| POST | `/api/auth/register` | AuthMS | Create an account |
| GET | `/api/auth/validate` | AuthMS | Validate a token (used by Traefik) |
| GET, POST | `/api/users` | UserMS | List or create users |
| GET, PUT, DELETE | `/api/users/{id}` | UserMS | Read, update or delete a user |
| GET, POST | `/api/devices` | DeviceMS | List or create devices |
| GET, PUT, DELETE | `/api/devices/{id}` | DeviceMS | Read, update or delete a device |
| POST, DELETE | `/api/user-devices` | DeviceMS | Assign or unassign a device |
| GET | `/api/user-devices/user/{userId}` | DeviceMS | A user's devices |
| GET | `/api/user-devices/device/{deviceId}` | DeviceMS | A device's users |
| GET | `/api/monitoring/{deviceId}/{yyyy-MM-dd}` | MonitoringMS | Hourly consumption for a day |

**WebSocket** at `/ws` (STOMP over SockJS):

| Destination | Direction | Purpose |
|---|---|---|
| `/app/chat.send` | client → server | send a chat message |
| `/topic/alerts/{userId}` | server → client | overconsumption alerts |
| `/queue/chat.client.{userId}` | server → client | chat messages for a client |
| `/queue/chat.admin.{adminId}` | server → client | chat messages for the admin |

---

## Messaging (RabbitMQ)

| Exchange / queue | Routing key | Producer | Consumer |
|---|---|---|---|
| `data_collection_queue` | none (direct to queue) | Device Simulator | MonitoringMS |
| `sync.topic.exchange` → `sync.user.queue` | `user.*` | AuthMS, UserMS | UserMS |
| `sync.topic.exchange` → `sync.userclone.queue` | `user.*` | AuthMS, UserMS | DeviceMS |
| `sync.topic.exchange` → `sync.device.queue` | `device.*` | DeviceMS | MonitoringMS |
| `sync.topic.exchange` → `sync.overconsumption.queue` | `overconsumption.*` | MonitoringMS | WebSocketMS |

---

## Known limitations

This is a course project, and a few parts are unfinished:

- **Roles are checked only in the frontend.** The backend checks that the token is valid, but not whether the user is an admin.
- **`/api/auth/register` and `/ws` do not check the token.**
- **There is a single support admin**, whose ID is hard-coded, and chat history is not saved.
- **Editing a user in UserMS clears their email and role**, because the `user.updated` event carries only the username.
- **Deleted users can still log in**, because AuthMS does not consume `user.deleted`.
- **Load balancing (LoadBalancerMS and `docker-swarm.yml`) is unfinished** and turned off in Compose.
- **The simulator sends one day of readings for a single device**, every 5 seconds, and then stops.
