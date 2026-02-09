package com.company.menteeportal.journey.entity;

import com.company.menteeportal.common.entity.BaseEntity;
import com.company.menteeportal.mapping.entity.MentorMenteeMapping;
import com.company.menteeportal.program.entity.MentorshipProgram;
import com.company.menteeportal.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "learning_journeys", indexes = {
        @Index(name = "idx_learning_journeys_mentee", columnList = "mentee_id"),
        @Index(name = "idx_learning_journeys_program", columnList = "program_id"),
        @Index(name = "idx_learning_journeys_mapping", columnList = "mapping_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LearningJourney extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mentee_id", nullable = false)
    private User mentee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "program_id", nullable = false)
    private MentorshipProgram program;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mapping_id")
    private MentorMenteeMapping mapping;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "day_30_target_date")
    private LocalDate day30TargetDate;

    @Column(name = "day_60_target_date")
    private LocalDate day60TargetDate;

    @Column(name = "day_90_target_date")
    private LocalDate day90TargetDate;

    @Column(name = "day_30_progress")
    @Builder.Default
    private Integer day30Progress = 0;

    @Column(name = "day_60_progress")
    @Builder.Default
    private Integer day60Progress = 0;

    @Column(name = "day_90_progress")
    @Builder.Default
    private Integer day90Progress = 0;

    @Column(name = "overall_progress")
    @Builder.Default
    private Integer overallProgress = 0;

    @Column(name = "current_phase")
    @Builder.Default
    private Integer currentPhase = 1; // 1 = 30 day, 2 = 60 day, 3 = 90 day

    @Column(name = "is_completed")
    @Builder.Default
    private boolean isCompleted = false;

    @Column(name = "completed_date")
    private LocalDate completedDate;

    @Column(length = 2000)
    private String notes;
}
