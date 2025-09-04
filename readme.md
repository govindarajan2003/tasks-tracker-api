# Tasks Tracker (Backend)

A clean, minimal **task lists + tasks** REST API built with **Spring Boot 3**, **Java 21**, and **JPA/Hibernate**.
It exposes endpoints to create task lists and manage tasks inside each list.

> **UI repository:** [https://github.com/govindarajan2003/tasks-tracker-ui](https://github.com/govindarajan2003/tasks-tracker-ui) (Vite + React). See the **Frontend** section below for how to run it and connect to this API.

---

## 🖼️ Screenshots

<p align="center">
  <img src="docs/screenShot01.JPG" alt="Task Tracker - screenshot 1" width="900" />
</p>
<p align="center">
  <img src="docs/screenShot02.JPG" alt="Task Tracker - screenshot 2" width="900" />
</p>
<p align="center">
  <img src="docs/screenShot03.JPG" alt="Task Tracker - screenshot 3" width="900" />
</p>

---

## ✨ Features

* Task Lists CRUD (`/task-lists`)
* Nested Tasks CRUD (`/task-lists/{task_list_id}/tasks`)
* DTO mapping and validation-ready controllers
* CORS configuration (safe defaults for local dev)
* Integration tests powered by **H2** (fast, no external DB)
* Production-ready path with **PostgreSQL**

---

## 🧱 Tech Stack

* **Java 21**, **Spring Boot 3.5.x**
* **Spring Web**, **Spring Data JPA (Hibernate)**
* **PostgreSQL** (runtime) / **H2** (tests)
* **Maven** build
* **JUnit 5 / MockMvc** for tests
* Optional: **Docker Compose** for local Postgres

---

## 🗂️ Repo Layout (high-level)

```
tasks-tracker/
├─ src/
│  ├─ main/
│  │  ├─ java/com/govind/tasks_tracker/…
│  │  └─ resources/
│  │     └─ application.properties (prod/local dev config)
│  └─ test/
│     ├─ java/… (integration tests)
│     └─ resources/
│        └─ application.properties (H2 test config)
├─ pom.xml
├─ docker-compose.yml (optional: local Postgres)
└─ README.md (this file)
```

---

## 🚀 Quick Start

### 0) Prerequisites

* **Java 21+**
* **Maven 3.9+** (or use the wrapper `./mvnw`)
* **Docker** (only if you want to run Postgres via Docker)
* Port **5544** free (if using the provided docker-compose)

### 1) Start a local PostgreSQL (optional—only for runtime DB)

Use Docker if you don’t have Postgres installed locally:

```bash
docker compose up -d db
```

This exposes Postgres at `localhost:5544` as per the provided `docker-compose.yml`.

### 2) Configure application properties

Local dev defaults are already wired for the compose DB:

`src/main/resources/application.properties`

```properties
spring.application.name=tasks-tracker

spring.datasource.driver-class-name=org.postgresql.Driver
spring.datasource.url=jdbc:postgresql://localhost:5544/postgres
spring.datasource.username=postgres
spring.datasource.password=changeinprod!

# For local dev only. Use Flyway/Liquibase + 'validate' for shared/prod DBs.
spring.jpa.hibernate.ddl-auto=update
```

> Prefer environment variables in real environments. A `.env.example` is included for reference.
> You can reference env vars in `application.properties` like:
>
> ```properties
> spring.datasource.url=jdbc:postgresql://${DB_HOST:localhost}:${DB_PORT:5544}/${DB_NAME:postgres}
> spring.datasource.username=${DB_USER:postgres}
> spring.datasource.password=${DB_PASS:changeinprod!}
> ```

### 3) Run the backend

```bash
# from the project root
./mvnw spring-boot:run
# or
mvn spring-boot:run
```

The API will start (by default) on **[http://localhost:8080](http://localhost:8080)**.

### 4) Run tests (H2, super fast)

```bash
mvn clean test
```

Tests use an in-memory H2 database configured under `src/test/resources/application.properties`, so they don’t need Postgres.

---

## 🧪 Sample API Calls

### Create a task list

```bash
curl -s -X POST "http://localhost:8080/task-lists"   -H "Content-Type: application/json"   -d '{"id":null,"title":"Inbox","description":"Default list"}'
```

### Get a task list

```bash
curl -s "http://localhost:8080/task-lists/{task_list_id}"
```

### Update a task list

```bash
curl -s -X PUT "http://localhost:8080/task-lists/{task_list_id}"   -H "Content-Type: application/json"   -d '{"id":"{task_list_id}","title":"Renamed","description":"Notes"}'
```

### Delete a task list

```bash
curl -s -X DELETE "http://localhost:8080/task-lists/{task_list_id}" -i
```

### Create a task under a list

```bash
curl -s -X POST "http://localhost:8080/task-lists/{task_list_id}/tasks"   -H "Content-Type: application/json"   -d '{
        "id": null,
        "title": "Spec draft",
        "description": "v1",
        "dueDate": "2030-01-01T10:00:00",
        "status": "OPEN",
        "priority": "MEDIUM"
      }'
```

### List tasks in a list

```bash
curl -s "http://localhost:8080/task-lists/{task_list_id}/tasks"
```

### Get a task

```bash
curl -s "http://localhost:8080/task-lists/{task_list_id}/tasks/{task_id}"
```

### Update a task

```bash
curl -s -X PUT "http://localhost:8080/task-lists/{task_list_id}/tasks/{task_id}"   -H "Content-Type: application/json"   -d '{
        "id": "{task_id}",
        "title": "Spec final",
        "description": "v2",
        "dueDate": "2030-01-08T10:00:00",
        "status": "CLOSED",
        "priority": "HIGH"
      }'
```

### Delete a task

```bash
curl -s -X DELETE "http://localhost:8080/task-lists/{task_list_id}/tasks/{task_id}" -i
```

> Notes
>
> * The API currently accepts **entity-shaped** JSON for Tasks; DTOs are used on reads.
> * Controllers return `404` for missing **TaskList**, and `400` for certain invalid **Task** operations (via `GlobalExceptionHandler`).

---

## 🎨 Frontend (Vite + React)

There’s a companion UI for this API built with **Vite + React** in a separate repository:

**UI repo:** [https://github.com/govindarajan2003/tasks-tracker-ui](https://github.com/govindarajan2003/tasks-tracker-ui)

**How to run the UI (typical):**

```bash
# in the UI repo
npm install
npm run dev
# Vite will start, typically on http://localhost:5173
```

Point the UI’s API base URL to this backend (e.g., `http://localhost:8080`).
CORS is enabled by default for `http://localhost:5173` (see `CorsConfig` and `app.cors.allowed-origins`).

---

## ⚙️ Configuration & Profiles

* **Local dev**: properties in `src/main/resources/application.properties` (Postgres on `localhost:5544`).
  You can override via environment variables (see Quick Start).
* **Tests**: H2 in-memory DB with `ddl-auto=create-drop` under `src/test/resources/application.properties`.
* **CORS**: allowed origins are read from `app.cors.allowed-origins` (defaults to `http://localhost:5173`).

---

## 🧰 Useful Commands

```bash
# run app
mvn spring-boot:run

# run tests
mvn test

# build jar
mvn -DskipTests package

# start local postgres via docker
docker compose up -d db
```

---

## 🧩 Troubleshooting

* **Cannot load driver class: org.h2.Driver**
  You likely started the *app* (not tests) while only having H2 as a **test** dependency. Keep H2 properties only under `src/test/resources` or add H2 as a runtime dep if you want to run the app on H2.

* **LazyInitializationException in TaskList → TaskListDto mapping**
  Mapper now guards against lazy loading. If you need tasks in responses, either use an `@EntityGraph` fetch method or add a transactional read on the service/endpoint.

* **Enum column migration issues on Postgres**
  If you switched to `@Enumerated(EnumType.STRING)`, migrate existing integer columns with a Flyway script. For fresh dev DBs, dropping and recreating the schema is enough.

---

## 📄 License

MIT.

---

## 🙌 Contributing

PRs and issues welcome! Please run `mvn test` before opening a PR.
