package com.company.menteeportal.user.repository;

import com.company.menteeportal.common.enums.MenteeStatus;
import com.company.menteeportal.user.entity.MenteeProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MenteeProfileRepository extends JpaRepository<MenteeProfile, UUID> {

    Optional<MenteeProfile> findByUserId(UUID userId);

    boolean existsByUserId(UUID userId);

    List<MenteeProfile> findByProgramId(UUID programId);

    Page<MenteeProfile> findByProgramId(UUID programId, Pageable pageable);

    List<MenteeProfile> findByStatus(MenteeStatus status);

    @Query("SELECT mp FROM MenteeProfile mp JOIN mp.user u WHERE mp.programId = :programId AND u.active = true")
    List<MenteeProfile> findActiveByProgramId(@Param("programId") UUID programId);

    @Query("SELECT COUNT(mp) FROM MenteeProfile mp JOIN mp.user u WHERE u.active = true")
    long countActiveMentees();

    @Query("SELECT mp FROM MenteeProfile mp WHERE mp.conversionReady = true")
    List<MenteeProfile> findConversionReady();

    @Query("SELECT AVG(mp.hireabilityScore) FROM MenteeProfile mp WHERE mp.hireabilityScore IS NOT NULL")
    Double getAverageHireabilityScore();
}
