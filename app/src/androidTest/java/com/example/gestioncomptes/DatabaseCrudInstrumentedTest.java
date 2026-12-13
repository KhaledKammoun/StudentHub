package com.example.gestioncomptes;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.security.GeneralSecurityException;
import java.util.ArrayList;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class DatabaseCrudInstrumentedTest {

    @Test
    public void usersCanBeCreatedReadUpdatedAndDeleted() throws GeneralSecurityException {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        String databaseName = "user_crud_" + System.nanoTime() + ".db";
        DatabaseHelper database = new DatabaseHelper(context, databaseName);
        String originalEmail = "user-" + System.nanoTime() + "@example.com";
        String updatedEmail = "updated-" + System.nanoTime() + "@example.com";

        try {
            String passwordHash = PasswordHasher.hash("test-password");
            assertTrue(database.insererUtilisateurHache(
                    "Test", "User", originalEmail, passwordHash));

            User created = database.chercherParEmail(originalEmail);
            assertNotNull(created);
            assertEquals("Test", created.getNom());
            assertEquals("User", created.getPrenom());
            assertTrue(PasswordHasher.verify("test-password", created.getPassword()));
            int userId = database.getUserIdByEmail(originalEmail);

            assertTrue(database.modifierUtilisateur(
                    userId, "Updated", "Student", updatedEmail));
            User updated = database.chercherParEmail(updatedEmail);
            assertNotNull(updated);
            assertEquals("Updated", updated.getNom());
            assertEquals("Student", updated.getPrenom());
            assertNull(database.chercherParEmail(originalEmail));

            assertTrue(database.supprimerUtilisateur(userId));
            assertNull(database.chercherParEmail(updatedEmail));
            assertFalse(database.supprimerUtilisateur(userId));
        } finally {
            database.close();
            context.deleteDatabase(databaseName);
        }
    }

    @Test
    public void subjectsCanBeCreatedReadUpdatedAndDeleted() throws GeneralSecurityException {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        String databaseName = "subject_crud_" + System.nanoTime() + ".db";
        DatabaseHelper database = new DatabaseHelper(context, databaseName);

        try {
            int userId = insertTestUser(database);
            Subject subject = new Subject(
                    "Mobile Development", "DEV-MOB", "Teacher", "Initial description", userId);
            assertTrue(database.insererMatiere(subject));

            ArrayList<Subject> subjects = database.getMatieresParUser(userId);
            assertEquals(1, subjects.size());
            Subject created = subjects.get(0);
            assertNotNull(database.getMatiereParId(created.getId(), userId));

            Subject updated = new Subject(
                    created.getId(),
                    "Updated Mobile Development",
                    "MOBILE-101",
                    "Updated teacher",
                    "Updated description",
                    userId,
                    0,
                    created.getColorIndex()
            );
            assertTrue(database.modifierMatiere(updated));
            Subject stored = database.getMatiereParId(created.getId(), userId);
            assertNotNull(stored);
            assertEquals("Updated Mobile Development", stored.getName());
            assertEquals("MOBILE-101", stored.getCode());
            assertEquals("Updated description", stored.getDescription());

            assertTrue(database.supprimerDefinitivementMatiere(created.getId(), userId));
            assertNull(database.getMatiereParId(created.getId(), userId));
            assertTrue(database.getMatieresParUser(userId).isEmpty());
        } finally {
            database.close();
            context.deleteDatabase(databaseName);
        }
    }

    @Test
    public void tasksCanBeCreatedReadUpdatedAndDeleted() throws GeneralSecurityException {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        String databaseName = "task_crud_" + System.nanoTime() + ".db";
        DatabaseHelper database = new DatabaseHelper(context, databaseName);

        try {
            int userId = insertTestUser(database);
            Task task = new Task(
                    "Initial task",
                    "Initial description",
                    "2099-12-31",
                    Task.PRIORITY_LOW,
                    Task.STATUS_TODO,
                    -1,
                    userId
            );
            assertTrue(database.insererTache(task));

            ArrayList<Task> tasks = database.getTachesParUser(userId);
            assertEquals(1, tasks.size());
            Task created = tasks.get(0);
            assertNotNull(database.getTacheParId(created.getId(), userId));

            Task updated = new Task(
                    created.getId(),
                    "Updated task",
                    "Updated description",
                    "2099-12-30",
                    Task.PRIORITY_HIGH,
                    Task.STATUS_IN_PROGRESS,
                    -1,
                    userId
            );
            assertTrue(database.modifierTache(updated));
            Task stored = database.getTacheParId(created.getId(), userId);
            assertNotNull(stored);
            assertEquals("Updated task", stored.getTitle());
            assertEquals("Updated description", stored.getDescription());
            assertEquals(Task.PRIORITY_HIGH, stored.getPriority());
            assertEquals(Task.STATUS_IN_PROGRESS, stored.getStatus());

            assertTrue(database.supprimerDefinitivementTache(created.getId(), userId));
            assertNull(database.getTacheParId(created.getId(), userId));
            assertTrue(database.getTachesParUser(userId).isEmpty());
        } finally {
            database.close();
            context.deleteDatabase(databaseName);
        }
    }

    private int insertTestUser(DatabaseHelper database) throws GeneralSecurityException {
        String email = "owner-" + System.nanoTime() + "@example.com";
        assertTrue(database.insererUtilisateurHache(
                "Test", "Owner", email, PasswordHasher.hash("owner-password")));
        int userId = database.getUserIdByEmail(email);
        assertTrue(userId > 0);
        return userId;
    }
}
