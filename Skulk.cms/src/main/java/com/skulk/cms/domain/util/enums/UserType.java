package com.skulk.cms.domain.util.enums;

import lombok.Getter;

@Getter
public enum UserType {
    ADMIN("Admin"),
    STUDENT("Student"),
    TEACHER("Teacher"),
    INSTITUTE("Institute");

    private final String type;

    UserType(String type) {this.type = type;}

}
