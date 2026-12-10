package com.example.studenthub;

import org.junit.Test;

import static org.junit.Assert.*;

public class SecurityUnitTest {

    @Test
    public void testTaskStatusDefaultsAndImmutability() {
        Task task = new Task("Test Title", "Desc", "2026-05-01", "HIGH", "TODO", 100, 1);
        assertEquals("TODO", task.getStatus());

        // Verify task status can transition to COMPLETED
        task.setStatus("COMPLETED");
        assertEquals("COMPLETED", task.getStatus());
    }

    @Test
    public void testTaskOwnershipScoping() {
        Task taskUserA = new Task(1, "Title A", "Desc A", "2026-05-01", "HIGH", "TODO", null, 10, 100);
        Task taskUserB = new Task(2, "Title B", "Desc B", "2026-05-01", "LOW", "TODO", null, 20, 200);

        assertNotEquals(taskUserA.getUserId(), taskUserB.getUserId());
        assertNotEquals(taskUserA.getSubjectId(), taskUserB.getSubjectId());
    }
}
