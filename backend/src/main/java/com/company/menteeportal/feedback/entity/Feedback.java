package com.company.menteeportal.feedback.entity;

import com.company.menteeportal.common.entity.BaseEntity;
import com.company.menteeportal.common.enums.FeedbackType;
import com.company.menteeportal.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "feedback", indexes = {
        @Index(name = "idx_feedback_from_user", columnList = "from_user_id"),
        @Index(name = "idx_feedback_to_user", columnList = "to_user_id"),
        @Index(name = "idx_feedback_type", columnList = "feedback_type"),
        @Index(name = "idx_feedback_rating", columnList = "rating")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Feedback extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_user_id", nullable = false)
    private User fromUser;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_user_id", nullable = false)
    private User toUser;

    @Enumerated(EnumType.STRING)
    @Column(name = "feedback_type", nullable = false)
    private FeedbackType feedbackType;

    @Column(nullable = false)
    private Integer rating; // 1-5

    @Column(length = 3000)
    private String comments;

    @Column(name = "is_anonymous")
    @Builder.Default
    private boolean isAnonymous = false;

    @Column(name = "week_number")
    private Integer weekNumber;

    @Column(name = "period_label")
    private String periodLabel; // e.g., "30-Day Review", "60-Day Review"

    // Specific feedback dimensions (optional, for detailed feedback forms)
    @Column(name = "communication_rating")
    private Integer communicationRating;

    @Column(name = "technical_skills_rating")
    private Integer technicalSkillsRating;

    @Column(name = "availability_rating")
    private Integer availabilityRating;

    @Column(name = "overall_satisfaction_rating")
    private Integer overallSatisfactionRating;

    @Column(length = 1000)
    private String strengths;

    @Column(name = "areas_for_improvement", length = 1000)
    private String areasForImprovement;
}
