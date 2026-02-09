package com.company.menteeportal.common.enums;

import com.fasterxml.jackson.annotation.JsonValue;

public enum FeedbackType {
    // General feedback types
    TECHNICAL("Technical"),
    BEHAVIORAL("Behavioral"),
    PERFORMANCE("Performance"),
    GENERAL("General"),
    
    // Mentorship-specific feedback types
    MENTOR_TO_MENTEE("Mentor to Mentee"),
    MENTEE_TO_MENTOR("Mentee to Mentor"),
    WEEKLY_CHECKIN("Weekly Check-in"),
    PEER_REVIEW("Peer Review"),
    SELF_ASSESSMENT("Self Assessment");

    private final String value;

    FeedbackType(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    public static FeedbackType fromValue(String value) {
        for (FeedbackType type : FeedbackType.values()) {
            if (type.value.equalsIgnoreCase(value) || type.name().equalsIgnoreCase(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown feedback type: " + value);
    }
}
