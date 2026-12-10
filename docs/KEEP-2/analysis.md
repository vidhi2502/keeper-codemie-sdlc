# KEEP-2 - Analysis

## App summary
Keeper is a simple to-do web app with a Spring Boot REST API and a plain HTML/CSS/JS frontend. Users can add tasks, mark them done/undone, delete them, and filter tasks by All/Active/Done.

## Full approved list
1. **Search box to filter tasks by text (works with All/Active/Done)**
   - Visible in the app: Type in a “Search” input and the list instantly narrows to tasks whose titles contain the text; clearing the search shows all tasks again.
   - Evidence: No search input exists in `src/main/resources/static/index.html` and filtering logic in `src/main/resources/static/app.js` only supports status filters (`selectedFilter`).
   - Why it matters: Makes lists usable once you have more than a handful of tasks.

## Jira mapping
| Item | Jira story key | Status |
|------|----------------|--------|
| Search box to filter tasks by text (works with All/Active/Done) | KEEP-126 | Created |

- Jira epic key: **KEEP-118**
- Confluence page: **KEEP-2 - Analysis** (published after this commit)
