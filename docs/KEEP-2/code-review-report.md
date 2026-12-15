# KEEP-2 Code Review Report (Post-Fix)

## Approved review (source: `.drafts\\KEEP-2\\review.md`)

Verdict: Needs changes

Findings:
1. Severity: High — pom.xml (maven-surefire-plugin config) — Unplanned/unused E2E setup (Playwright dependency + Surefire execution split) was added, plus new E2E test sources/resources appear untracked. This is out of scope for KEEP-133 (plan/design only called for repository/service/controller WebMvc/unit tests) and it complicates the build (extra dependency downloads, split test executions).
   - Suggested fix: Revert the Playwright dependency and Surefire plugin changes, and remove the untracked E2E-related directories/files (`src\\test\\java\\com\\keeper\\e2e\\`, `src\\test\\resources\\`, plus any docs/test or scripts logs). Keep only the unit/WebMvc tests specified in the plan.

2. Severity: Medium — repo root (git status: untracked docs/test, scripts/*.log, src/test/resources) — Non-source artifacts and logs are present as untracked files. These are likely accidental and risk being committed later.
   - Suggested fix: Delete these files locally and/or add appropriate `.gitignore` entries (if this repo’s policy allows), but do not commit log files.

3. Severity: Medium — src\\main\\resources\\static\\index.html (button classes) — The new “Clear completed” button uses `filter-button` styling, which is fine, but it will also participate in any JS that assumes `.filter-button` elements all have a `data-filter` attribute (depending on existing app.js logic). If current code iterates `.filter-button` and reads `dataset.filter` blindly, this can cause unexpected behavior.
   - Suggested fix: Either (a) ensure app.js filter-button click handler checks for presence of `data-filter` before using it, or (b) remove `filter-button` class from the clear button and style it separately to avoid coupling.

4. Severity: Low — src\\main\\java\\com\\keeper\\task\\TaskController.java (deleteCompletedTasks) — Query param validation is strict and matches the design (“true” only), but the controller currently treats `done=True` as invalid (case-sensitive). That matches the design, but consider documenting it in API docs/README if you have them.
   - Suggested fix: Optional: add a short note in README/API section; otherwise OK.

## Fix status by finding

### 1) High — pom.xml: remove out-of-scope E2E/Playwright and Surefire split
**Status:** Fixed

**What changed:**
- `pom.xml`
  - Removed Playwright dependency.
  - Removed `maven-surefire-plugin` execution split for `*E2ETest.java`.
  - Removed `playwright.version` property.

**Notes:**
- The out-of-scope E2E test files under `src\\test\\java\\com\\keeper\\e2e\\...` and `src\\test\\resources\\...` were **not deleted** due to pipeline constraint: *edit only `src/` and `pom.xml`, and never delete files*. They remain present.

### 2) Medium — untracked artifacts/logs (docs/test, scripts/*.log, etc.)
**Status:** Not fixed (blocked by constraints)

**Reason:**
- The approved review suggests deleting untracked files and/or adding `.gitignore` rules.
- This pipeline step forbids deleting files and forbids editing files outside `src/` and `pom.xml` (so `.gitignore` and removing repo-root artifacts cannot be done here).

### 3) Medium — clear button uses `.filter-button` and may break JS assumptions
**Status:** Fixed

**What changed:**
- `src\\main\\resources\\static\\index.html`
  - Removed `filter-button` class from the **Clear completed** button.
- `src\\main\\resources\\static\\app.js`
  - Hardened filter click handler: it now checks that `button.dataset.filter` is present and non-empty before calling `selectFilter`.

### 4) Low — case-sensitive `done=true`
**Status:** Not fixed (intentionally)

**Reason:**
- The strict validation matches the approved design/requirements.
- Optional documentation in README was suggested, but editing docs outside allowed paths is not permitted in this pipeline step.
