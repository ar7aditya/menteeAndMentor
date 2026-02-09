package com.company.menteeportal.task.repository;

import com.company.menteeportal.common.enums.TaskStatus;
import com.company.menteeportal.task.entity.Task;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface TaskRepository extends JpaRepository<Task, UUID> {

    // Find by assigned user (mentee)
    List<Task> findByAssignedToId(UUID assignedToId);
    
    Page<Task> findByAssignedToId(UUID assignedToId, Pageable pageable);

    List<Task> findByAssignedToIdAndStatus(UUID assignedToId, TaskStatus status);

    // Find by creator (mentor)
    List<Task> findByCreatedById(UUID createdById);
    
    Page<Task> findByCreatedById(UUID createdById, Pageable pageable);

    // Find by learning journey
    List<Task> findByLearningJourneyId(UUID learningJourneyId);

    // Find overdue tasks
    @Query("SELECT t FROM Task t WHERE t.assignedTo.id = :menteeId AND t.dueDate < :today AND t.status != 'COMPLETED'")
    List<Task> findOverdueTasks(@Param("menteeId") UUID menteeId, @Param("today") LocalDate today);

    // Find upcoming tasks (due within days)
    @Query("SELECT t FROM Task t WHERE t.assignedTo.id = :menteeId AND t.dueDate BETWEEN :today AND :endDate AND t.status != 'COMPLETED'")
    List<Task> findUpcomingTasks(
            @Param("menteeId") UUID menteeId, 
            @Param("today") LocalDate today, 
            @Param("endDate") LocalDate endDate);

    // Count tasks by status for a mentee
    @Query("SELECT COUNT(t) FROM Task t WHERE t.assignedTo.id = :menteeId AND t.status = :status")
    long countByAssignedToIdAndStatus(@Param("menteeId") UUID menteeId, @Param("status") TaskStatus status);

    // Count completed tasks
    @Query("SELECT COUNT(t) FROM Task t WHERE t.assignedTo.id = :menteeId AND t.status = 'COMPLETED'")
    long countCompletedByMentee(@Param("menteeId") UUID menteeId);

    // Count total tasks
    long countByAssignedToId(UUID menteeId);

    // Find tasks created by mentor for specific mentee
    @Query("SELECT t FROM Task t WHERE t.createdBy.id = :mentorId AND t.assignedTo.id = :menteeId")
    List<Task> findByMentorAndMentee(@Param("mentorId") UUID mentorId, @Param("menteeId") UUID menteeId);

    // With eager loading
    @Query("SELECT t FROM Task t JOIN FETCH t.assignedTo JOIN FETCH t.createdBy WHERE t.assignedTo.id = :menteeId")
    List<Task> findByAssignedToIdWithDetails(@Param("menteeId") UUID menteeId);
}
