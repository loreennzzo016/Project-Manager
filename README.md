# Project Manager Pro

Full-stack microservices project management app built with Spring Boot 3, Vue 3, PostgreSQL, JWT authentication, WebSockets and Docker Compose.

## Architecture

```mermaid
flowchart LR
  UI["Vue 3 Frontend"] --> GW["Gateway Service"]
  GW --> AUTH["Auth Service"]
  GW --> PROJECT["Project Service"]
  GW --> TASK["Task Service"]
  AUTH --> AUTHDB[("auth-db")]
  PROJECT --> PROJECTDB[("project-db")]
  TASK --> TASKDB[("task-db")]
  TASK -. "WebSocket updates" .-> UI
```

## Services

| Service | Port | Responsibility |
| --- | ---: | --- |
| `gateway-service` | `8080` | API gateway, CORS, JWT filter, rate limiting |
| `auth-service` | `8081` | Register, login, refresh tokens, roles |
| `project-service` | `8082` | Projects, members, project roles |
| `task-service` | `8083` | Tasks, labels, comments, Kanban updates |
| `frontend` | `5173` | Vue 3 app with dashboard and Kanban board |

## Stack

- Java 21, Spring Boot 3, Spring Cloud Gateway
- PostgreSQL 16
- JWT access tokens and refresh tokens
- STOMP over WebSockets for realtime task comments
- Vue 3, TypeScript, Pinia, Tailwind CSS
- Docker Compose with health checks

## Quick Start

```bash
docker compose up --build
```

Then open:

- Frontend: http://localhost:5173
- API gateway: http://localhost:8080

Demo account created by the auth service at startup:

- Email: `admin@projectmanager.dev`
- Password: `admin123`

## API Overview

### Auth

| Method | Path | Description |
| --- | --- | --- |
| `POST` | `/api/auth/register` | Create a user account |
| `POST` | `/api/auth/login` | Login and receive JWT tokens |
| `POST` | `/api/auth/refresh` | Rotate refresh token |

### Projects

| Method | Path | Description |
| --- | --- | --- |
| `GET` | `/api/projects` | List projects |
| `POST` | `/api/projects` | Create project |
| `GET` | `/api/projects/{id}` | Project details |
| `POST` | `/api/projects/{id}/members` | Add project member |

### Tasks

| Method | Path | Description |
| --- | --- | --- |
| `GET` | `/api/tasks?projectId=...` | List tasks by project |
| `POST` | `/api/tasks` | Create task |
| `PATCH` | `/api/tasks/{id}/status` | Move task between Kanban columns |
| `POST` | `/api/tasks/{id}/comments` | Add realtime comment |

## Repository Structure

```text
project-manager-pro/
|-- docker-compose.yml
|-- auth-service/
|-- project-service/
|-- task-service/
|-- gateway-service/
`-- frontend/
```

## Development Notes

Each backend service follows a compact clean architecture style:

- `domain`: entities and enums
- `application`: use cases and DTOs
- `infrastructure`: persistence, security and adapters
- `web`: REST controllers

The gateway validates JWT signatures before forwarding protected requests. Internal service-to-service discovery is handled by Docker Compose DNS names.
