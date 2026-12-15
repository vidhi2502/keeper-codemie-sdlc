package com.keeper.e2e.keep2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.RequestOptions;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * KEEP-143 / KEEP-2
 *
 * UI-only editing interactions (Enter/Esc focus behavior) are validated by a shipped-script smoke check.
 * API effects (PATCH {title}) are validated via APIRequestContext.
 *
 * These tests require the app to already be running at -Dkeeper.baseUrl (default http://localhost:8080).
 */
class Keep143RenameTaskE2ETest {

    private static Playwright playwright;
    private static APIRequestContext request;

    private static String baseUrl() {
        return System.getProperty("keeper.baseUrl", "http://localhost:8080");
    }

    @BeforeAll
    static void beforeAll() {
        playwright = Playwright.create();
        request = playwright.request().newContext(new APIRequest.NewContextOptions()
                .setBaseURL(baseUrl()));
    }

    @AfterAll
    static void afterAll() {
        if (request != null) {
            request.dispose();
        }
        if (playwright != null) {
            playwright.close();
        }
    }

    @Test
    void keep143_uiWiring_editModeAndRenameRequestPresentInShippedScript() {
        APIResponse response = request.get("/app.js");
        assertEquals(200, response.status());
        String script = response.text();

        List<String> requiredSnippets = List.of(
                "editingTaskId",
                "startEdit",
                "cancelEdit",
                "task-edit-input",
                "edit-button",
                "dblclick",
                "Escape",
                "Enter",
                "JSON.stringify({ title");

        for (String snippet : requiredSnippets) {
            if (!script.contains(snippet)) {
                throw new AssertionError("Expected /app.js to contain: " + snippet);
            }
        }
    }

    @Test
    void keep143_renameTaskViaApi_patchTitle_persistsInList() {
        // best-effort cleanup (ignore errors)
        request.delete("/api/tasks?done=true");

        int taskId = createTask("Buy milk");

        Map<String, Object> renamePayload = new HashMap<>();
        renamePayload.put("title", "Buy oat milk");

        APIResponse renamed = request.patch("/api/tasks/" + taskId, RequestOptions.create().setData(renamePayload));
        assertTrue(renamed.ok(), "Expected rename request to succeed");
        String renamedJson = renamed.text();
        assertTrue(renamedJson.contains("Buy oat milk"), "Expected response to contain new title: " + renamedJson);

        String listJson = listTasksJson();
        assertTrue(listJson.contains("Buy oat milk"));
        assertFalse(listJson.contains("\"title\":\"Buy milk\""));
    }

    @Test
    void keep143_rejectBlankTitleRename() {
        int taskId = createTask("Some task");

        Map<String, Object> renamePayload = new HashMap<>();
        renamePayload.put("title", "   ");

        APIResponse response = request.patch("/api/tasks/" + taskId, RequestOptions.create().setData(renamePayload));
        assertEquals(400, response.status());
        String json = response.text();
        assertTrue(json.contains("INVALID_TITLE"), "Expected INVALID_TITLE in response: " + json);
    }

    private int createTask(String title) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("title", title);
        APIResponse response = request.post("/api/tasks", RequestOptions.create().setData(payload));
        assertEquals(201, response.status());
        String json = response.text();

        int idIndex = json.indexOf("\"id\"");
        int colon = json.indexOf(':', idIndex);
        int comma = json.indexOf(',', colon);
        if (comma < 0) {
            comma = json.indexOf('}', colon);
        }
        return Integer.parseInt(json.substring(colon + 1, comma).trim());
    }

    private String listTasksJson() {
        APIResponse response = request.get("/api/tasks");
        assertTrue(response.ok(), "Expected listing tasks to succeed");
        return response.text();
    }
}
