package com.example.studenthub;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class DatabaseSecurityInstrumentedTest {

    private DatabaseHelper dbHelper;
    private final int userAId = 88801;
    private final int userBId = 88802;
    private final int subjectAId = 88811;
    private final int subjectBId = 88812;

    @Before
    public void setUp() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        dbHelper = new DatabaseHelper(context);

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        // Insert User A and User B
        db.execSQL("INSERT OR IGNORE INTO users (id, nom, prenom, email, password_hash) VALUES (" + userAId + ", 'UserA', 'Test', 'userA@test.com', 'hashA');");
        db.execSQL("INSERT OR IGNORE INTO users (id, nom, prenom, email, password_hash) VALUES (" + userBId + ", 'UserB', 'Test', 'userB@test.com', 'hashB');");

        // Insert Subject A owned by User A, Subject B owned by User B
        db.execSQL("INSERT OR IGNORE INTO subjects (id, name, code, user_id) VALUES (" + subjectAId + ", 'Maths A', 'MTH_A', " + userAId + ");");
        db.execSQL("INSERT OR IGNORE INTO subjects (id, name, code, user_id) VALUES (" + subjectBId + ", 'Maths B', 'MTH_B', " + userBId + ");");
        db.close();
    }

    @After
    public void tearDown() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.execSQL("DELETE FROM tasks WHERE user_id IN (" + userAId + ", " + userBId + ");");
        db.execSQL("DELETE FROM subjects WHERE user_id IN (" + userAId + ", " + userBId + ");");
        db.execSQL("DELETE FROM users WHERE id IN (" + userAId + ", " + userBId + ");");
        db.close();
    }

    @Test
    public void testInsertTaskWithSubjectOfB_FailsForA() {
        // User A attempts to create a task linked to Subject B (owned by User B)
        Task taskWithSubjectB = new Task("Hacked Task", "Desc", "2026-06-01", "HIGH", "TODO", subjectBId, userAId);
        long result = dbHelper.insertTask(taskWithSubjectB, userAId);

        // Expect rejection (-1)
        assertEquals(-1, result);

        // Verify no task was created
        List<Task> tasksA = dbHelper.getTasksByUser(userAId);
        assertTrue(tasksA.isEmpty());
    }

    @Test
    public void testValidInsertTaskForUserA_Succeeds() {
        Task validTaskA = new Task("Task A", "Desc A", "2026-06-01", "HIGH", "TODO", subjectAId, userAId);
        long newId = dbHelper.insertTask(validTaskA, userAId);

        assertTrue(newId > 0);

        Task fetched = dbHelper.getTaskByIdAndUser((int) newId, userAId);
        assertNotNull(fetched);
        assertEquals("Task A", fetched.getTitle());
    }

    @Test
    public void testInsertTaskOverridesTaskUserIdParam() {
        // Task object claims userId is User B, but session userId passed is User A
        Task taskClaimingB = new Task("Task Claiming B", "Desc", "2026-06-01", "HIGH", "TODO", subjectAId, userBId);
        long newId = dbHelper.insertTask(taskClaimingB, userAId);

        assertTrue(newId > 0);

        // Task must be recorded for User A, NOT User B
        Task fetchedA = dbHelper.getTaskByIdAndUser((int) newId, userAId);
        assertNotNull(fetchedA);
        assertEquals(userAId, fetchedA.getUserId());

        Task fetchedB = dbHelper.getTaskByIdAndUser((int) newId, userBId);
        assertNull(fetchedB);
    }

    @Test
    public void testUpdateTaskWithSubjectOfB_Fails() {
        // Create valid task for User A with Subject A
        Task validTaskA = new Task("Original Task", "Desc", "2026-06-01", "HIGH", "TODO", subjectAId, userAId);
        long taskId = dbHelper.insertTask(validTaskA, userAId);
        assertTrue(taskId > 0);

        // User A attempts to update the task to point to Subject B (owned by User B)
        Task updatedTask = new Task((int) taskId, "Hacked Update", "Desc", "2026-06-01", "HIGH", "IN_PROGRESS", subjectBId, userAId);
        boolean success = dbHelper.updateTask(updatedTask, userAId);

        assertFalse(success);

        // Verify task remained unchanged
        Task original = dbHelper.getTaskByIdAndUser((int) taskId, userAId);
        assertNotNull(original);
        assertEquals("Original Task", original.getTitle());
        assertEquals(subjectAId, original.getSubjectId());
    }

    @Test
    public void testNonExistentOrCrossUserUpdateAndDelete_ReturnsFalse() {
        // User A attempts to delete Subject B (owned by User B)
        boolean deleteSuccess = dbHelper.deleteSubject(subjectBId, userAId);
        assertFalse(deleteSuccess);

        // Subject B must still exist
        Subject subjectB = dbHelper.getSubjectByIdAndUser(subjectBId, userBId);
        assertNotNull(subjectB);

        // Non-existent task update returns false
        Task nonExistent = new Task(999999, "Fake", "Desc", "2026-06-01", "LOW", "TODO", subjectAId, userAId);
        boolean updateSuccess = dbHelper.updateTask(nonExistent, userAId);
        assertFalse(updateSuccess);
    }
}
