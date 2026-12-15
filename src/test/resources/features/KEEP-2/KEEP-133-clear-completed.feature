Feature: Clear completed tasks
  As a user of Keeper
  I want to clear all completed tasks at once
  So that I can keep my task list focused on remaining work

  Background:
    Given the app is running

  # AC: When at least one task is marked done, clicking Clear completed removes all done tasks and leaves active tasks.
  # AC: UI updates without full page reload.
  # AC: Keep current filter and search query intact.
  @KEEP-133 @KEEP-2
  Scenario: Clear completed removes all done tasks and preserves current filter and search
    Given the task list contains:
      | title             | done  |
      | Buy milk          | false |
      | Pay rent          | true  |
      | Call mom          | true  |
      | Milk chocolate    | false |
    And I select the "All" filter
    And I type "milk" into the Search tasks input
    When I click the "Clear completed" button
    Then the Search tasks input value is "milk"
    And the "All" filter is selected
    And only the following tasks are shown:
      | title          |
      | Buy milk       |
      | Milk chocolate |

  # AC: Viewing Done filter and clearing: show "No tasks match this filter." if active tasks still exist.
  @KEEP-133 @KEEP-2
  Scenario: Clear completed from Done filter shows no matches message when active tasks remain
    Given the task list contains:
      | title     | done  |
      | Buy milk  | false |
      | Pay rent  | true  |
    And I select the "Done" filter
    When I click the "Clear completed" button
    Then the empty message is "No tasks match this filter."
    And the "Done" filter is selected

  # AC: If there are no remaining tasks, empty message is "No tasks yet."
  @KEEP-133 @KEEP-2
  Scenario: Clear completed shows "No tasks yet." when clearing the last remaining tasks
    Given the task list contains:
      | title    | done |
      | Pay rent | true |
    And I select the "All" filter
    When I click the "Clear completed" button
    Then the empty message is "No tasks yet."

  # AC: Allow invoking bulk clear when no completed tasks exist; list unchanged and no error displayed.
  @KEEP-133 @KEEP-2
  Scenario: Clear completed does nothing and shows no error when there are no done tasks
    Given the task list contains:
      | title        | done  |
      | Buy milk     | false |
      | Call mom     | false |
    And I select the "Active" filter
    When I click the "Clear completed" button
    Then only the following tasks are shown:
      | title    |
      | Buy milk |
      | Call mom |
    And no error message is displayed

  # AC: If server returns error, keep tasks displayed and show returned error message.
  @KEEP-133 @KEEP-2
  Scenario: Show server error message and keep list unchanged when clear completed fails
    Given the task list contains:
      | title     | done |
      | Pay rent  | true |
    And the server is configured to fail clearing completed tasks
    When I click the "Clear completed" button
    Then the error message is displayed
    And the task "Pay rent" is still shown