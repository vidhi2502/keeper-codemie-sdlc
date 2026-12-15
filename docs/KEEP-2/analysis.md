# KEEP-2 Analysis

## App summary
Keeper is a single-page to-do app with a Spring Boot REST API backend and a plain HTML/CSS/JS frontend. In the browser you can add tasks, mark them done/undone, delete them, search by text, filter (All/Active/Done), and clear completed tasks; storage is in-memory so tasks reset on restart.

## Approved list
1. **Inline edit task title (rename)**  
   - Type: Gap  
   - Visible in the app: Click an “Edit” action on a task (or double-click the title), change the text, press Enter to save (or Esc to cancel), and see the updated title immediately in the list.  
   - Evidence: UI currently only supports add/toggle/delete/filters/search/clear-completed (src/main/resources/static/app.js, src/main/resources/static/index.html). Backend only supports PATCH for done (TaskController.updateTask) and has no route to change title (src/main/java/com/keeper/task/TaskController.java).  
   - Why it matters: Renaming is a core to-do workflow—users often need to clarify or fix task text after creating it.  
   - Effort: Medium

## Jira mapping
Epic: **KEEP-118** (Keeper Enhancements - KEEP-2)

| # | Item | Jira Story | Result |
|---:|------|-----------|--------|
| 1 | Inline edit task title (rename) | KEEP-143 | Created |

Confluence page: KEEP-2 - Analysis
