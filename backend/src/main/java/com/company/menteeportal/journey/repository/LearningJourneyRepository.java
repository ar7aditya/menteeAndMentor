package com.company.menteeportal.journey.repository;

import com.company.menteeportal.journey.entity.LearningJourney;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LearningJourneyRepository extends JpaRepository<LearningJourney, UUID> {

    Optional<LearningJourney> findByMenteeId(UUID menteeId);

    List<LearningJourney> findByProgramId(UUID programId);

    Optional<LearningJourney> findByMenteeIdAndProgramId(UUID menteeId, UUID programId);

    Optional<LearningJourney> findByMappingId(UUID mappingId);

    @Query("SELECT lj FROM LearningJourney lj " +
           "JOIN FETCH lj.mentee " +
           "JOIN FETCH lj.program " +
           "WHERE lj.mentee.id = :menteeId")
    Optional<LearningJourney> findByMenteeIdWithDetails(@Param("menteeId") UUID menteeId);

    @Query("SELECT lj FROM LearningJourney lj " +
           "JOIN FETCH lj.mentee " +
           "JOIN FETCH lj.program " +
           "WHERE lj.program.id = :programId AND lj.isCompleted = false")
    List<LearningJourney> findActiveJourneysByProgram(@Param("programId") UUID programId);

    @Query("SELECT COUNT(lj) FROM LearningJourney lj WHERE lj.program.id = :programId AND lj.isCompleted = true")
    long countCompletedByProgram(@Param("programId") UUID programId);

    @Query("SELECT AVG(lj.overallProgress) FROM LearningJourney lj WHERE lj.program.id = :programId")
    Double getAverageProgressByProgram(@Param("programId") UUID programId);
}
