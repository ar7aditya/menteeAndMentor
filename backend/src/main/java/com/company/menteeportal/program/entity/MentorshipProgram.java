package com.company.menteeportal.program.entity;

import com.company.menteeportal.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "mentorship_programs", indexes = {
        @Index(name = "idx_programs_year", columnList = "program_year"),
        @Index(name = "idx_programs_is_active", columnList = "is_active"),
        @Index(name = "idx_programs_start_date", columnList = "start_date")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MentorshipProgram extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @Column(name = "program_year", nullable = false)
    private Integer year;

    @Column(length = 1000)
    private String description;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private boolean isActive = true;
}
