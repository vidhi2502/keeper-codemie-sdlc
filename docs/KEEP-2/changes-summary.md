# KEEP-2 — Changes summary

## KEEP-2 / KEEP-143 — Inline edit task title (rename) + review fixes

### Backend
- **src/main/java/com/keeper/task/TaskController.java**
  - Changed `UpdateTaskRequest` from `(JsonNode done, String title)` to `(Boolean done, String title)`.
  - Simplified PATCH validation to `done == null && title == null`.
  - Delegates PATCH handling to `TaskService.updateTask(...)` to apply `done` and `title` atomically.

- **src/main/java/com/keeper/task/TaskService.java**
  - Added `updateTask(long id, Boolean done, String title)` that:
    - loads current task state once,
    - validates/normalizes title if provided,
    - applies title and done updates safely,
    - returns the final updated task.
  - Refactored `renameTask(...)` and `setDone(...)` to call `updateTask(...)`.

- **src/main/java/com/keeper/task/TaskRepository.java**
  - Added `findById(long id)` used by the new atomic update path.

### Frontend
- **src/main/resources/static/app.js**
  - `startEdit(...)`: simplified to cancel any previous edit via `cancelEdit()`.
  - `renameTask(...)`: clears error before re-render on success and avoids unnecessary `renderTasks()` on error to reduce flicker while keeping edit mode active.

### Tests
- **src/test/java/com/keeper/task/TaskControllerTest.java**
  - Updated PATCH tests to expect `TaskService.updateTask(...)` rather than `setDone(...)` / `renameTask(...)` directly.
  - Added test `updatesTitleAndCompletionStateTogether()` for PATCH requests containing both `done` and `title`.

## Documentation
- **docs/KEEP-2/code-review-report.md**
  - Contains the approved review (verbatim) and a per-finding fix status with implementation notes.

- **docs/KEEP-2/changes-summary.md**
  - This file.
