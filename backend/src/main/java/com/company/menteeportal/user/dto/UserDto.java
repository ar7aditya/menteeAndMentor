package com.company.menteeportal.user.dto;

import com.company.menteeportal.common.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO matching frontend User type
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {
    private String id;
    private String name;
    private String email;
    private UserRole role;
    private String avatar;
    private String department;
    private String joinedAt;  // ISO string for frontend compatibility
}
