package com.academic.analytics.model;

public enum Subject {
    MATH,
    PHYSICS,
    CHEMISTRY,
    ENGLISH,
    COMPUTER_SCIENCE;

    public static Subject fromString(String text) {
        for (Subject b : Subject.values()) {
            if (b.name().equalsIgnoreCase(text)) {
                return b;
            }
        }
        return null; // Or throw generic exception if strictly required here, but easier to handle upstream
    }
}
