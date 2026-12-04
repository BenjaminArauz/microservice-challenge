# Bank Microservices

A banking back-end built as two independent microservices that communicate asynchronously through RabbitMQ. It manages clients, accounts, movements (deposits and withdrawals) and account-statement reports.

> Technical assessment: *Microservices Architecture*. The REST endpoints keep the Spanish names required by the specification (`/clientes`, `/cuentas`, `/movimientos`, `/reportes`). Code, classes and JSON fields in CRUD payloads are in English.

## Table of Contents

- [Architecture](#architecture)
- [Tech Stack](#tech-stack)
- [Requirements](#requirements)
- [Getting Started](#getting-started)
- [Running Without Docker for the Services](#running-without-docker-for-the-services)
- [API Reference](#api-reference)
- [Business Rules](#business-rules)
- [Asynchronous Communication](#asynchronous-communication)
- [Error Handling](#error-handling)
- [Testing](#testing)
- [Project Structure](#project-structure)
- [Design Decisions and Trade-offs](#design-decisions-and-trade-offs)
- [Possible Improvements](#possible-improvements)

## Architecture

| Service | Port | Responsibility | Database |
|---|---|---|---|
| `ms-clients` | 8081 | `Person` and `Client` (inheritance), client CRUD, publishes client events | `db_clients` (PostgreSQL) |
| `ms-accounts` | 8082 | `Account`, `Movement`, balance rules, account-statement report, consumes client events | `db_accounts` (PostgreSQL) |
| RabbitMQ | 5672 / 15672 | Message broker (AMQP / management UI) | n/a |

```mermaid
flowchart LR
    C[Client / Postman] -->|REST /clientes| MC[ms-clients :8081]
    C -->|REST /cuentas /movimientos /reportes| MA[ms-accounts :8082]
    MC --> DBC[(db_clients)]
    MA --> DBA[(db_accounts)]
    MC -- "client.created / updated / deleted" --> X{{bank.clients.exchange}}
    X --> Q[accounts.client-events.queue]
    Q --> MA
    Q -. "after 3 failed attempts" .-> DLQ[accounts.client-events.dlq]
```

Each service owns its database (no shared tables). `ms-accounts` keeps a minimal local copy of each client (`client_ref`: id, name, status), fed by events. This lets it validate clients and show their names in reports **without calling `ms-clients`**, so it keeps working even if `ms-clients` is down.

## Tech Stack

| Area | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 4.0.10 (Spring Web MVC, Spring Data JPA / Hibernate, Bean Validation, Actuator) |
| Build | Maven (wrapper included, no local Maven needed) |
| Database | PostgreSQL 16 (one per service) |
| Messaging | RabbitMQ 3 (Spring AMQP, JSON messages) |
| Security | BCrypt password hashing (`spring-security-crypto`) |
| Containers | Docker, Docker Compose (multi-stage builds, healthchecks) |
| Testing | JUnit 5, Mockito, AssertJ, MockMvc, H2 (integration tests) |
| Utilities | Lombok |

Patterns and practices: layered architecture (controller / service / repository), Repository pattern, DTOs with Bean Validation, centralized exception handling (`@RestControllerAdvice`), JPA entity inheritance (`Person` → `Client`), pessimistic locking on balance updates, event-driven integration.

## Requirements

To run everything with Docker (recommended):

- [Docker](https://docs.docker.com/get-docker/) 24+ with Docker Compose v2 (`docker compose version`)
- Git
- About 4 GB of free RAM and ports `8081`, `8082`, `5433`, `5434`, `5672` and `15672` available

Only to run the tests or the services outside Docker:

- JDK 17 (`java -version`)

On Windows, run the commands from Git Bash or WSL.

## Getting Started

1. **Clone the repository**

   ```bash
   git clone <repository-url>
   cd <repository-folder>
   ```

2. **Build and start everything** (two databases, RabbitMQ and both microservices)

   ```bash
   docker compose up -d --build
   ```

   The first build takes a few minutes because Maven dependencies are downloaded. Later builds use the cache.

3. **Check that all containers are healthy** (this can take 1 to 2 minutes)

   ```bash
   docker compose ps
   ```

4. **Verify the services**

   ```bash
   curl http://localhost:8081/actuator/health
   curl http://localhost:8082/actuator/health
   ```

   Both must answer `{"status":"UP"}`. The RabbitMQ management UI is at http://localhost:15672 (user `guest`, password `guest`).

5. **Stop**

   ```bash
   docker compose down        # keeps the data
   docker compose down -v     # also deletes the databases
   ```

### Useful commands

```bash
docker compose logs -f ms-clients ms-accounts   # follow logs
docker compose up -d --build ms-accounts        # rebuild and restart one service
docker compose ps                               # container status
```

## Running Without Docker for the Services

Start only the infrastructure in Docker and run the services from your machine:

```bash
docker compose up -d db-clients db-accounts rabbitmq

cd ms-clients  && ./mvnw spring-boot:run     # terminal 1
cd ms-accounts && ./mvnw spring-boot:run     # terminal 2
```

The default `application.yml` of each service points to `localhost` (PostgreSQL on ports `5433` / `5434`, RabbitMQ on `5672`). Inside Docker Compose, the same settings are overridden with environment variables:

| Variable | Example |
|---|---|
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://db-clients:5432/db_clients` |
| `SPRING_DATASOURCE_USERNAME` / `SPRING_DATASOURCE_PASSWORD` | `bank` / `bank` |
| `SPRING_RABBITMQ_HOST` | `rabbitmq` |

> Credentials in this repository are for local development only.

## API Reference

### ms-clients (`http://localhost:8081`)

| Method | Path | Description | Success |
|---|---|---|---|
| GET | `/clientes` | List clients | 200 |
| GET | `/clientes/{id}` | Get a client | 200 |
| POST | `/clientes` | Create a client | 201 |
| PUT | `/clientes/{id}` | Full update | 200 |
| PATCH | `/clientes/{id}` | Partial update | 200 |
| DELETE | `/clientes/{id}` | Delete a client | 204 |

The password is stored hashed with BCrypt and is never returned by the API.

### ms-accounts (`http://localhost:8082`)

| Method | Path | Description | Success |
|---|---|---|---|
| GET | `/cuentas` | List accounts (optional `?clientId=`) | 200 |
| GET | `/cuentas/{id}` | Get an account | 200 |
| POST | `/cuentas` | Create an account | 201 |
| PUT | `/cuentas/{id}` | Update type, status and client | 200 |
| PATCH | `/cuentas/{id}` | Partial update | 200 |
| DELETE | `/cuentas/{id}` | Delete (only if it has no movements) | 204 |
| GET | `/movimientos` | List movements | 200 |
| GET | `/movimientos/{id}` | Get a movement | 200 |
| POST | `/movimientos` | Register a movement | 201 |
| PUT | `/movimientos/{id}` | Change the value (latest movement of the account only) | 200 |
| DELETE | `/movimientos/{id}` | Delete (latest movement of the account only) | 204 |
| GET | `/reportes` | Account-statement report | 200 |

### Report: `GET /reportes`

| Parameter | Required | Description |
|---|---|---|
| `clienteId` | yes | Client id |
| `fechaDesde` + `fechaHasta` | yes (or `fecha`) | Date range, `yyyy-MM-dd` |
| `fecha` | alternative | Range as `yyyy-MM-dd,yyyy-MM-dd` (form used in the specification) |

```bash
curl "http://localhost:8082/reportes?fechaDesde=2026-12-01&fechaHasta=2026-12-31&clienteId=2"
curl "http://localhost:8082/reportes?fecha=2026-12-01,2026-12-31&clienteId=2"
```

Example response (illustrative values):

```json
{
  "cliente": "Marianela Montalvo",
  "clienteId": 2,
  "fechaInicio": "2026-12-01",
  "fechaFin": "2026-12-31",
  "cuentas": [
    {
      "numeroCuenta": "225487",
      "tipo": "Corriente",
      "saldoInicial": 100.00,
      "saldoDisponible": 700.00,
      "estado": true
    }
  ],
  "movimientos": [
    {
      "Fecha": "3/12/2026",
      "Cliente": "Marianela Montalvo",
      "Numero Cuenta": "225487",
      "Tipo": "Corriente",
      "Saldo Inicial": 100.00,
      "Estado": true,
      "Movimiento": 600.00,
      "Saldo Disponible": 700.00
    }
  ]
}
```

`cuentas` lists the client's accounts with their balances; `movimientos` is the detailed list in the format defined by the specification.

### Usage example

```bash
# 1. Create a client (note the returned "id")
curl -X POST http://localhost:8081/clientes -H "Content-Type: application/json" -d '{
  "name": "Marianela Montalvo", "gender": "Femenino", "age": 30,
  "identification": "1700000002", "address": "Amazonas y NNUU", "phone": "097548965",
  "clientId": "mmontalvo", "password": "5678", "status": true
}'

# 2. Create an account for that client (use the id from step 1)
curl -X POST http://localhost:8082/cuentas -H "Content-Type: application/json" -d '{
  "accountNumber": "225487", "accountType": "Corriente",
  "initialBalance": 100, "status": true, "clientId": 1
}'

# 3. Deposit 600 (positive = deposit, negative = withdrawal)
curl -X POST http://localhost:8082/movimientos -H "Content-Type: application/json" \
  -d '{"accountNumber": "225487", "value": 600}'

# 4. Withdraw more than the balance -> 422 "Saldo no disponible"
curl -i -X POST http://localhost:8082/movimientos -H "Content-Type: application/json" \
  -d '{"accountNumber": "225487", "value": -5000}'
```

## Business Rules

- A movement value can be **positive (deposit)** or **negative (withdrawal)**. The sign defines the type (`Deposito` / `Retiro`). A value of `0` is