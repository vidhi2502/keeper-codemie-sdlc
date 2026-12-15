Pipeline key: KEEP-2

# 1. Architecture

## Current architecture (as-is)
- Spring Boot 3 (Java 17) serves:
  - Static frontend from `src/main/resources/static` (plain HTML/CSS/JS)
  - REST API under `/api/tasks` for CRUD operations
- Tasks are held client-side in an in-memory array (loaded via `GET /api/tasks`).
- Backend persists tasks in-memory via `TaskRepository`.

## Change introduced by KEEP-128
- Add a client-side search input to filter the displayed tasks by title.
- No backend/API or data-model changes.

```mermaid
flowchart LR
    B[Browser]

    subgraph FE[Frontend: static files]
      H[index.html]
      J[app.js]
      C[style.css]
    end

    subgraph BE[Spring Boot REST API]
      TC[TaskController]
      TS[TaskService]
      TR[TaskRepository\n(in-memory)]
    end

    B -->|GET /| H
    B -->|GET /app.js| J
    B -->|GET /style.css| C

    J -->|fetch| TC
    TC --> TS --> TR

    %% search is local
    J -. filters locally .-> J
```

# 2. High-Level Design

## KEEP-128 — Search box to filter tasks by text (works with All/Active/Done)

### Components affected
- Frontend:
  - `src/main/resources/static/index.html` (add search input)
  - `src/main/resources/static/app.js` (store current search term; apply combined filter)
  - `src/main/resources/static/style.css` (optional minor styling to fit new input)
- Backend: no changes.

### New or changed endpoints
- None.
  - Existing endpoints remain:
    - `GET /api/tasks`
    - `POST /api/tasks`
    - `PATCH /api/tasks/{id}`
    - `DELETE /api/tasks/{id}`

### Data model changes
- None.
  - Uses existing `Task` JSON fields: `id: number`, `title: string`, `done: boolean`.

### Key decisions (with reason)
- Client-side filtering only (reason: FRD requires no API changes and tasks are already loaded in the browser).
- Combine filters by applying status filter first, then text search (reason: matches FRD ordering and simplifies reasoning/testing).
- Preserve search text across filter button changes by storing `searchQuery` in JS state (reason: explicit FRD requirement).
- Trim and lowercase query before matching (reason: FRD requires trimming and case-insensitive substring search).
- Empty state message depends on *total tasks* vs *displayed tasks* (reason: FRD requirement differentiating “No tasks yet.” vs “No tasks match this filter.”).

# 3. Low-Level Design

## Files to change

### 3.1 `src/main/resources/static/index.html`
**Change summary:** add a labeled search input in the Tasks section near the filter buttons.

**Elements to add**
- A `<div>` or similar container (class e.g. `task-search`) placed between the `<h2>` and the filters, or between filters and list (either is acceptable as long as it’s “near” the filters).
- A `<label for="task-search">Search tasks</label>`
- An `<input id="task-search" type="search" autocomplete="off" placeholder="Search tasks">`

**Accessibility**
- Ensure the input is associated with its label via `for`/`id`.
- No additional ARIA required beyond the label.

### 3.2 `src/main/resources/static/app.js`
**Change summary:** track search text, apply it in `visibleTasks()`, and update empty-state logic based on combined filters.

**New state**
- `let searchQuery = "";` (module-level)

**New DOM reference**
- `const taskSearchInput = document.querySelector("#task-search");`

**Functions to change**

1) `visibleTasks()`
- Current behavior: returns tasks filtered only by `selectedFilter`.
- New behavior:
  - Determine base list from `selectedFilter` (same as now).
  - Compute normalized query:
    - `const query = searchQuery.trim().toLowerCase();`
  - If query is empty: return base list.
  - Else return base list filtered by title substring:
    - `task.title.toLowerCase().includes(query)`

2) `renderTasks()`
- Keep rendering loop intact (still uses `visibleTasks()` result).
- Empty message logic:
  - If `tasks.length === 0`: message = `"No tasks yet."`
  - Else if `displayedTasks.length === 0`: message = `"No tasks match this filter."`
  - Else: keep hidden.

**New event listener**
- On search input `input` event:
  - Update `searchQuery = taskSearchInput.value` (raw value; trimming is handled at filtering time).
  - Call `renderTasks()`.

**Interaction with existing filter buttons**
- `selectFilter(filter)` remains the same except it should not clear `searchQuery`.
- Clicking All/Active/Done should call `renderTasks()`, which will use both the status filter and the current query.

**Error handling**
- No new network calls; therefore, no new error types.
- Search filtering must not call `showError()`.

### 3.3 `src/main/resources/static/style.css`
**Change summary:** optional styling for the search row.

- Add styles for a new container class (e.g. `.task-search`) consistent with existing spacing.
- Add width styling for the search input so it aligns with the task input.

(Exact CSS decisions should match existing style conventions; keep minimal.)

## DTOs and data schema
- No new DTOs.
- No schema/database.

## Validation and error handling rules
- Search input:
  - Accept any string.
  - Matching uses `trim()` and case-insensitive substring match.
  - Clearing search (empty or whitespace-only) reverts to status-filter-only results.
- Empty state message:
  - If `tasks.length === 0` → always show `"No tasks yet."` regardless of search.
  - Else if combined filter yields no results → show `"No tasks match this filter."`.

# 4. Wireframes

## Main screen (Tasks section) after change

+--------------------------------------------------+
| Keeper Tasks                                     |
|                                                  |
| [Task title __________________________] [Add]     |
| (error message area)                             |
|                                                  |
| Tasks                                            |
| Search tasks: [______________________________]   |
| [All] [Active] [Done]                            |
|                                                  |
| - [ ] Buy milk                         [Delete]  |
| - [x] Pay rent                         [Delete]  |
|                                                  |
| (Empty state, when applicable)                   |
|   "No tasks yet."                               |
|   OR                                             |
|   "No tasks match this filter."                 |
+--------------------------------------------------+

## Empty state: tasks exist but none match combined filters

Tasks
Search tasks: ["abc"]
[All] [Active] [Done]

(No list items)
"No tasks match this filter."
