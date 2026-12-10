# KEEP-2 — Analysis

## App summary
Keeper is a lightweight to-do web app. Users can add tasks, mark them done/undone, delete them, and filter by All/Active/Done.

## Full approved list
1. **Search box (filter by title substring)**; Type: Enhancement; Visible in the app: Typing in a “Search tasks…” field instantly narrows the visible list (working together with All/Active/Done filter); clearing search shows all again; Evidence: Current `visibleTasks()` in `src/main/resources/static/app.js` filters only by done/active, no text query; Why it matters: Helps users manage longer lists and is easy to demo; Effort: Low.

## Jira tracking
**Epic:** KEEP-118 (Keeper Enhancements - KEEP-2)  
**Confluence page:** KEEP-2 - Analysis (published after this commit)

| Item | Jira Story | Result |
|---|---|---|
| Search box (filter by title substring) | KEEP-123 | Created |
