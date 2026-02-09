package com.company.menteeportal.user.dto;

import com.company.menteeportal.common.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTO matching frontend Mentor type (extends User)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MentorDto {
    // User fields
    private String id;
    private String name;
    private String email;
    private UserRole role;
    private String avatar;
    private String department;
    private String joinedAt;

    // Mentor-specific fields
    private String specialization;
    private Integer yearsOfExperience;
    private List<String> assignedMentees;  // List of mentee IDs
    private BigDecimal rating;
    private String bio;
}
