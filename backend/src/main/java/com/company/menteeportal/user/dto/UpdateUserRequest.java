package com.company.menteeportal.user.dto;

import com.company.menteeportal.common.enums.MenteeStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUserRequest {

    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @Email(message = "Invalid email format")
    private String email;

    private String avatar;
    private String department;

    // Mentor-specific fields
    private String specialization;
    private Integer yearsOfExperience;
    private String bio;
    private BigDecimal rating;

    // Mentee-specific fields
    private LocalDate joinDate;
    private MenteeStatus status;
    private String targetRole;
    private Boolean hireable;
    private String programId;
    private Integer hireabilityScore;
    private Boolean conversionReady;
}
