package com.skulk.cms.domain.util.enums;

import lombok.Getter;

@Getter
public enum NoteColors {
    YELLOW("Yellow"),
    BLUE("Blue"),
    RED("Red"),
    GREEN("Green"),
    PINK("Pink"),
    WHITE("White"),
    ORANGE("Orange");

    private final String color;

    NoteColors(String color) { this.color = color; }
}
