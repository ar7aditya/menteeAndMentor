package com.company.menteeportal.milestone.repository;

import com.company.menteeportal.common.enums.TaskStatus;
import com.company.menteeportal.milestone.entity.Milestone;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface MilestoneRepository extends JpaRepository<Milestone, UUID> {

    List<Milestone> findByProgramIdOrderByDisplayOrderAsc(UUID programId);

    List<Milestone> findByLearningJourneyIdOrderByDisplayOrderAsc(UUID learningJourneyId);

    List<Milestone> findByProgramIdAndStatus(UUID programId, TaskStatus status);

    @Query("SELECT m FROM Milestone m WHERE m.program.id = :programId ORDER BY m.weekNumber ASC, m.displayOrder ASC")
    List<Milestone> findByProgramIdOrderByWeekAndOrder(@Param("programId") UUID programId);

    @Query("SELECT COUNT(m) FROM Milestone m WHERE m.learningJourneyId = :journeyId AND m.status = 'COMPLETED'")
    long countCompletedByLearningJourney(@Param("journeyId") UUID journeyId);

    @Query("SELECT COUNT(m) FROM Milestone m WHERE m.learningJourneyId = :journeyId")
    long countByLearningJourney(@Param("journeyId") UUID journeyId);

    List<Milestone> findByIsKeystoneEventTrue();

    @Query("SELECT m FROM Milestone m WHERE m.program.id = :programId AND m.isKeystoneEvent = true ORDER BY m.weekNumber ASC")
    List<Milestone> findKeystoneMilestonesByProgram(@Param("programId") UUID programId);
}
