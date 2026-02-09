package com.company.menteeportal.feedback.service;

import com.company.menteeportal.common.dto.PagedResponse;
import com.company.menteeportal.common.enums.FeedbackType;
import com.company.menteeportal.common.exception.BadRequestException;
import com.company.menteeportal.common.exception.ForbiddenException;
import com.company.menteeportal.common.exception.ResourceNotFoundException;
import com.company.menteeportal.config.SecurityUser;
import com.company.menteeportal.feedback.dto.CreateFeedbackRequest;
import com.company.menteeportal.feedback.dto.FeedbackDto;
import com.company.menteeportal.feedback.dto.FeedbackSummaryDto;
import com.company.menteeportal.feedback.entity.Feedback;
import com.company.menteeportal.feedback.repository.FeedbackRepository;
import com.company.menteeportal.user.entity.User;
import com.company.menteeportal.user.repository.UserRepository;
import com.company.menteeportal.user.service.UserSecurityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final UserRepository userRepository;
    private final UserSecurityService securityService;

    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;

    @Transactional(readOnly = true)
    public FeedbackDto getFeedbackById(UUID id) {
        Feedback feedback = feedbackRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback", "id", id));
        return mapToDto(feedback);
    }

    @Transactional(readOnly = true)
    public List<FeedbackDto> getFeedbackReceivedByUser(UUID userId) {
        return feedbackRepository.findByToUserIdWithDetails(userId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PagedResponse<FeedbackDto> getFeedbackReceivedByUserPaged(UUID userId, Pageable pageable) {
        Page<Feedback> page = feedbackRepository.findByToUserId(userId, pageable);
        List<FeedbackDto> feedbackDtos = page.getContent().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
        return PagedResponse.from(page, feedbackDtos);
    }

    @Transactional(readOnly = true)
    public List<FeedbackDto> getFeedbackGivenByUser(UUID userId) {
        return feedbackRepository.findByFromUserIdOrderByCreatedAtDesc(userId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<FeedbackDto> getMentorToMenteeFeedback(UUID mentorId, UUID menteeId) {
        return feedbackRepository.findMentorToMenteeFeedback(mentorId, menteeId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<FeedbackDto> getMenteeToMentorFeedback(UUID menteeId, UUID mentorId) {
        return feedbackRepository.findMenteeToMentorFeedback(menteeId, mentorId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public FeedbackDto createFeedback(CreateFeedbackRequest request) {
        SecurityUser currentUser = securityService.getCurrentUser();
        if (currentUser == null) {
            throw new ForbiddenException("Not authenticated");
        }

        User fromUser = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", currentUser.getId()));

        User toUser = userRepository.findById(request.getToUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", request.getToUserId()));

        if (fromUser.getId().equals(toUser.getId())) {
            throw new BadRequestException("Cannot provide feedback to yourself");
        }

        // Check for duplicate feedback in same period
        if (request.getPeriodLabel() != null) {
            boolean exists = feedbackRepository.existsFeedbackForPeriod(
                    fromUser.getId(), toUser.getId(), request.getPeriodLabel());
            if (exists) {
                throw new BadRequestException("Feedback already submitted for this period");
            }
        }

        Feedback feedback = Feedback.builder()
                .fromUser(fromUser)
                .toUser(toUser)
                .feedbackType(request.getFeedbackType())
                .rating(request.getRating())
                .comments(request.getComments())
                .isAnonymous(request.getIsAnonymous() != null ? request.getIsAnonymous() : false)
                .weekNumber(request.getWeekNumber())
                .periodLabel(request.getPeriodLabel())
                .communicationRating(request.getCommunicationRating())
                .technicalSkillsRating(request.getTechnicalSkillsRating())
                .availabilityRating(request.getAvailabilityRating())
                .overallSatisfactionRating(request.getOverallSatisfactionRating())
                .strengths(request.getStrengths())
                .areasForImprovement(request.getAreasForImprovement())
                .build();

        feedback = feedbackRepository.save(feedback);
        log.info("Created feedback {} from {} to {}", feedback.getId(), fromUser.getId(), toUser.getId());

        return mapToDto(feedback);
    }

    @Transactional
    public void deleteFeedback(UUID id) {
        Feedback feedback = feedbackRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback", "id", id));

        SecurityUser currentUser = securityService.getCurrentUser();
        if (currentUser == null) {
            throw new ForbiddenException("Not authenticated");
        }

        // Only creator or admin can delete
        boolean isCreator = feedback.getFromUser().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole().name().contains("ADMIN");

        if (!isCreator && !isAdmin) {
            throw new ForbiddenException("You don't have permission to delete this feedback");
        }

        feedbackRepository.delete(feedback);
        log.info("Deleted feedback {}", id);
    }

    @Transactional(readOnly = true)
    public FeedbackSummaryDto getFeedbackSummary(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Double avgRating = feedbackRepository.getAverageRatingForUser(userId);
        long received = feedbackRepository.countByToUserId(userId);
        long given = feedbackRepository.countByFromUserId(userId);

        return FeedbackSummaryDto.builder()
                .userId(userId.toString())
                .userName(user.getName())
                .averageRating(avgRating != null ? avgRating : 0.0)
                .totalFeedbackReceived(received)
                .totalFeedbackGiven(given)
                .build();
    }

    // ========== Mapping Methods ==========

    private FeedbackDto mapToDto(Feedback feedback) {
        FeedbackDto.FeedbackDtoBuilder builder = FeedbackDto.builder()
                .id(feedback.getId().toString())
                .toUserId(feedback.getToUser().getId().toString())
                .toUserName(feedback.getToUser().getName())
                .feedbackType(feedback.getFeedbackType())
                .rating(feedback.getRating())
                .comments(feedback.getComments())
                .isAnonymous(feedback.isAnonymous())
                .weekNumber(feedback.getWeekNumber())
                .periodLabel(feedback.getPeriodLabel())
                .createdAt(feedback.getCreatedAt() != null ? feedback.getCreatedAt().toLocalDate().format(ISO_FORMATTER) : null)
                .communicationRating(feedback.getCommunicationRating())
                .technicalSkillsRating(feedback.getTechnicalSkillsRating())
                .availabilityRating(feedback.getAvailabilityRating())
                .overallSatisfactionRating(feedback.getOverallSatisfactionRating())
                .strengths(feedback.getStrengths())
                .areasForImprovement(feedback.getAreasForImprovement());

        // Only include fromUser info if not anonymous
        if (!feedback.isAnonymous()) {
            builder.fromUserId(feedback.getFromUser().getId().toString());
            builder.fromUserName(feedback.getFromUser().getName());
        }

        return builder.build();
    }
}
