package com.kisa.model;

import javafx.beans.Observable;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

public class TaskStore {

    private final ObservableList<Task> tasks = FXCollections.observableArrayList(task -> new Observable[] {
            task.titleProperty(), task.priorityProperty(), task.dateProperty(), task.timeProperty(), task.doneProperty()
    });

    public ObservableList<Task> getTasks() {
        return tasks;
    }

    public void add(Task task) {
        tasks.add(task);
    }

    public void remove(Task task) {
        tasks.remove(task);
    }

    public List<Task> tasksOn(LocalDate date) {
        return tasks.stream()
                .filter(task -> task.getDate().equals(date))
                .sorted(Comparator.comparing(Task::isDone)
                        .thenComparing(Task::getTime, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(Task::getPriority))
                .toList();
    }

    public boolean hasTasksOn(LocalDate date) {
        return tasks.stream().anyMatch(task -> task.getDate().equals(date));
    }

    public List<Task> overdueTasks(LocalDateTime now) {
        return tasks.stream().filter(task -> task.isOverdue(now)).toList();
    }

    public Mood moodAt(LocalDateTime now) {
        LocalDate today = now.toLocalDate();
        boolean overdue = tasks.stream().anyMatch(task -> task.isOverdue(now));
        if (overdue) {
            return Mood.MAD;
        }
        LocalDate weekEnd = today.plusDays(7);
        boolean anyUpcoming = tasks.stream()
                .anyMatch(task -> !task.getDate().isBefore(today) && task.getDate().isBefore(weekEnd));
        return anyUpcoming ? Mood.HAPPY : Mood.BORED;
    }
}
