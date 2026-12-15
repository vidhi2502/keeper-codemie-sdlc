"use strict";

const taskForm = document.querySelector("#task-form");
const taskTitleInput = document.querySelector("#task-title");
const taskSearchInput = document.querySelector("#task-search");
const errorMessage = document.querySelector("#error-message");
const taskList = document.querySelector("#task-list");
const emptyMessage = document.querySelector("#empty-message");
const filterButtons = document.querySelectorAll(".filter-button");
const clearCompletedButton = document.querySelector("#clear-completed");

let tasks = [];
let selectedFilter = "all";
let searchQuery = "";
let editingTaskId = null;

async function request(path, options) {
    const response = await fetch(path, options);
    if (response.status === 204) {
        return null;
    }

    let body;
    try {
        body = await response.json();
    } catch (error) {
        const message = response.ok
            ? "The server returned an invalid response."
            : `The request failed with status ${response.status}.`;
        throw new Error(message);
    }
    if (!response.ok) {
        const message = body && typeof body === "object" && typeof body.error?.message === "string"
            ? body.error.message
            : "The request could not be completed.";
        throw new Error(message);
    }
    return body;
}

function isTask(value) {
    return value !== null
        && typeof value === "object"
        && Number.isSafeInteger(value.id)
        && value.id > 0
        && typeof value.title === "string"
        && typeof value.done === "boolean";
}

function showError(message) {
    errorMessage.textContent = message;
}

function filterTasksByStatus(taskList, filter) {
    if (filter === "active") {
        return taskList.filter((task) => !task.done);
    }
    if (filter === "done") {
        return taskList.filter((task) => task.done);
    }
    return taskList;
}

function filterTasksBySearch(taskList, query) {
    const normalizedQuery = query.trim().toLowerCase();
    if (normalizedQuery.length === 0) {
        return taskList;
    }

    return taskList.filter((task) => task.title.toLowerCase().includes(normalizedQuery));
}

function visibleTasks() {
    const statusFilteredTasks = filterTasksByStatus(tasks, selectedFilter);
    return filterTasksBySearch(statusFilteredTasks, searchQuery);
}

function updateClearCompletedState() {
    if (!clearCompletedButton) {
        return;
    }
    const hasCompletedTasks = tasks.some((task) => task.done);
    clearCompletedButton.disabled = !hasCompletedTasks;
}

function focusEditInput(taskId) {
    const input = taskList.querySelector(`[data-task-id="${taskId}"] .task-edit-input`);
    if (!input) {
        return;
    }
    input.focus();
    const length = input.value.length;
    input.setSelectionRange(length, length);
}

function startEdit(taskId) {
    if (editingTaskId !== null && editingTaskId !== taskId) {
        cancelEdit();
    }
    editingTaskId = taskId;
    showError("");
    renderTasks();
    focusEditInput(taskId);
}

function cancelEdit() {
    editingTaskId = null;
    renderTasks();
}

function validateTitleCandidate(title) {
    if (typeof title !== "string") {
        return "Title must not be empty.";
    }
    if (title.trim().length === 0) {
        return "Title must not be empty.";
    }
    return null;
}

async function renameTask(id, title) {
    try {
        const updatedTask = await request(`/api/tasks/${id}`, {
            method: "PATCH",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ title })
        });

        if (!isTask(updatedTask) || updatedTask.id !== id) {
            throw new Error("The server returned an invalid task.");
        }

        tasks = tasks.map((task) => task.id === id ? updatedTask : task);
        editingTaskId = null;
        showError("");
        renderTasks();
    } catch (error) {
        showError(error.message);
        focusEditInput(id);
    }
}

