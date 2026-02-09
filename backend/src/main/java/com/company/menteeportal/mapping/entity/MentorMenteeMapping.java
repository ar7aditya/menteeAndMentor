package com.company.menteeportal.mapping.entity;

import com.company.menteeportal.common.entity.BaseEntity;
import com.company.menteeportal.program.entity.MentorshipProgram;
import com.company.menteeportal.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "mentor_mentee_mappings", 
       uniqueConstraints = {
           @UniqueConstraint(
               name = "uk_program_mentee", 
               columnNames = {"program_id", "mentee_id"}
           )
       },
       indexes = {
           @Index(name = "idx_mapping_program", columnList = "program_id"),
           @Index(name = "idx_mapping_mentor", columnList = "mentor_id"),
           @Index(name = "idx_mapping_mentee", columnList = "mentee_id")
       })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MentorMenteeMapping extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "program_id", nullable = false)
    private MentorshipProgram program;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mentor_id", nullable = false)
    private User mentor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mentee_id", nullable = false)
    private User mentee;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_by")
    private User assignedBy;

    @Column(name = "assigned_at", nullable = false)
    private LocalDateTime assignedAt;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private boolean isActive = true;

    @PrePersist
    protected void onPrePersist() {
        if (assignedAt == null) {
            assignedAt = LocalDateTime.now();
        }
    }
}
