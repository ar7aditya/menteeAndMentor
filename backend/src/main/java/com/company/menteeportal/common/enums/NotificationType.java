package com.company.menteeportal.common.enums;

import com.fasterxml.jackson.annotation.JsonValue;

public enum NotificationType {
    MILESTONE_REMINDER("milestone_reminder"),
    TASK_DUE("task_due"),
    TASK_OVERDUE("task_overdue"),
    FEEDBACK_PENDING("feedback_pending"),
    ASSESSMENT_READY("assessment_ready"),
    BADGE_EARNED("badge_earned"),
    MENTORSHIP_UPDATE("mentorship_update"),
    MENTOR_ASSIGNED("mentor_assigned"),
    MENTEE_ASSIGNED("mentee_assigned");

    private final String value;

    NotificationType(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    public static NotificationType fromValue(String value) {
        for (NotificationType type : NotificationType.values()) {
            if (type.value.equalsIgnoreCase(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown notification type: " + value);
    }
}
