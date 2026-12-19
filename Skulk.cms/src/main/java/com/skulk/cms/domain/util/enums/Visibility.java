package com.skulk.cms.domain.util.enums;

public enum Visibility {
    FORALL("For All"),
    GROUP("Group Only"),
    TEACHERS("Teachers Only");

    private final String visibleFor;

    Visibility(String visibleFor) {this.visibleFor = visibleFor;}

    public String getVisibility() {return visibleFor;}
}
