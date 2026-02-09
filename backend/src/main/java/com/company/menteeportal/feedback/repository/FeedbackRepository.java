package com.company.menteeportal.feedback.repository;

import com.company.menteeportal.common.enums.FeedbackType;
import com.company.menteeportal.feedback.entity.Feedback;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, UUID> {

    // Feedback received by a user
    List<Feedback> findByToUserIdOrderByCreatedAtDesc(UUID toUserId);

    Page<Feedback> findByToUserId(UUID toUserId, Pageable pageable);

    // Feedback given by a user
    List<Feedback> findByFromUserIdOrderByCreatedAtDesc(UUID fromUserId);

    Page<Feedback> findByFromUserId(UUID fromUserId, Pageable pageable);

    // By type
    List<Feedback> findByToUserIdAndFeedbackType(UUID toUserId, FeedbackType type);

    // Mentor to mentee feedback
    @Query("SELECT f FROM Feedback f WHERE f.fromUser.id = :mentorId AND f.toUser.id = :menteeId ORDER BY f.createdAt DESC")
    List<Feedback> findMentorToMenteeFeedback(@Param("mentorId") UUID mentorId, @Param("menteeId") UUID menteeId);

    // Mentee to mentor feedback
    @Query("SELECT f FROM Feedback f WHERE f.fromUser.id = :menteeId AND f.toUser.id = :mentorId ORDER BY f.createdAt DESC")
    List<Feedback> findMenteeToMentorFeedback(@Param("menteeId") UUID menteeId, @Param("mentorId") UUID mentorId);

    // Average rating for user
    @Query("SELECT AVG(f.rating) FROM Feedback f WHERE f.toUser.id = :userId")
    Double getAverageRatingForUser(@Param("userId") UUID userId);

    // Average rating by type
    @Query("SELECT AVG(f.rating) FROM Feedback f WHERE f.toUser.id = :userId AND f.feedbackType = :type")
    Double getAverageRatingByType(@Param("userId") UUID userId, @Param("type") FeedbackType type);

    // Count feedback
    long countByToUserId(UUID userId);

    long countByFromUserId(UUID userId);

    // With eager loading
    @Query("SELECT f FROM Feedback f JOIN FETCH f.fromUser JOIN FETCH f.toUser WHERE f.toUser.id = :toUserId ORDER BY f.createdAt DESC")
    List<Feedback> findByToUserIdWithDetails(@Param("toUserId") UUID toUserId);

    // Check if feedback already given for a period
    @Query("SELECT COUNT(f) > 0 FROM Feedback f WHERE f.fromUser.id = :fromUserId AND f.toUser.id = :toUserId AND f.periodLabel = :periodLabel")
    boolean existsFeedbackForPeriod(
            @Param("fromUserId") UUID fromUserId, 
            @Param("toUserId") UUID toUserId, 
            @Param("periodLabel") String periodLabel);
}