function renderTasks() {
    taskList.replaceChildren();

    const displayedTasks = visibleTasks();
    for (const task of displayedTasks) {
        const item = document.createElement("li");
        item.className = "task-item";
        item.dataset.taskId = String(task.id);
        item.classList.toggle("editing", task.id === editingTaskId);

        const toggleLabel = document.createElement("label");
        toggleLabel.className = "task-toggle";

        const checkbox = document.createElement("input");
        checkbox.type = "checkbox";
        checkbox.checked = task.done;
        checkbox.setAttribute("aria-label", `Toggle completion: ${task.title}`);
        checkbox.addEventListener("change", () => updateTask(task.id, checkbox.checked));

        toggleLabel.append(checkbox);

        if (task.id === editingTaskId) {
            const input = document.createElement("input");
            input.type = "text";
            input.className = "task-edit-input";
            input.value = task.title;
            input.setAttribute("aria-label", `Edit title: ${task.title}`);

            input.addEventListener("keydown", (event) => {
                if (event.key === "Escape") {
                    event.preventDefault();
                    cancelEdit();
                    return;
                }
                if (event.key !== "Enter") {
                    return;
                }

                event.preventDefault();
                const candidate = input.value;
                const validationError = validateTitleCandidate(candidate);
                if (validationError) {
                    showError(validationError);
                    focusEditInput(task.id);
                    return;
                }
                renameTask(task.id, candidate);
            });

            toggleLabel.append(input);
        } else {
            const title = document.createElement("span");
            title.className = "task-title";
            title.classList.toggle("completed", task.done);
            title.textContent = task.title;
            title.addEventListener("dblclick", () => startEdit(task.id));

            toggleLabel.append(title);
        }

        const actions = document.createElement("div");
        actions.className = "task-actions";

        const editButton = document.createElement("button");
        editButton.type = "button";
        editButton.className = "edit-button";
        editButton.textContent = "Edit";
        editButton.setAttribute("aria-label", `Edit task: ${task.title}`);
        editButton.addEventListener("click", () => startEdit(task.id));

        const deleteButton = document.createElement("button");
        deleteButton.type = "button";
        deleteButton.className = "delete-button";
        deleteButton.textContent = "Delete";
        deleteButton.setAttribute("aria-label", `Delete task: ${task.title}`);
        deleteButton.addEventListener("click", () => deleteTask(task.id));

        actions.append(editButton, deleteButton);

        item.append(toggleLabel, actions);
        taskList.append(item);
    }

    emptyMessage.textContent = tasks.length === 0
        ? "No tasks yet."
        : "No tasks match this filter.";
    emptyMessage.hidden = displayedTasks.length > 0;

    updateClearCompletedState();
}

function selectFilter(filter) {
    selectedFilter = filter;
    for (const button of filterButtons) {
        button.setAttribute("aria-pressed", String(button.dataset.filter === filter));
    }
    renderTasks();
}

async function loadTasks() {
    try {
        const responseTasks = await request("/api/tasks");
        if (!Array.isArray(responseTasks) || !responseTasks.every(isTask)) {
            throw new Error("The server returned an invalid task list.");
        }
        tasks = responseTasks;
        renderTasks();
    } catch (error) {
        showError(error.message);
    }
}

async function addTask(title) {
    const task = await request("/api/tasks", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ title })
    });
    if (!isTask(task)) {
        throw new Error("The server returned an invalid task.");
    }
    tasks.push(task);
    renderTasks();
}

async function updateTask(id, done) {
    try {
        const updatedTask = await request(`/api/tasks/${id}`, {
            method: "PATCH",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ done })
        });
        if (!isTask(updatedTask) || updatedTask.id !== id) {
            throw new Error("The server returned an invalid task.");
        }
        tasks = tasks.map((task) => task.id === id ? updatedTask : task);
        renderTasks();
        showError("");
    } catch (error) {
        showError(error.message);
        renderTasks();
    }
}

async function deleteTask(id) {
    try {
        await request(`/api/tasks/${id}`, { method: "DELETE" });
        tasks = tasks.filter((task) => task.id !== id);
        if (editingTaskId === id) {
            editingTaskId = null;
        }
        renderTasks();
        showError("");
    } catch (error) {
        showError(error.message);
    }
}

async function clearCompletedTasks() {
    try {
        await request("/api/tasks?done=true", { method: "DELETE" });
        tasks = tasks.filter((task) => !task.done);
        if (editingTaskId !== null && !tasks.some((task) => task.id === editingTaskId)) {
            editingTaskId = null;
        }
        renderTasks();
        showError("");
    } catch (error) {
        showError(error.message);
    }
}

taskForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    showError("");
    try {
        await addTask(taskTitleInput.value);
        taskTitleInput.value = "";
        taskTitleInput.focus();
    } catch (error) {
        showError(error.message);
    }
});

for (const button of filterButtons) {
    button.addEventListener("click", () => {
        const filter = button.dataset.filter;
        if (typeof filter === "string" && filter.length > 0) {
            selectFilter(filter);
        }
    });
}

if (taskSearchInput) {
    taskSearchInput.addEventListener("input", () => {
        searchQuery = taskSearchInput.value;
        renderTasks();
    });
}

if (clearCompletedButton) {
    clearCompletedButton.addEventListener("click", () => {
        if (clearCompletedButton.disabled) {
            return;
        }
        clearCompletedTasks();
    });
}

loadTasks();
