# Functional Requirements Document (FRD) — Keeper Enhancements - KEEP-2

## Overview
This FRD defines the functional requirements for the approved enhancement(s) under the Jira epic **KEEP-118 (Keeper Enhancements - KEEP-2)**. Scope is limited to adding a bulk action that clears all completed tasks in one step, reflecting the change immediately in the existing task list UI. The solution must fit the current Spring Boot + plain HTML/CSS/JS architecture, including the in-memory task store and current task list rendering. No other enhancements under the epic are included.

## KEEP-133 — “Clear completed” bulk action

### Functional requirements
1. The system shall provide a user-triggered bulk action to remove **all tasks currently marked as Done**.
2. The system shall leave **Active (not done)** tasks unchanged when the bulk clear action is executed.
3. The system shall update the on-screen task list immediately after the bulk clear completes, so that removed tasks no longer appear.
4. The system shall update the on-screen empty state after the bulk clear completes:
   - If there are no remaining tasks, the empty message shall be **“No tasks yet.”**
   - If tasks remain but none match the current filter/search, the empty message shall be **“No tasks match this filter.”**
5. The system shall keep the currently selected filter (All/Active/Done) and current search query intact after clearing completed tasks.
6. The system shall allow the bulk clear action to be invoked even when no completed tasks exist; in that case, the task list shall remain unchanged and no error shall be displayed.

### Acceptance criteria
- When at least one task is marked done, clicking **Clear completed** removes all done tasks from the list, and active tasks remain visible according to the current filter/search.
- If the user is viewing the **Done** filter and clicks **Clear completed**, the list updates to show no tasks (and displays **“No tasks match this filter.”** if active tasks still exist, otherwise **“No tasks yet.”**).
- If the user clicks **Clear completed** when there are zero completed tasks, nothing is removed and no error message appears.
- The action completes without a full page reload; the UI updates within the existing SPA-style behavior.
- If the server returns an error while clearing completed tasks, the UI shall keep the current tasks displayed and show the returned error message in the existing error message area.

### UI impact
- Add a **“Clear completed”** button to the existing Tasks section UI (near the filter buttons and/or above the task list).
- Button behavior:
  - Clicking it triggers a bulk delete of done tasks.
  - After completion, the task list rerenders using the existing rendering rules.
- No changes to existing task row controls (checkbox toggle and Delete button) are required.

### API/data impact
- Add a new endpoint to support bulk deletion of completed tasks.
  - Proposed: `DELETE /api/tasks?done=true` (or equivalent bulk-clear endpoint), returning **204 No Content** on success.
- Add repository/service support to delete all tasks where `done == true`.
- Storage remains in-memory (no persistence changes).

## Non-functional requirements
- **Validation:** The bulk-clear operation shall not require a request body.
- **Error handling:** On failure, the API shall return a JSON error consistent with existing API error responses; the UI shall display the message in `#error-message`.
- **Performance:** Clearing completed tasks shall complete in under 200ms for up to 1,000 tasks on a typical developer machine.
- **Compatibility:** Must work in modern evergreen browsers (Chrome/Edge/Firefox) and remain compatible with Java 17 + Spring Boot 3.

## Assumptions and out of scope
- Assumption: “Completed” means `done == true` (as represented by the existing checkbox state).
- Out of scope: Editing task titles, counters, keyboard shortcuts, persistence, or any other stories not explicitly approved.
- Out of scope: Multi-user support, authentication/authorization, and audit/history.
