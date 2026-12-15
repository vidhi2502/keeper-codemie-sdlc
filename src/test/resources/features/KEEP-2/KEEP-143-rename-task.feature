@KEEP-143 @KEEP-2
Feature: KEEP-143 Inline edit task title (rename)
  As a Keeper user
  I want to rename a task inline
  So that I can correct or update task titles without deleting and re-adding

  @KEEP-143 @KEEP-2
  Scenario: Enter edit mode from the task row
    # AC: clicking Edit (or dblclick title) switches row to edit mode with prefilled input
    Given the Keeper app is running
    And I am on the Keeper home page
    And I create a task titled "Buy milk"
    When I click Edit on the task titled "Buy milk"
    Then the task titled "Buy milk" should be in edit mode with the title prefilled

  @KEEP-143 @KEEP-2
  Scenario: Save an updated title with Enter
    # AC: Enter with non-empty title saves and shows updated title immediately
    Given the Keeper app is running
    And I am on the Keeper home page
    And I create a task titled "Buy milk"
    When I click Edit on the task titled "Buy milk"
    And I change the edit title to "Buy oat milk"
    And I press Enter in the edit input
    Then the task list should include a task titled "Buy oat milk"
    And the task titled "Buy oat milk" should not be in edit mode

  @KEEP-143 @KEEP-2
  Scenario: Cancel editing with Escape
    # AC: Esc cancels and restores original title
    Given the Keeper app is running
    And I am on the Keeper home page
    And I create a task titled "Buy milk"
    When I click Edit on the task titled "Buy milk"
    And I change the edit title to "Buy oat milk"
    And I press Escape in the edit input
    Then the task list should include a task titled "Buy milk"
    And the task list should not include a task titled "Buy oat milk"

  @KEEP-143 @KEEP-2
  Scenario: Reject saving a blank title
    # AC: Enter with blank title does not change title, stays in edit mode, error visible
    Given the Keeper app is running
    And I am on the Keeper home page
    And I create a task titled "Buy milk"
    When I click Edit on the task titled "Buy milk"
    And I change the edit title to "   "
    And I press Enter in the edit input
    Then an error message should be visible
    And the task titled "Buy milk" should be in edit mode

  @KEEP-143 @KEEP-2
  Scenario: Persist renamed title after page refresh
    # AC: after successful rename, refresh still shows renamed title (server still running)
    Given the Keeper app is running
    And I am on the Keeper home page
    And I create a task titled "Buy milk"
    When I click Edit on the task titled "Buy milk"
    And I change the edit title to "Buy oat milk"
    And I press Enter in the edit input
    And I refresh the page
    Then the task list should include a task titled "Buy oat milk"

  @KEEP-143 @KEEP-2
  Scenario: Only one task can be edited at a time
    # FR: entering edit mode on another task cancels the current edit without saving
    Given the Keeper app is running
    And I am on the Keeper home page
    And I create a task titled "Task A"
    And I create a task titled "Task B"
    When I click Edit on the task titled "Task A"
    And I change the edit title to "Task A edited"
    And I click Edit on the task titled "Task B"
    Then the task titled "Task A" should not be in edit mode
    And the task titled "Task B" should be in edit mode with the title prefilled
    And the task list should not include a task titled "Task A edited"
