package com.company.menteeportal.user.dto;

import com.company.menteeportal.common.enums.MenteeStatus;
import com.company.menteeportal.common.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO matching frontend Mentee type (extends User)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MenteeDto {
    // User fields
    private String id;
    private String name;
    private String email;
    private UserRole role;
    private String avatar;
    private String department;
    private String joinedAt;

    // Mentee-specific fields
    private String mentorId;
    private String joinDate;
    private MenteeStatus status;
    private String targetRole;
    private Boolean hireable;
    private String programId;
    private Integer hireabilityScore;
    private Boolean conversionReady;
}
