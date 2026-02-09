package com.company.menteeportal.user.dto;

import com.company.menteeportal.common.enums.MenteeStatus;
import com.company.menteeportal.common.enums.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateUserRequest {

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    @NotNull(message = "Role is required")
    private UserRole role;

    private String avatar;
    private String department;

    // Mentor-specific fields (optional, only used if role is MENTOR)
    private String specialization;
    private Integer yearsOfExperience;
    private String bio;

    // Mentee-specific fields (optional, only used if role is MENTEE)
    private LocalDate joinDate;
    private MenteeStatus status;
    private String targetRole;
    private String programId;
}
