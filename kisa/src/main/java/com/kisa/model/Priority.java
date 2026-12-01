package com.kisa.model;

public enum Priority {
    HIGH("High", "high"),
    MEDIUM("Medium", "medium"),
    LOW("Low", "low");

    private final String label;
    private final String styleClass;

    Priority(String label, String styleClass) {
        this.label = label;
        this.styleClass = styleClass;
    }

    public String getStyleClass() {
        return styleClass;
    }

    @Override
    public String toString() {
        return label;
    }
}
