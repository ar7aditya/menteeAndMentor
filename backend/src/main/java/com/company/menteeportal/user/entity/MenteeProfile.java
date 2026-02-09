package com.company.menteeportal.user.entity;

import com.company.menteeportal.common.entity.BaseEntity;
import com.company.menteeportal.common.enums.MenteeStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "mentee_profiles", indexes = {
        @Index(name = "idx_mentee_profiles_status", columnList = "status"),
        @Index(name = "idx_mentee_profiles_program_id", columnList = "program_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MenteeProfile extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column
    private LocalDate joinDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private MenteeStatus status = MenteeStatus.ACTIVE;

    @Column
    private String targetRole;

    @Column
    @Builder.Default
    private boolean hireable = false;

    @Column(name = "program_id")
    private UUID programId;

    @Column
    private Integer hireabilityScore;

    @Column
    @Builder.Default
    private boolean conversionReady = false;
}
