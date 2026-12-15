package com.keeper.e2e.keep2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import java.util.UUID;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

/** E2E tests for KEEP-143 (KEEP-2): inline task rename (Edit + Enter/Esc). */
class Keep143RenameTaskE2ETest {

    private static Playwright playwright;
    private static Browser browser;

    private BrowserContext context;
    private Page page;

    private String baseUrl() {
        return System.getProperty("keeper.baseUrl", "http://localhost:8080");
    }

    @BeforeAll
    static void beforeAll() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch();
    }

    @AfterAll
    static void afterAll() {
        if (browser != null) {
            browser.close();
        }
        if (playwright != null) {
            playwright.close();
        }
    }

    @BeforeEach
    void setUp() {
        context = browser.newContext();
        page = context.newPage();
        page.setDefaultTimeout(5000);
        page.setDefaultNavigationTimeout(10000);

        page.navigate(baseUrl() + "/");
    }

    @AfterEach
    void tearDown() {
        if (context != null) {
            context.close();
        }
    }

    @Test
    @Timeout(30)
    void keep143_enterEditMode_fromEditButton_showsPrefilledInput() {
        String originalTitle = uniqueTitle("Buy milk");
        createTask(originalTitle);

        clickEditForTask(originalTitle);

        // Prefilled input should exist and have the current title.
        Locator input = editInputForTask(originalTitle);
        input.waitFor();
        assertEquals(originalTitle, input.inputValue());
    }

    @Test
    @Timeout(30)
    void keep143_saveUpdatedTitle_withEnter_updatesListImmediately() {
        String originalTitle = uniqueTitle("Buy milk");
        String newTitle = uniqueTitle("Buy oat milk");
        createTask(originalTitle);

        clickEditForTask(originalTitle);
        Locator input = editInputForTask(originalTitle);
        input.fill(newTitle);
        input.press("Enter");

        // Row should exit edit mode and show new title.
        page.locator(".task-title", new Page.LocatorOptions().setHasText(newTitle)).waitFor();
        assertEquals(0, page.locator("input.task-edit-input").count());
    }

    @Test
    @Timeout(30)
    void keep143_cancelEditing_withEscape_restoresOriginalTitle() {
        String originalTitle = uniqueTitle("Buy milk");
        String newTitle = uniqueTitle("Buy oat milk");
        createTask(originalTitle);

        clickEditForTask(originalTitle);
        Locator input = editInputForTask(originalTitle);
        input.fill(newTitle);
        input.press("Escape");

        page.locator(".task-title", new Page.LocatorOptions().setHasText(originalTitle)).waitFor();
        assertEquals(0, page.locator(".task-title", new Page.LocatorOptions().setHasText(newTitle)).count());
    }

    @Test
    @Timeout(30)
    void keep143_rejectBlankTitle_withEnter_showsErrorAndKeepsEditMode() {
        String originalTitle = uniqueTitle("Buy milk");
        createTask(originalTitle);

        clickEditForTask(originalTitle);
        Locator input = editInputForTask(originalTitle);
        input.fill("   ");
        input.press("Enter");

        Locator error = page.locator("#error-message");
        error.waitFor();
        assertEquals(true, error.isVisible());
        assertEquals(true, error.innerText().trim().length() > 0);

        // Edit mode remains active.
        assertEquals(1, page.locator("input.task-edit-input").count());
    }

    @Test
    @Timeout(30)
    void keep143_persistRenamedTitle_afterRefresh() {
        String originalTitle = uniqueTitle("Buy milk");
        String newTitle = uniqueTitle("Buy oat milk");
        createTask(originalTitle);

        clickEditForTask(originalTitle);
        Locator input = editInputForTask(originalTitle);
        input.fill(newTitle);
        input.press("Enter");
        page.locator(".task-title", new Page.LocatorOptions().setHasText(newTitle)).waitFor();

        page.reload();

        page.locator(".task-title", new Page.LocatorOptions().setHasText(newTitle)).waitFor();
    }

    @Test
    @Timeout(30)
    void keep143_onlyOneTaskEditable_startingAnotherCancelsPreviousWithoutSaving() {
        String taskA = uniqueTitle("Task A");
        String taskB = uniqueTitle("Task B");
        String taskAEdited = taskA + " edited";
        createTask(taskA);
        createTask(taskB);

        clickEditForTask(taskA);
        Locator inputA = editInputForTask(taskA);
        inputA.fill(taskAEdited);

        clickEditForTask(taskB);

        // Task B should be in edit mode.
        Locator inputB = editInputForTask(taskB);
        inputB.waitFor();
        assertEquals(taskB, inputB.inputValue());

        // Task A edit should have been canceled without saving.
        assertEquals(0, taskRowByTitle(taskA).locator("input.task-edit-input").count());
        page.locator(".task-title", new Page.LocatorOptions().setHasText(taskA)).waitFor();
        assertEquals(0, page.locator(".task-title", new Page.LocatorOptions().setHasText(taskAEdited)).count());
    }

    private void createTask(String title) {
        Locator input = page.locator("#new-task");
        input.fill(title);
        input.press("Enter");
        page.locator(".task-title", new Page.LocatorOptions().setHasText(title)).waitFor();
    }

    private void clickEditForTask(String title) {
        Locator taskRow = taskRowByTitle(title);
        taskRow.locator("button.edit-button").click();
    }

    private Locator editInputForTask(String title) {
        Locator taskRow = taskRowByTitle(title);
        return taskRow.locator("input.task-edit-input");
    }

    private Locator taskRowByTitle(String title) {
        return page.locator(".task-item", new Page.LocatorOptions()
                .setHas(page.locator(".task-title", new Page.LocatorOptions().setHasText(title))));
    }

    private String uniqueTitle(String prefix) {
        return prefix + " " + UUID.randomUUID().toString().substring(0, 8);
    }
}
