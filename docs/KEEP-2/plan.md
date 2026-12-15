Pipeline key: KEEP-2

## Overview
Implement KEEP-133 by adding a bulk-delete capability on the backend first (repository/service/controller), exposing it as `DELETE /api/tasks?done=true` returning 204. Then wire the frontend “Clear completed” button to call that endpoint, update the local `tasks` array, and rerender without disturbing the current filter/search state. Finally, add automated tests at the controller/service/repository layer to cover validation (missing/invalid query param), idempotency (0 completed tasks), and successful deletion.

## Story: KEEP-133 — “Clear completed” bulk action

1. Add repository/service support for clearing completed tasks
   - Description: Extend the in-memory repository with a synchronized bulk delete method that removes all tasks with `done == true` and returns a removed count. Add a `TaskService.clearCompleted()` method that delegates to the repository.
   - Files: 
     - src\main\java\com\keeper\task\TaskRepository.java
     - src\main\java\com\keeper\task\TaskService.java
   - Done when: Running the app and calling the service from a debugger (or unit test) removes only completed tasks and leaves active tasks intact.
   - Estimate: S

2. Expose `DELETE /api/tasks?done=true` endpoint in TaskController
   - Description: Add a new `@DeleteMapping` on `/api/tasks` that requires a query parameter `done=true`; if missing or not exactly `true`, throw `InvalidTaskRequestException` so the existing error envelope returns 400. On success, call `taskService.clearCompleted()` and return `204 No Content`.
   - Files:
     - src\main\java\com\keeper\task\TaskController.java
   - Done when: A manual request to `/api/tasks?done=true` returns 204 and completed tasks are removed from subsequent `GET /api/tasks` responses.
   - Estimate: M

3. Add “Clear completed” button and frontend wiring
   - Description: Add a `#clear-completed` button near the filter buttons. In `app.js`, bind a click handler that calls `DELETE /api/tasks?done=true`; on success filter completed tasks out of the local `tasks` array and call `renderTasks()`; on failure keep the list unchanged and display the error via `showError()`.
   - Files:
     - src\main\resources\static\index.html
     - src\main\resources\static\app.js
     - src\main\resources\static\style.css (only if needed for alignment with existing controls)
   - Done when: In the browser, clicking “Clear completed” removes all done items without a page reload, preserving the current filter and search text.
   - Estimate: M

4. Add automated tests for bulk clear behavior
   - Description: Add/extend tests to cover: repository deletes only completed; controller returns 400 for missing/invalid `done` query param; controller returns 204 for `done=true`; repeated calls are idempotent; and active tasks remain. Prefer adding focused unit tests (repository/service) and WebMvc tests (controller).
   - Files:
     - src\test\java\com\keeper\task\TaskRepositoryTest.java (new)
     - src\test\java\com\keeper\task\TaskServiceTest.java
     - src\test\java\com\keeper\task\TaskControllerTest.java
   - Done when: `mvn test` passes locally and the new tests exercise the bulk-clear endpoint and repository logic.
   - Estimate: M

## Dependencies and risks
- Must ensure the new `@DeleteMapping` on `/api/tasks` does not conflict with the existing `@DeleteMapping("/{id}")` mapping; Spring should disambiguate by path, but tests will confirm.
- Frontend relies on the local `tasks` array being the source of truth; ensure the clear action updates it only after a successful API response.
- Query-param validation is intentionally strict (`done` must be exactly `true`); ensure error messages remain consistent with the existing `INVALID_REQUEST` handling.

## Overall implementation order
1. KEEP-133