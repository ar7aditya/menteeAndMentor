package com.company.menteeportal.common.enums;

import com.fasterxml.jackson.annotation.JsonValue;

public enum BadgeType {
    EARLY_BIRD("early_bird"),
    TASK_MASTER("task_master"),
    FEEDBACK_CHAMPION("feedback_champion"),
    MILESTONE_REACHER("milestone_reacher"),
    CONSISTENCY_KING("consistency_king"),
    TOP_PERFORMER("top_performer"),
    MENTORSHIP_LEADER("mentorship_leader"),
    SKILL_BUILDER("skill_builder");

    private final String value;

    BadgeType(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    public static BadgeType fromValue(String value) {
        for (BadgeType type : BadgeType.values()) {
            if (type.value.equalsIgnoreCase(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown badge type: " + value);
    }
}
