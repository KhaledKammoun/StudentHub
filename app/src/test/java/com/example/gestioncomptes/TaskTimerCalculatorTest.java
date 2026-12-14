package com.example.gestioncomptes;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class TaskTimerCalculatorTest {

    @Test
    public void elapsedTimeCombinesCompletedAndOpenSessions() {
        assertEquals(12_500L, TaskTimerCalculator.elapsedMillis(7_500L, 10_000L, 15_000L));
        assertEquals(7_500L, TaskTimerCalculator.elapsedMillis(7_500L, -1L, 15_000L));
    }

    @Test
    public void elapsedTimeDoesNotBecomeNegativeWhenClockMovesBackwards() {
        assertEquals(4_000L, TaskTimerCalculator.elapsedMillis(4_000L, 20_000L, 10_000L));
    }

    @Test
    public void formatsMinutesAndHours() {
        assertEquals("00:00", TaskTimerCalculator.formatDuration(999L));
        assertEquals("01:05", TaskTimerCalculator.formatDuration(65_000L));
        assertEquals("01:01:01", TaskTimerCalculator.formatDuration(3_661_000L));
    }
}
