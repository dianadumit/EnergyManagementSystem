# Frontend

React interface for the Energy Management System. Docker serves the production build with NGINX.

For the full project overview and setup guide, see the [main README](../README.md).

## Stack

React 19, React Router 7, Bootstrap 5 / Reactstrap, Recharts (consumption charts), React Toastify (alerts), STOMP + SockJS (WebSocket).

## Pages

| Route | Role | Page |
|---|---|---|
| `/login` | everyone | Login |
| `/users` | admin | Manage users, open a chat with a client |
| `/devices` | admin | Manage devices |
| `/assign` | admin | Assign devices to clients |
| `/admin/chat/:clientId` | admin | Support chat with a client |
| `/client/devices` | client | My devices, with live overconsumption alerts |
| `/energy/:deviceId` | client | Hourly consumption chart for a chosen day |
| `/client/chat` | client | Support chat (start a message with `auto:` to ask the chatbot) |

## Code layout

| Folder | Contents |
|---|---|
| `src/api/` | REST clients; every call goes to `http://localhost/api/...` through Traefik |
| `src/components/` | Pages and forms |
| `src/utils/` | Login data (`auth.js`), route guard (`RequireRole.jsx`), WebSocket clients for alerts and chat |
| `nginx.conf` | Serves the build and forwards `/api/` to Traefik |
| `Dockerfile` | Two-stage build: Node 20 builds the app, NGINX serves it |

## Running

The usual way is through Docker Compose from `../backend`, which builds this folder and serves it at http://localhost.

To work on the UI locally, start the backend with Docker Compose first, then:

```powershell
npm install
```

```powershell
npm start
```
