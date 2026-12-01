package com.kisa.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaskTest {

    private static final LocalDate DAY = LocalDate.of(2026, 12, 1);
    private static final Duration THIRTY_MIN = Duration.ofMinutes(30);

    @Test
    @DisplayName("A task with a time is due at that exact time")
    void deadlineUsesTime() {
        Task task = new Task("Essay", Priority.HIGH, DAY, LocalTime.of(14, 30));
        assertEquals(DAY.atTime(14, 30), task.getDeadline());
    }

    @Test
    @DisplayName("A task without a time is due at the end of its day")
    void deadlineWithoutTimeIsEndOfDay() {
        Task task = new Task("Laundry", Priority.LOW, DAY);
        assertNull(task.getTime());
        assertEquals(DAY.atTime(LocalTime.MAX), task.getDeadline());
    }

    @Test
    @DisplayName("Overdue only after the deadline has passed")
    void overdueAfterDeadline() {
        Task task = new Task("Essay", Priority.HIGH, DAY, LocalTime.of(14, 30));
        assertFalse(task.isOverdue(DAY.atTime(14, 29)));
        assertFalse(task.isOverdue(DAY.atTime(14, 30)));
        assertTrue(task.isOverdue(DAY.atTime(14, 31)));
    }

    @Test
    @DisplayName("A finished task is never overdue")
    void doneTaskIsNotOverdue() {
        Task task = new Task("Essay", Priority.HIGH, DAY, LocalTime.of(9, 0));
        task.setDone(true);
        assertFalse(task.isOverdue(DAY.atTime(23, 0)));
    }

    @Test
    @DisplayName("Task without a time is not overdue until the next day")
    void noTimeOverdueNextDay() {
        Task task = new Task("Laundry", Priority.LOW, DAY);
        assertFalse(task.isOverdue(DAY.atTime(23, 59, 59)));
        assertTrue(task.isOverdue(DAY.plusDays(1).atStartOfDay()));
    }

    @Test
    @DisplayName("Reminder window opens exactly 30 minutes before the deadline")
    void dueWithinThirtyMinutes() {
        Task task = new Task("Quiz", Priority.MEDIUM, DAY, LocalTime.of(15, 0));
        assertFalse(task.isDueWithin(DAY.atTime(14, 29), THIRTY_MIN), "31 min before: too early");
        assertTrue(task.isDueWithin(DAY.atTime(14, 30), THIRTY_MIN), "exactly 30 min before");
        assertTrue(task.isDueWithin(DAY.atTime(14, 59), THIRTY_MIN), "1 min before");
        assertTrue(task.isDueWithin(DAY.atTime(15, 0), THIRTY_MIN), "at the deadline");
        assertFalse(task.isDueWithin(DAY.atTime(15, 1), THIRTY_MIN), "after: overdue instead");
    }

    @Test
    @DisplayName("No reminder for a finished task")
    void noReminderWhenDone() {
        Task task = new Task("Quiz", Priority.MEDIUM, DAY, LocalTime.of(15, 0));
        task.setDone(true);
        assertFalse(task.isDueWithin(DAY.atTime(14, 45), THIRTY_MIN));
    }

    @Test
    @DisplayName("Moving the deadline later clears the overdue state")
    void reschedulingClearsOverdue() {
        Task task = new Task("Essay", Priority.HIGH, DAY, LocalTime.of(9, 0));
        LocalDateTime now = DAY.atTime(10, 0);
        assertTrue(task.isOverdue(now));
        task.setTime(LocalTime.of(18, 0));
        assertFalse(task.isOverdue(now));
    }
}
