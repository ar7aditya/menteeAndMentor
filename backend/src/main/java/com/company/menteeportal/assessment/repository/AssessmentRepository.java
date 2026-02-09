package com.company.menteeportal.assessment.repository;

import com.company.menteeportal.assessment.entity.Assessment;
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
public interface AssessmentRepository extends JpaRepository<Assessment, UUID> {

    // By mentee
    List<Assessment> findByMenteeIdOrderByCreatedAtDesc(UUID menteeId);

    Page<Assessment> findByMenteeId(UUID menteeId, Pageable pageable);

    // By evaluator
    List<Assessment> findByEvaluatorIdOrderByCreatedAtDesc(UUID evaluatorId);

    Page<Assessment> findByEvaluatorId(UUID evaluatorId, Pageable pageable);

    // By type
    Optional<Assessment> findByMenteeIdAndAssessmentType(UUID menteeId, String assessmentType);

    List<Assessment> findByAssessmentType(String assessmentType);

    // By status
    List<Assessment> findByStatus(String status);

    List<Assessment> findByMenteeIdAndStatus(UUID menteeId, String status);

    // By learning journey
    List<Assessment> findByLearningJourneyIdOrderByCreatedAtAsc(UUID journeyId);

    // With eager loading
    @Query("SELECT a FROM Assessment a JOIN FETCH a.mentee JOIN FETCH a.evaluator WHERE a.mentee.id = :menteeId ORDER BY a.createdAt DESC")
    List<Assessment> findByMenteeIdWithDetails(@Param("menteeId") UUID menteeId);

    @Query("SELECT a FROM Assessment a JOIN FETCH a.mentee JOIN FETCH a.evaluator WHERE a.evaluator.id = :evaluatorId ORDER BY a.createdAt DESC")
    List<Assessment> findByEvaluatorIdWithDetails(@Param("evaluatorId") UUID evaluatorId);

    // Check if assessment already exists
    @Query("SELECT COUNT(a) > 0 FROM Assessment a WHERE a.mentee.id = :menteeId AND a.assessmentType = :type AND a.status != 'DRAFT'")
    boolean existsSubmittedAssessment(
            @Param("menteeId") UUID menteeId, 
            @Param("type") String assessmentType);

    // Average scores
    @Query("SELECT AVG(a.overallScore) FROM Assessment a WHERE a.mentee.id = :menteeId AND a.status = 'APPROVED'")
    Double getAverageScoreByMentee(@Param("menteeId") UUID menteeId);

    // Pending assessments for evaluator
    @Query("SELECT a FROM Assessment a WHERE a.evaluator.id = :evaluatorId AND a.status = 'DRAFT' ORDER BY a.scheduledDate ASC")
    List<Assessment> findPendingAssessmentsByEvaluator(@Param("evaluatorId") UUID evaluatorId);
}
