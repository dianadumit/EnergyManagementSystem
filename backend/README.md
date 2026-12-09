# Backend

Spring Boot microservices, RabbitMQ, PostgreSQL, Traefik and the device simulator for the Energy Management System.

For the full project overview, architecture diagram, API and setup guide, see the [main README](../README.md).

## Modules

| Folder | What it is | Port |
|---|---|---|
| `AuthMS/` | Registration, login, JWT issuing and validation | 8083 |
| `UserMS/` | User CRUD | 8081 |
| `DeviceMS/` | Device CRUD and user–device assignments | 8082 |
| `MonitoringMS/` | Hourly consumption, overconsumption detection | 8084 |
| `WebSocketMS/` | Real-time alerts, support chat, chatbot | 8085 |
| `LoadBalancerMS/` | Splits readings across MonitoringMS replicas (work in progress, not in Compose) | none |
| `DeviceSimulator/` | Python smart meter simulator | none |
| `traefik/` | Gateway configuration (`traefik.yml`) and routes (`dynamic/routes.yml`) | 80, 8080 |

`pom.xml` is the parent Maven project. It builds every Java module with Java 21 and Spring Boot 3.

## Quick start

Run these from this folder:

```powershell
mvn clean package -DskipTests
```

```powershell
Copy-Item .env.example .env
```

Edit `.env` to set the passwords and the JWT key, then start everything:

```powershell
docker compose up --build
```

The app runs at http://localhost. Compose also builds the frontend from `../frontend`.

## Configuration

Secrets are never stored in the code. Every service reads them from environment variables, and Docker Compose fills those in from `.env`:

| Variable | Used by |
|---|---|
| `POSTGRES_USER`, `POSTGRES_PASSWORD` | the four PostgreSQL containers and the services that use them |
| `RABBITMQ_USER`, `RABBITMQ_PASSWORD` | RabbitMQ, every Spring service and the simulator |
| `JWT_SECRET` | AuthMS, for signing tokens |

The simulator also reads two IDs from `DeviceSimulator/config/device_id.txt` and `user_id.txt`.

## Swagger

| Service | URL |
|---|---|
| AuthMS | http://authms.localhost/swagger-ui/index.html |
| UserMS | http://userms.localhost/swagger-ui/index.html |
| DeviceMS | http://devicems.localhost/swagger-ui/index.html |

## Early architecture sketch

![Architecture sketch](DeploymentDiagram.png)

The up-to-date deployment diagram, with ports, is in the [main README](../README.md#deployment-diagram).
