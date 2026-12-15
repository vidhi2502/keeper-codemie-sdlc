package com.keeper.e2e.keep2;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.RequestOptions;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * E2E (headless browser) checks for KEEP-138.
 *
 * Run with: mvn -Pe2e verify -De2e=true
 * Requires a locally running app at -Dkeeper.baseUrl (default http://localhost:8080).
 */
public class Keep138DisableClearCompletedButtonE2ETest {

    private static final String DEFAULT_BASE_URL = "http://localhost:8080";

    private Playwright playwright;
    private Browser browser;
    private BrowserContext context;
    private Page page;
    private String baseUrl;

    @BeforeEach
    void setUp() {
        baseUrl = System.getProperty("keeper.baseUrl", DEFAULT_BASE_URL);

        playwright = Playwright.create();
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(true));
        context = browser.newContext(new Browser.NewContextOptions().setBaseURL(baseUrl));

        // Full reset without backend changes: enumerate all tasks, then delete by id.
        // (Ignore failures - best effort.)
        APIRequestContext request = playwright.request().newContext(new APIRequest.NewContextOptions().setBaseURL(baseUrl));
        try {
            APIResponse response = request.get("/api/tasks");
            if (response.ok() && response.body() != null) {
                String json = response.text();
                // Minimal parsing to avoid adding dependencies: extract numeric ids from "\"id\":<n>".
                java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("\\\"id\\\"\\s*:\\s*(\\d+)").matcher(json);
                java.util.Set<String> ids = new java.util.LinkedHashSet<>();
                while (matcher.find()) {
                    ids.add(matcher.group(1));
                }
                for (String id : ids) {
                    request.delete("/api/tasks/" + id, RequestOptions.create());
                }
            }
        } catch (Exception ignored) {
            // best effort
        } finally {
            request.dispose();
        }

        page = context.newPage();
    }

    @AfterEach
    void tearDown() {
        if (context != null) {
            context.close();
        }
        if (browser != null) {
            browser.close();
        }
        if (playwright != null) {
            playwright.close();
        }
    }

    @Test
    void keep138_clearCompletedDisabledWhenNoCompletedTasks_andEnabledWhenAnyDone() {
        page.navigate("/");

        Locator clearCompleted = page.locator("#clear-completed");
        assertTrue(clearCompleted.isDisabled(), "Expected Clear completed to be disabled initially");

        // Add active task (unique title to avoid cross-test interference).
        String title = "KEEP-138 Active task " + System.nanoTime();
        page.fill("#task-title", title);
        page.click("#task-form button[type=submit]");
        assertTrue(clearCompleted.isDisabled(), "Expected Clear completed to remain disabled with only active tasks");

        Locator taskRow = page.locator(".task-item", new Page.LocatorOptions().setHasText(title));
        Locator checkbox = taskRow.locator("input[type=checkbox]");

        // Mark the task done
        checkbox.check();
        assertFalse(clearCompleted.isDisabled(), "Expected Clear completed to be enabled once a task is completed");

        // Un-complete the last completed task
        checkbox.uncheck();
        assertTrue(clearCompleted.isDisabled(), "Expected Clear completed to be disabled when there are no completed tasks");
    }

    @Test
    void keep138_clickOnDisabledClearCompletedDoesNotTriggerRequest() {
        final int[] clearCalls = {0};
        page = context.newPage();

        page.onRequest(request -> {
            if ("DELETE".equals(request.method()) && request.url().contains("/api/tasks?done=true")) {
                clearCalls[0]++;
            }
        });

        page.navigate("/");

        Locator clearCompleted = page.locator("#clear-completed");
        assertTrue(clearCompleted.isDisabled(), "Expected Clear completed to be disabled initially");

        // If the button is disabled, Playwright will throw if we use click().
        // Use dispatchEvent to attempt to trigger click handlers.
        clearCompleted.dispatchEvent("click");

        assertEquals(0, clearCalls[0], "Expected no API requests when Clear completed is disabled");
    }
}
