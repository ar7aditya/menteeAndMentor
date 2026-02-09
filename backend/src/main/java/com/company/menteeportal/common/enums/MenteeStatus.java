package com.company.menteeportal.common.enums;

import com.fasterxml.jackson.annotation.JsonValue;

public enum MenteeStatus {
    ACTIVE("Active"),
    ON_LEAVE("On Leave"),
    COMPLETED("Completed"),
    GRADUATED("Graduated"),
    HIRED("Hired");

    private final String value;

    MenteeStatus(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    public static MenteeStatus fromValue(String value) {
        for (MenteeStatus status : MenteeStatus.values()) {
            if (status.value.equalsIgnoreCase(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown status: " + value);
    }
}
