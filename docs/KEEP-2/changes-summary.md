# KEEP-2 — Changes Summary

## Story: KEEP-138 — Disable/disable “Clear completed” when there are no completed tasks

### Frontend
- **src/main/resources/static/style.css**
  - **What changed:** Scoped disabled styling from a global `button:disabled` selector to `#clear-completed:disabled`.
  - **Why:** Avoid unintended styling changes to other disabled buttons now or in future UI changes.

### E2E tests
- **src/test/java/com/keeper/e2e/keep2/Keep138DisableClearCompletedButtonE2ETest.java**
  - **What changed:**
    - Improved test isolation: performs a best-effort full reset by calling `GET /api/tasks` and deleting each task by id.
    - Uses a unique task title per run and scopes checkbox selection to the matching row.
    - Registers request listener before navigation in the request-assertion test.
    - Updated run instruction comment to reflect Failsafe/profile execution.
  - **Why:** Reduce flakiness across local/CI runs and ensure request observation is reliable.

### Build / test execution wiring
- **pom.xml**
  - **What changed:**
    - Removed invalid Surefire gating (`<skip>${e2e}!=true</skip>`) and removed the Surefire execution that ran E2E tests in the `test` phase.
    - Added property default `<e2e>false</e2e>`.
    - Added an `e2e` Maven profile activated by `-De2e=true` that configures `maven-failsafe-plugin` to run `**/*E2ETest.java` in `integration-test` + `verify`.
  - **Why:** Make E2E execution deterministic and follow Maven conventions (Surefire = unit tests; Failsafe = integration/E2E).

## Notes / constraints
- Review finding about removing untracked files under `scripts/` / `docs/test/` could not be addressed because this step is restricted to editing only `src/` and `pom.xml`.
