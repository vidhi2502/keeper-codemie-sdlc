# Functional Requirements Document (FRD) — KEEP-2

## 1. Overview
This FRD defines requirements for the approved story under epic **KEEP-118 (Keeper Enhancements - KEEP-2)**. Scope is limited to enabling users to rename an existing task inline in the task list UI, with save and cancel behaviors. Requirements align with the current Keeper architecture: a REST API under `/api/tasks` and a plain HTML/CSS/JS frontend that renders tasks client-side. No other enhancements under the epic are included in scope for this FRD.

## 2. Story requirements

## KEEP-143 — Inline edit task title (rename)

### Functional requirements
1. The system shall provide a per-task UI action to enter “edit mode” for that task (e.g., an **Edit** button and/or double-click on the task title).
2. The system shall, when a task is in edit mode, replace the read-only title text with an editable single-line text input pre-populated with the task’s current title.
3. The system shall allow the user to save the edited title by pressing **Enter** while the edit input is focused.
4. The system shall allow the user to cancel editing by pressing **Esc** while the edit input is focused.
5. The system shall allow the user to exit edit mode without saving when the user cancels (Esc), restoring the original title text.
6. The system shall validate that a saved title is not blank (after trimming whitespace) and shall prevent save when validation fails.
7. The system shall display a user-visible error message (in the existing error area) when a rename save fails due to validation or server error.
8. The system shall, on successful save, update the task title shown in the list immediately without requiring a full page reload.
9. The system shall persist the updated title in the backend task store such that subsequent refreshes (while the backend remains running) show the new title.
10. The system shall ensure only one task can be edited at a time; entering edit mode on another task shall cancel edit mode on the currently edited task without saving.

### Acceptance criteria
- Given an existing task, when the user clicks **Edit** (or double-clicks the title), then the task row switches into edit mode showing a text input containing the current title and the cursor ready for typing.
- Given a task in edit mode with a non-empty title, when the user presses **Enter**, then the row returns to normal mode and the updated title is displayed in the list immediately.
- Given a task in edit mode, when the user presses **Esc**, then the row returns to normal mode and the title remains unchanged.
- Given a task in edit mode, when the user presses **Enter** with an empty/whitespace-only title, then the title is not changed, edit mode remains active, and an error message is visible on screen.
- Given a successful rename, when the user refreshes the page (without restarting the server), then the renamed title is still displayed.

### UI impact
- Each task row in the list gains an **Edit** affordance (button or equivalent) visible on screen.
- When edit mode is active for a task row:
  - The title `span.task-title` is replaced by an inline text input.
  - The row shows editing state (at minimum, the input is visible; optional styling such as a highlight/border is permitted).
  - Keyboard interactions apply: **Enter** saves, **Esc** cancels.
- The existing error message area (`#error-message`) is used to show rename-related validation/server errors.

### API/data impact
- Add a backend capability to update a task’s **title**:
  - Either extend the existing `PATCH /api/tasks/{id}` to accept an additional `title` field, or add a new endpoint (e.g., `PATCH /api/tasks/{id}/title`), consistent with the current REST style.
- Update in-memory storage logic to support updating the title for an existing task id while preserving task order.

## 3. Non-functional requirements
- Validation: Title updates must trim input and reject blank titles with a clear user-visible message.
- Error handling: For failed rename requests, the UI must show a readable error message and keep the app usable (no blank screen).
- Performance: Renaming a task should feel instantaneous; the UI should update within 250ms after the server responds under normal local conditions.
- Compatibility/accessibility: Edit mode must be fully usable with keyboard only (Tab to reach Edit, Enter/Esc to save/cancel). Existing ARIA/live-region error behavior must continue to work.

## 4. Assumptions and out of scope
- Assumption: Tasks remain in-memory only; persistence across server restarts is out of scope.
- Assumption: The app remains single-user with no authentication/authorization.
- Out of scope: Confirmation dialogs, task counters, additional keyboard shortcuts beyond Enter/Esc for edit mode, bulk operations changes, or any UI redesign not required to support inline rename.
