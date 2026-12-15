# KEEP-2 Analysis

## App summary
Keeper is a single-user to-do web app served by Spring Boot 3: a plain HTML/CSS/JS UI talks to a REST API at `/api/tasks`. It currently supports creating tasks, listing them in creation order, marking them done/undone, deleting single tasks, filtering (All/Active/Done), searching by title, and clearing all completed tasks; tasks reset on app restart (in-memory store).

## Approved list
1. **Disable/hide “Clear completed” when there are no completed tasks**; Type (Gap); Visible in the app: when zero tasks are done, the “Clear completed” button is disabled (and optionally visually muted); when at least one task is done it becomes enabled; Evidence: the button is always enabled and always wired to call `DELETE /api/tasks?done=true` (`src\main\resources\static\index.html`, `src\main\resources\static\app.js`), regardless of task state; Why it matters: prevents no-op clicks and reduces accidental actions; Effort: Low.

## Jira mapping
Epic: **KEEP-118** (Keeper Enhancements - KEEP-2)

| # | Item title | Jira story key | Result |
|---:|---|---|---|
| 1 | Disable/hide “Clear completed” when there are no completed tasks | KEEP-138 | Created |

Confluence page: KEEP-2 - Analysis
