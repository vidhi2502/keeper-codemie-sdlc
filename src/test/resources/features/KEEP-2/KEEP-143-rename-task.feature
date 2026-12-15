Feature: KEEP-143 Inline edit task title (rename)

  Scenario: Rename a task title and persist the change in memory
    Given the Keeper app is running
    When I create a task titled "Buy milk"
    And I rename the task to "Buy oat milk"
    Then the task list should include a task titled "Buy oat milk"

  Scenario: Reject blank task title rename
    Given the Keeper app is running
    When I create a task titled "Buy milk"
    And I attempt to rename the task to "   "
    Then the rename should fail with a validation error
