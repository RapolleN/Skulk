package com.skulk.cms.domain.util.enums;

public enum InviteStatus {
    PENDING("Pending"),
    ACCEPTED("Accepted"),
    REJECTED("Rejected");

    private final String status;

    InviteStatus(String status) { this.status = status; }

    public String getStatus() { return status; }
}
