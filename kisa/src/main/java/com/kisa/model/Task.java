package com.kisa.model;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class Task {

    private final StringProperty title = new SimpleStringProperty();
    private final ObjectProperty<Priority> priority = new SimpleObjectProperty<>();
    private final ObjectProperty<LocalDate> date = new SimpleObjectProperty<>();
    private final ObjectProperty<LocalTime> time = new SimpleObjectProperty<>();
    private final BooleanProperty done = new SimpleBooleanProperty();

    public Task(String title, Priority priority, LocalDate date) {
        this(title, priority, date, null);
    }

    public Task(String title, Priority priority, LocalDate date, LocalTime time) {
        this.title.set(title);
        this.priority.set(priority);
        this.date.set(date);
        this.time.set(time);
    }

    public String getTitle() { return title.get(); }
    public void setTitle(String value) { title.set(value); }
    public StringProperty titleProperty() { return title; }

    public Priority getPriority() { return priority.get(); }
    public void setPriority(Priority value) { priority.set(value); }
    public ObjectProperty<Priority> priorityProperty() { return priority; }

    public LocalDate getDate() { return date.get(); }
    public void setDate(LocalDate value) { date.set(value); }
    public ObjectProperty<LocalDate> dateProperty() { return date; }

    public LocalTime getTime() { return time.get(); }
    public void setTime(LocalTime value) { time.set(value); }
    public ObjectProperty<LocalTime> timeProperty() { return time; }

    public boolean isDone() { return done.get(); }
    public void setDone(boolean value) { done.set(value); }
    public BooleanProperty doneProperty() { return done; }

    public LocalDateTime getDeadline() {
        return getDate().atTime(getTime() != null ? getTime() : LocalTime.MAX);
    }

    public boolean isOverdue(LocalDateTime now) {
        return !isDone() && now.isAfter(getDeadline());
    }

   //true when task is not done
    public boolean isDueWithin(LocalDateTime now, Duration lead) {
        return !isDone() && !now.isAfter(getDeadline()) && !now.isBefore(getDeadline().minus(lead));
    }
}
