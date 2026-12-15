# KEEP-2 Changes Summary

## Story: KEEP-133 — “Clear completed” bulk action

### Backend (build configuration)
- **pom.xml**
  - **Reverted out-of-scope E2E setup**:
    - Removed Playwright test dependency.
    - Removed `maven-surefire-plugin` split execution for `*E2ETest.java`.
    - Removed `playwright.version` property.
  - **Why:** Restore scope to unit/WebMvc tests only; reduce build complexity and unnecessary dependency downloads.

### Frontend (robust filter button handling)
- **src\main\resources\static\index.html**
  - Removed `filter-button` class from the **Clear completed** button.
  - **Why:** Avoid coupling the clear action button to filter button JS logic.

- **src\main\resources\static\app.js**
  - Updated `.filter-button` click binding to **guard against missing `data-filter`** before calling `selectFilter`.
  - **Why:** Prevent unexpected behavior if any non-filter buttons share styling or class names.

## Review follow-ups (not applied due to pipeline constraints)
- Suggested deletion of accidental/untracked artifacts (e.g., `docs/test`, `scripts/*.log`, `src/test/resources`) could not be performed because this step:
  - forbids deleting files, and
  - forbids editing files outside `src/` and `pom.xml` (so `.gitignore` changes are also disallowed).
