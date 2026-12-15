package com.keeper.task;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class TaskRepositoryTest {

    @Test
    void deletesOnlyCompletedTasksAndReturnsCountRemoved() {
        TaskRepository repository = new TaskRepository();

        Task first = repository.add("first");
        Task second = repository.add("second");
        Task third = repository.add("third");

        repository.updateDone(second.id(), true);
        repository.updateDone(third.id(), true);

        assertEquals(3, repository.findAll().size());

        int removed = repository.deleteCompleted();

        assertEquals(2, removed);
        assertEquals(1, repository.findAll().size());
        assertEquals(first.id(), repository.findAll().get(0).id());
        assertFalse(repository.findAll().get(0).done());

        assertEquals(0, repository.deleteCompleted());
        assertEquals(1, repository.findAll().size());
    }

    @Test
    void deleteCompletedOnEmptyRepositoryIsNoop() {
        TaskRepository repository = new TaskRepository();

        assertTrue(repository.findAll().isEmpty());
        assertEquals(0, repository.deleteCompleted());
        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void updateTitlePreservesOrder() {
        TaskRepository repository = new TaskRepository();

        Task first = repository.add("first");
        Task second = repository.add("second");

        Task renamed = repository.updateTitle(first.id(), "renamed").orElseThrow();

        assertEquals("renamed", renamed.title());
        assertEquals(first.id(), renamed.id());
        assertEquals(List.of(first.id(), second.id()), repository.findAll().stream().map(Task::id).toList());
    }
}
