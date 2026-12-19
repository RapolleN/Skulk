package com.skulk.cms.domain.util.enums;

import lombok.Getter;

@Getter
public enum StudentPeriod {
    MORNING("Morning"),
    AFTERNOON("Afternoon"),
    FULL_TIME("Full Time"),
    NIGHT("Night");

    private final String period;

    StudentPeriod(String period) {this.period = period;}

}
