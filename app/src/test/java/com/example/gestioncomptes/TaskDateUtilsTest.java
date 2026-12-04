package com.example.gestioncomptes;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class TaskDateUtilsTest {

    @Test
    public void acceptsValidLeapDay() {
        assertTrue(TaskDateUtils.isValidStorageDate("2024-02-29"));
    }

    @Test
    public void rejectsInvalidOrNonIsoDates() {
        assertFalse(TaskDateUtils.isValidStorageDate("2023-02-29"));
        assertFalse(TaskDateUtils.isValidStorageDate("2024-02-30"));
        assertFalse(TaskDateUtils.isValidStorageDate("2024-2-9"));
    }

    @Test
    public void identifiesPastDatesWithoutTreatingInvalidDatesAsOverdue() {
        assertTrue(TaskDateUtils.isBeforeToday("2000-01-01"));
        assertFalse(TaskDateUtils.isBeforeToday("2999-12-31"));
        assertFalse(TaskDateUtils.isBeforeToday("not-a-date"));
    }
}
