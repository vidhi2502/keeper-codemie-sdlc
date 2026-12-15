Feature: Search tasks by text
  As a user of Keeper
  I want to search tasks by typing text
  So that I can quickly find tasks, combined with status filters

  # Acceptance criteria: typing filters immediately, case-insensitive substring match
  @KEEP-128 @KEEP-2
  Scenario: Filter tasks by typing a case-insensitive substring
    Given the task list contains:
      | title           | done  |
      | Buy Milk        | false |
      | Pay rent        | true  |
      | Call mom        | false |
    When I type "milk" into the Search tasks input
    Then only the following tasks are shown:
      | title    |
      | Buy Milk |

  # Acceptance criteria: search combined with Active/Done filter
  @KEEP-128 @KEEP-2
  Scenario: Combine search with the Active filter
    Given the task list contains:
      | title      | done  |
      | Buy Milk   | false |
      | Milkshake  | true  |
      | Pay rent   | false |
    When I type "milk" into the Search tasks input
    And I select the "Active" filter
    Then only the following tasks are shown:
      | title    |
      | Buy Milk |

  # Acceptance criteria: clearing search restores status-filter-only view
  @KEEP-128 @KEEP-2
  Scenario: Clear search to restore the status-only filter results
    Given the task list contains:
      | title      | done  |
      | Buy Milk   | false |
      | Pay rent   | false |
    And I select the "Active" filter
    When I type "milk" into the Search tasks input
    And I clear the Search tasks input
    Then all active tasks are shown

  # Acceptance criteria: preserve search text when switching filters
  @KEEP-128 @KEEP-2
  Scenario: Preserve search text when switching between filters
    Given the task list contains:
      | title      | done  |
      | Buy Milk   | false |
      | Milkshake  | true  |
      | Pay rent   | false |
    When I type "milk" into the Search tasks input
    And I select the "Done" filter
    Then the Search tasks input value is "milk"
    And only the following tasks are shown:
      | title     |
      | Milkshake |

  # Acceptance criteria: tasks exist but no matches -> specific empty message
  @KEEP-128 @KEEP-2
  Scenario: Show "No tasks match this filter." when tasks exist but none match
    Given the task list contains:
      | title    | done  |
      | Buy Milk | false |
    When I type "xyz" into the Search tasks input
    Then the empty message is "No tasks match this filter."

  # Acceptance criteria: zero tasks -> No tasks yet regardless of search text
  @KEEP-128 @KEEP-2
  Scenario: Show "No tasks yet." when there are zero tasks regardless of search
    Given the task list is empty
    When I type "anything" into the Search tasks input
    Then the empty message is "No tasks yet."