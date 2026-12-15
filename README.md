# Keeper Tasks

A single-user task manager built with **Java 17** and **Spring Boot 3**, with a plain **HTML/CSS/JavaScript** frontend. The Spring Boot application serves both the web page and the REST API.

This pipeline increment (KEEP-2) delivers **inline rename/edit of task titles** end-to-end (backend API + frontend UI).

## Features
- Create tasks
- Toggle tasks done/undone
- Delete tasks
- Filter: **All / Active / Done**
- Search tasks by text (works with filters)
- Clear completed tasks
- **Inline rename/edit task title (KEEP-143)**
  - Click **Edit** (or double-click the task title) to enter edit mode
  - Press **Enter** to save
  - Press **Esc** to cancel
  - Only one task can be edited at a time; starting another edit cancels the prior edit

## Requirements
- Java 17
- Maven 3.6.3 or later
- A current desktop or mobile browser
- Windows PowerShell (for the scripts in `scripts\`)

## Build (Windows)
From the repository root:

```powershell
powershell -ExecutionPolicy Bypass -File scripts\build.ps1
```

This produces the runnable JAR under `target\` and writes the build log to `scripts\mvn-build.log`.

## Run (Windows)
1) Build first (see above)

2) Start the app in the background:

```powershell
powershell -ExecutionPolicy Bypass -File scripts\run.ps1
```

Logs:
- `scripts\keeper.log`
- `scripts\keeper-error.log`

3) Open the UI:
- http://localhost:8080/

4) Stop the app:

```powershell
powershell -ExecutionPolicy Bypass -File scripts\stop.ps1
```

## Tests
### Unit/API tests
```powershell
mvn test
```

### E2E tests (Playwright)
The project supports an E2E mode via a Maven property:

```powershell
mvn test "-De2e=true"
```

Note: Test selection via `-Dtest=...` must match the actual package/class names.

## REST API
All routes use JSON where a request or response body is shown.

| Method and route | Request | Success |
|---|---|---|
| `GET /api/tasks` | — | `200 OK`, task array in creation order |
| `POST /api/tasks` | `{"title":"Buy milk"}` | `201 Created`, `{"id":1,"title":"Buy milk","done":false}` |
| `PATCH /api/tasks/{id}` | Any combination of: `{"done":true}` and/or `{"title":"Renamed"}` | `200 OK`, updated task |
| `DELETE /api/tasks/{id}` | — | `204 No Content` |
| `DELETE /api/tasks?done=true` | — | `204 No Content` (clears completed) |

### API error shape
Invalid titles return `400 Bad Request`. Unknown task IDs on updates and deletion return `404 Not Found`. API errors use this shape:

```json
{
  "error": {
    "code": "INVALID_TITLE",
    "message": "Title must not be empty."
  }
}
```

The `code` identifies the error and `message` describes it. Malformed requests return `400`; unsupported methods on these routes return `405`.

## Data storage
- Tasks are stored **in-memory** in a thread-safe, insertion-ordered repository.
- Tasks are **lost when the application restarts**.

## Project structure
- `src\main\java\com\keeper\...` — Spring Boot backend
  - `com.keeper.task` — tasks domain, REST controller, service, repository
- `src\main\resources\static\` — frontend (served by Spring Boot)
  - `index.html`, `app.js`, `style.css`
- `src\test\java\...` — unit/API tests and (optional) E2E tests
- `src\test\resources\features\KEEP-2\` — Gherkin feature specs for KEEP-2
- `scripts\` — Windows PowerShell helper scripts (`build.ps1`, `run.ps1`, `stop.ps1`)
- `docs\KEEP-2\` — pipeline documentation and reports for KEEP-2

## Accessibility and security
The interface supports keyboard and touch interaction, visible keyboard focus, and viewport widths from 360px through desktop sizes. The latest versions of Chrome, Edge, Firefox, and Safari are supported.

Task titles and error messages are rendered as text, not interpreted as HTML. No authentication or CORS configuration is provided; use the application in a local or otherwise trusted environment.

## Local configuration and secrets
Do not commit passwords, tokens, private keys, or other secret values. `.env`, `.env.*`, key files, PEM files, and `application-local.properties` are ignored by Git. Keep any local configuration in those ignored files and never paste secret values into source files or documentation.
