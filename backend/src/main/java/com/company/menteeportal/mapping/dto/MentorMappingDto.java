package com.company.menteeportal.mapping.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO matching frontend MentorMapping type
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MentorMappingDto {
    private String id;
    private String programId;
    private String mentorId;
    private String menteeId;
    private String assignedAt;
    private String assignedBy;
    
    // Extended info for UI
    private String programName;
    private String mentorName;
    private String menteeName;
    private Boolean isActive;
}
