Pipeline key: KEEP-2

# 1. Architecture
- **Current architecture:** Single-page app served as static files by Spring Boot. Frontend (plain HTML/CSS/JS) calls a REST API to manage tasks. Tasks are stored in-memory via a repository (no DB).
- **Change for KEEP-124:** **Frontend-only** enhancement. Add a search input and filter tasks in the browser by title substring, combined with existing All/Active/Done filter. **No backend/API/repository changes.**

```mermaid
flowchart LR
  B[Browser] -->|loads| H[src/main/resources/static/index.html]
  B -->|loads| J[src/main/resources/static/app.js]
  B -->|loads| C[src/main/resources/static/styles.css]

  J -->|fetch| API[Spring Boot REST API]
  API --> TC[TaskController]
  TC --> TR[TaskRepository (in-memory)]
```

# 2. High-Level Design

## KEEP-124 — Search tasks by text (client-side)
### Components affected
- Frontend:
  - `src/main/resources/static/index.html` (add search input markup)
  - `src/main/resources/static/app.js` (add search state + combined filtering logic)
  - `src/main/resources/static/styles.css` (optional: styling for the new input, keep minimal)
- Backend: **No changes**

### Endpoints (new/changed)
- **None.** Existing endpoints continue to be used as-is (e.g., GET `/api/tasks`, POST `/api/tasks`, PATCH `/api/tasks/{id}`, DELETE `/api/tasks/{id}`), but **no search query params** and **no new calls** on typing.

### Data model changes
- **None** (no new fields; tasks remain `{ id, title, done }`).
- New frontend state variable:
  - `searchQuery: string` (trimmed for matching; whitespace-only treated as empty)

### Key decisions (and why)
- **Client-side filtering only** — required by the approved scope; avoids backend changes.
- **Case-insensitive substring match on title** — matches FRD and is simple/predictable.
- **Intersection of filters (status + search)** — aligns with “working together with All/Active/Done.”
- **Preserve search text across filter button clicks** — FRD requirement and improves usability.
- **No debouncing initially** — lists are small; keep implementation simple and responsive.

# 3. Low-Level Design

## Files to change / create

### 1) `src/main/resources/static/index.html` (change)
**Goal:** Add a search input near the existing filter controls.

**Add markup (conceptually):**
- A labeled input:
  - `<label for="task-search" class="sr-only">Search tasks</label>` (or visible label)
  - `<input id="task-search" type="text" placeholder="Search tasks…" />`
- Place it above the task list (and near filter buttons).

**Accessibility:**
- Ensure the input has either:
  - a visible `<label>`, or
  - an offscreen label (`sr-only`) plus placeholder.

### 2) `src/main/resources/static/app.js` (change)
**Goal:** Maintain a `searchQuery` state and apply it during rendering along with existing status filter.

**Add/modify state:**
- `let searchQuery = "";`

**New functions (or integrate into existing ones):**
- `function setSearchQuery(value)`
  - sets `searchQuery = value.trim()`
  - triggers `render()`
- `function matchesSearch(task)`
  - if `searchQuery === ""` return `true`
  - else `task.title.toLowerCase().includes(searchQuery.toLowerCase())`
- `function applyFilters(tasks)`
  - apply existing `selectedFilter` logic first or second (either is fine)
  - apply `matchesSearch` to produce `visibleTasks`

**Event wiring:**
- On DOM load (where existing listeners are attached):
  - `document.getElementById("task-search").addEventListener("input", (e) => setSearchQuery(e.target.value));`

**Render changes:**
- Wherever tasks are currently filtered for All/Active/Done, adjust to:
  - `visibleTasks = tasks.filter(task => matchesStatus(task) && matchesSearch(task))`
- Empty state:
  - If `visibleTasks.length === 0`, show empty message.
  - Message text decision (minimal change, still aligned with FRD):  
    - If `searchQuery !== ""`: “No tasks match your search.”  
    - Else keep existing empty message for the status filter.

**No network calls on search changes:**
- Confirm render path uses the existing in-memory `tasks` array and does not re-fetch on `input`.

### 3) `src/main/resources/static/styles.css` (optional change)
**Goal:** Minimal styling so the search field fits the page.
- Add a `.search-input` style (width, padding, margin) if needed.
- If using `sr-only` label, add a common visually-hidden CSS helper class.

## DTOs and schema
- **No new DTOs.**
- **No database.**
- Frontend state:
  - `searchQuery: string` (trimmed)
  - existing `selectedFilter: "all" | "active" | "done"` (or equivalent)
  - existing `tasks: Array<{id: number|string, title: string, done: boolean}>`

## Validation and error handling rules
- Treat `null/undefined` titles defensively (shouldn’t happen): `const title = (task.title || "")`.
- Search input:
  - whitespace-only => treat as empty (`trim()`).
  - any other characters allowed; no regex evaluation; no exceptions thrown.
- If existing API calls fail (e.g., load tasks), search should still work on whatever is currently in memory (likely empty list) without errors.

# 4. Wireframes

## Main screen (after change)
```
+------------------------------------------------------+
| Keeper                                                |
|------------------------------------------------------|
| [ New task title ......................... ][ Add ]   |
|                                                      |
| [ Search tasks... ________________________________ ]  |  <-- new
|                                                      |
| Filter: [All] [Active] [Done]                         |
|------------------------------------------------------|
| Tasks list:                                           |
|  - [ ] Pay rent                          [Delete]     |
|  - [x] Email Bob                         [Delete]     |
|                                                      |
| (Empty-state message shown here when no matches)      |
+------------------------------------------------------+
```

Please review this design. Tell me what to change, or approve it to continue. 
