package com.company.menteeportal.user.entity;

import com.company.menteeportal.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "mentor_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MentorProfile extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column
    private String specialization;

    @Column
    private Integer yearsOfExperience;

    @Column(length = 1000)
    private String bio;

    @Column(precision = 3, scale = 2)
    private BigDecimal rating;
}
