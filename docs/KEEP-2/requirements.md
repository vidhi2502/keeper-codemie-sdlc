# Functional Requirements Document (FRD) — Keeper Enhancements

## Overview
This FRD covers one UI behavior change for the Keeper to-do web app: preventing the “Clear completed” bulk action from being available when there are no completed tasks. The goal is to eliminate no-op clicks and reduce the chance of accidental destructive actions. This change is limited to the current single-page UI served from `src/main/resources/static` and uses existing backend behavior.

## KEEP-138 — Disable/hide “Clear completed” when there are no completed tasks

### Functional requirements
1. The system shall determine whether there is at least one completed task (`done = true`) in the current in-memory task list (`tasks` in `app.js`).
2. The system shall render the “Clear completed” control in a non-actionable state when there are zero completed tasks.
3. The system shall render the “Clear completed” control in an actionable state when there is at least one completed task.
4. The system shall re-evaluate and update the actionable/non-actionable state of the “Clear completed” control immediately after any UI event that can change the number of completed tasks, including:
   1) initial task load,
   2) adding a task,
   3) toggling a task done/undone,
   4) deleting a task,
   5) clearing completed tasks.
5. When the “Clear completed” control is in a non-actionable state, the system shall not issue the API call `DELETE /api/tasks?done=true` as a result of user interaction with that control.

### Acceptance criteria
- Given there are no completed tasks, the “Clear completed” control is visibly disabled (or hidden) and cannot be used to trigger a clear operation.
- Given at least one completed task exists, the “Clear completed” control is visibly enabled (or shown) and clicking it removes all completed tasks from the list.
- When the user marks the first task as completed, the “Clear completed” control becomes enabled (or visible) without a page reload.
- When the user un-completes the last completed task (so completed count becomes zero), the “Clear completed” control becomes disabled (or hidden) without a page reload.
- When the user clears completed tasks and none remain, the “Clear completed” control becomes disabled (or hidden) immediately after the list refreshes.

### UI impact
- The “Clear completed” button in the filter bar (`<button id="clear-completed" ...>`) will change state based on whether any tasks are completed:
  - Disabled/muted or hidden when zero tasks are done.
  - Enabled/normal or shown when one or more tasks are done.
- No changes to the task list layout or filter buttons are required.

### API/data impact
- None. The existing endpoint `DELETE /api/tasks?done=true` remains unchanged; this story only constrains when the UI may call it.

## Non-functional requirements
- Validation & error handling: UI state changes must not suppress existing error messaging for failed network requests; if a clear request fails while enabled, the current error message behavior remains.
- Performance: Recomputing the enabled/disabled state must be O(n) over the current in-memory task array and occur as part of the existing render cycle without noticeable delay for typical demo-sized lists.
- Compatibility: Must work in modern evergreen browsers supported by the current app (plain ES6 JavaScript, no new frameworks).

## Assumptions and out of scope
- Assumption: “Disable” means using the HTML `disabled` attribute and/or CSS-muted styling, or alternatively fully hiding the button; either approach is acceptable as long as the button cannot trigger the API call when there are no completed tasks.
- Out of scope: Adding confirmation dialogs for clearing, adding counters, inline editing, keyboard shortcuts, or persistence changes.
