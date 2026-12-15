# KEEP-2 — Analysis

## App summary
Keeper is a single-user to-do web app served by Spring Boot: a plain HTML/CSS/JS page backed by a REST API. In the browser you can add tasks, search by text, mark tasks done/undone, delete tasks, and filter by All/Active/Done; tasks are stored in-memory and reset on app restart.

## Approved list
1. “Clear completed” bulk action  
   - Type: Gap  
   - Visible in the app: A “Clear completed” button removes all done tasks at once; the list and empty state update immediately.  
   - Evidence: Only single-item delete exists (src\main\resources\static\app.js deleteTask()); backend only has DELETE /api/tasks/{id} (src\main\java\com\keeper\task\TaskController.java).  
   - Why it matters: Keeps lists tidy and demonstrates multi-item operations.  
   - Effort: Medium

## Jira mapping
Epic: **KEEP-118** (Keeper Enhancements - KEEP-2)

| Item | Title | Jira story | Result |
|---:|---|---|---|
| 1 | “Clear completed” bulk action | KEEP-133 | Created |

Confluence page: KEEP-2 - Analysis
