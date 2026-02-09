package com.company.menteeportal.common.enums;

import com.fasterxml.jackson.annotation.JsonValue;

public enum UserRole {
    SUPER_ADMIN("superadmin"),
    ADMIN("admin"),
    MENTOR("mentor"),
    MENTEE("mentee");

    private final String value;

    UserRole(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    public static UserRole fromValue(String value) {
        for (UserRole role : UserRole.values()) {
            if (role.value.equalsIgnoreCase(value)) {
                return role;
            }
        }
        throw new IllegalArgumentException("Unknown role: " + value);
    }
}
