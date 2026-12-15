# KEEP-2 - Analysis

## App summary

Keeper is a single-user to-do web app served by Spring Boot: a plain HTML/CSS/JS page backed by a small REST API. Today you can add tasks, mark them done/undone, delete them, and filter by All/Active/Done; tasks are stored in-memory and reset on restart.

## Approved list (working scope)

2. Search box to filter tasks by text (works with All/Active/Done)
   - Type: Enhancement
   - Visible in the app: A “Search tasks” input filters the list live as the user types; empty search restores the list.
   - Evidence: Filters exist but there is no text search control or logic (src\main\resources\static\index.html nav.filters; src\main\resources\static\app.js visibleTasks()).
   - Why it matters: Makes the app usable once a list grows beyond a handful of items.
   - Effort: Low

## Jira mapping

Epic: KEEP-118 (Keeper Enhancements - KEEP-2)

| Item | Title | Jira story | Result |
|---:|---|---|---|
| 2 | Search box to filter tasks by text (works with All/Active/Done) | KEEP-128 | Created |

Confluence page: KEEP-2 - Analysis
