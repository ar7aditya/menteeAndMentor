package com.company.menteeportal.assessment.entity;

import com.company.menteeportal.common.entity.BaseEntity;
import com.company.menteeportal.journey.entity.LearningJourney;
import com.company.menteeportal.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "assessments", indexes = {
        @Index(name = "idx_assessments_mentee", columnList = "mentee_id"),
        @Index(name = "idx_assessments_evaluator", columnList = "evaluator_id"),
        @Index(name = "idx_assessments_type", columnList = "assessment_type"),
        @Index(name = "idx_assessments_status", columnList = "status")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Assessment extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mentee_id", nullable = false)
    private User mentee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "evaluator_id", nullable = false)
    private User evaluator;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "learning_journey_id")
    private LearningJourney learningJourney;

    @Column(name = "assessment_type", nullable = false)
    private String assessmentType; // "30_DAY", "60_DAY", "90_DAY", "FINAL"

    @Column(nullable = false)
    @Builder.Default
    private String status = "DRAFT"; // DRAFT, SUBMITTED, APPROVED

    @Column(name = "scheduled_date")
    private LocalDate scheduledDate;

    @Column(name = "completed_date")
    private LocalDate completedDate;

    // Overall scores
    @Column(name = "overall_score")
    private Integer overallScore;

    @Column(name = "overall_rating")
    private String overallRating; // EXCEEDS, MEETS, NEEDS_IMPROVEMENT, UNSATISFACTORY

    // Competency scores (1-5 scale)
    @Column(name = "technical_competency")
    private Integer technicalCompetency;

    @Column(name = "communication_skills")
    private Integer communicationSkills;

    @Column(name = "problem_solving")
    private Integer problemSolving;

    @Column(name = "initiative")
    private Integer initiative;

    @Column(name = "teamwork")
    private Integer teamwork;

    @Column(name = "adaptability")
    private Integer adaptability;

    // Text feedback
    @Column(length = 2000)
    private String accomplishments;

    @Column(name = "goals_met", length = 2000)
    private String goalsMet;

    @Column(name = "areas_of_strength", length = 2000)
    private String areasOfStrength;

    @Column(name = "areas_for_development", length = 2000)
    private String areasForDevelopment;

    @Column(name = "goals_for_next_period", length = 2000)
    private String goalsForNextPeriod;

    @Column(name = "evaluator_comments", length = 3000)
    private String evaluatorComments;

    @Column(name = "mentee_comments", length = 2000)
    private String menteeComments;

    @Column(name = "mentee_acknowledged")
    @Builder.Default
    private boolean menteeAcknowledged = false;

    @Column(name = "acknowledged_date")
    private LocalDate acknowledgedDate;

    @Column(name = "recommendation")
    private String recommendation; // CONTINUE, EXTEND, COMPLETE, TERMINATE
}
