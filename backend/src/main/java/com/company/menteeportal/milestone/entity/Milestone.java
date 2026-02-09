package com.company.menteeportal.milestone.entity;

import com.company.menteeportal.common.entity.BaseEntity;
import com.company.menteeportal.common.enums.TaskStatus;
import com.company.menteeportal.program.entity.MentorshipProgram;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "milestones", indexes = {
        @Index(name = "idx_milestones_program_id", columnList = "program_id"),
        @Index(name = "idx_milestones_learning_journey_id", columnList = "learning_journey_id"),
        @Index(name = "idx_milestones_status", columnList = "status"),
        @Index(name = "idx_milestones_date", columnList = "target_date")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Milestone extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @Column(name = "target_date")
    private LocalDate targetDate;

    @Column(name = "achieved_date")
    private LocalDate achievedDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private TaskStatus status = TaskStatus.PENDING;

    @Column(length = 1000)
    private String description;

    @Column(name = "week_number")
    private Integer weekNumber;

    @Column(name = "is_keystone_event")
    @Builder.Default
    private boolean isKeystoneEvent = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "program_id")
    private MentorshipProgram program;

    @Column(name = "learning_journey_id")
    private UUID learningJourneyId;

    @Column(name = "display_order")
    @Builder.Default
    private Integer displayOrder = 0;
}
