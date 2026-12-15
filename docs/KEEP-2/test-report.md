# KEEP-2 - Test Report

- Date: 2026-12-15
- Environment: Windows (PowerShell), local app at http://localhost:8080

## Run summary

- App health check: **PASS** (GET http://localhost:8080/api/tasks returned 200)
- Playwright browser install (chromium): **FAILED**
  - Command: `mvn -q exec:java "-Dexec.mainClass=com.microsoft.playwright.CLI" "-Dexec.args=install chromium"`
  - Error: `Failed to execute goal org.codehaus.mojo:exec-maven-plugin:3.8.0:java ... com.microsoft.playwright.CLI`

## Test totals (Surefire)

- Passed: 0
- Failed: 0
- Skipped: 0

> Note: Maven Surefire did not execute any tests due to test pattern mismatch, therefore no surefire reports were generated.

## Scenarios

| Story key | Scenario | Result |
|---|---|---|
| KEEP-143 | Enter edit mode from the task row | FAIL (not executed) |
| KEEP-143 | Save an updated title with Enter | FAIL (not executed) |
| KEEP-143 | Cancel editing with Escape | FAIL (not executed) |
| KEEP-143 | Reject saving a blank title | FAIL (not executed) |
| KEEP-143 | Persist renamed title after page refresh | FAIL (not executed) |
| KEEP-143 | Only one task can be edited at a time | FAIL (not executed) |

## Failures / errors

### 1) Surefire: no tests matched

- Command attempted:
  - `mvn test "-De2e=true" "-Dtest=com.keeper.e2e.KEEP2.*" "-Dsurefire.timeout=300"`
- Error:
  - `No tests matching pattern "com.keeper.e2e.KEEP2.*" were executed!`

- Retry attempted (per instructions):
  - `mvn test "-De2e=true" "-Dtest=com/keeper/e2e/KEEP2/**" "-Dsurefire.timeout=300"`
- Error:
  - `No tests matching pattern "com/keeper/e2e/KEEP2/**" were executed!`

### 2) Playwright install failed

- Error:
  - `Failed to execute goal org.codehaus.mojo:exec-maven-plugin:3.8.0:java ... com.microsoft.playwright.CLI`
