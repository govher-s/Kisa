package com.kisa.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaskStoreTest {

    private static final LocalDate DAY = LocalDate.of(2026, 12, 1);
    private TaskStore store;

    @BeforeEach
    void setUp() {
        store = new TaskStore();
    }

    @Test
    @DisplayName("A new store starts empty")
    void startsEmpty() {
        assertTrue(store.getTasks().isEmpty());
        assertEquals(Mood.BORED, store.moodAt(DAY.atTime(12, 0)));
    }

    @Test
    @DisplayName("Tasks for a day: unfinished first, then by time, untimed last")
    void sortingOrder() {
        Task late = new Task("Late", Priority.LOW, DAY, LocalTime.of(18, 0));
        Task early = new Task("Early", Priority.LOW, DAY, LocalTime.of(8, 0));
        Task untimed = new Task("Untimed", Priority.HIGH, DAY);
        Task finished = new Task("Finished", Priority.HIGH, DAY, LocalTime.of(7, 0));
        finished.setDone(true);
        Task otherDay = new Task("Tomorrow", Priority.HIGH, DAY.plusDays(1));
        List.of(late, early, untimed, finished, otherDay).forEach(store::add);

        assertEquals(List.of(early, late, untimed, finished), store.tasksOn(DAY));
    }

    @Test
    @DisplayName("Same time: higher priority comes first")
    void priorityBreaksTies() {
        Task low = new Task("Low", Priority.LOW, DAY, LocalTime.of(9, 0));
        Task high = new Task("High", Priority.HIGH, DAY, LocalTime.of(9, 0));
        store.add(low);
        store.add(high);
        assertEquals(List.of(high, low), store.tasksOn(DAY));
    }

    @Test
    @DisplayName("overdueTasks lists only unfinished tasks past their deadline")
    void overdueTasks() {
        Task missed = new Task("Missed", Priority.HIGH, DAY, LocalTime.of(9, 0));
        Task doneLate = new Task("Done", Priority.HIGH, DAY, LocalTime.of(9, 0));
        doneLate.setDone(true);
        Task upcoming = new Task("Later", Priority.HIGH, DAY, LocalTime.of(20, 0));
        List.of(missed, doneLate, upcoming).forEach(store::add);

        assertEquals(List.of(missed), store.overdueTasks(DAY.atTime(12, 0)));
    }

    @Test
    @DisplayName("Mood: mad when overdue, happy when tasks are upcoming, bored otherwise")
    void mood() {
        LocalDateTime noon = DAY.atTime(12, 0);
        Task upcoming = new Task("Later", Priority.LOW, DAY, LocalTime.of(20, 0));
        store.add(upcoming);
        assertEquals(Mood.HAPPY, store.moodAt(noon));

        Task missed = new Task("Missed", Priority.HIGH, DAY, LocalTime.of(9, 0));
        store.add(missed);
        assertEquals(Mood.MAD, store.moodAt(noon));

        missed.setDone(true);
        assertEquals(Mood.HAPPY, store.moodAt(noon));

        store.remove(missed);
        store.remove(upcoming);
        assertEquals(Mood.BORED, store.moodAt(noon));
    }

    @Test
    @DisplayName("hasTasksOn drives the calendar dots")
    void hasTasksOn() {
        store.add(new Task("Read", Priority.MEDIUM, DAY.plusDays(2)));
        assertTrue(store.hasTasksOn(DAY.plusDays(2)));
        assertFalse(store.hasTasksOn(DAY));
    }
}
