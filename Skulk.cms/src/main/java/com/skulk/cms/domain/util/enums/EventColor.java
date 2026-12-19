package com.skulk.cms.domain.util.enums;

public enum EventColor {
    ORANGE,
    BLUE,
    GREEN,
    RED,
    PURPLE,
    YELLOW,
    GRAY;

    public static final EventColor DEFAULT = ORANGE;

    public static EventColor from(String value) {
        if (value == null || value.isBlank()) {
            return DEFAULT;
        }
        try {
            return valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return DEFAULT;
        }
    }
}
