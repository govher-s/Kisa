package com.kisa.model;

public enum Mood {
    HAPPY("Kisa is happy"),
    MAD("Kisa is mad, tasks are overdue!"),
    BORED("Kisa is bored, nothing planned");

    private final String message;

    Mood(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
