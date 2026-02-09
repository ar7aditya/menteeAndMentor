package com.company.menteeportal.assessment.service;

import com.company.menteeportal.assessment.dto.AssessmentDto;
import com.company.menteeportal.assessment.dto.CreateAssessmentRequest;
import com.company.menteeportal.assessment.dto.UpdateAssessmentRequest;
import com.company.menteeportal.assessment.entity.Assessment;
import com.company.menteeportal.assessment.repository.AssessmentRepository;
import com.company.menteeportal.common.enums.UserRole;
import com.company.menteeportal.common.exception.BadRequestException;
import com.company.menteeportal.common.exception.ForbiddenException;
import com.company.menteeportal.common.exception.ResourceNotFoundException;
import com.company.menteeportal.config.SecurityUser;
import com.company.menteeportal.journey.entity.LearningJourney;
import com.company.menteeportal.journey.repository.LearningJourneyRepository;
import com.company.menteeportal.user.entity.User;
import com.company.menteeportal.user.repository.UserRepository;
import com.company.menteeportal.user.service.UserSecurityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AssessmentService {

    private final AssessmentRepository assessmentRepository;
    private final UserRepository userRepository;
    private final LearningJourneyRepository journeyRepository;
    private final UserSecurityService securityService;

    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;

    @Transactional(readOnly = true)
    public AssessmentDto getAssessmentById(UUID id) {
        Assessment assessment = assessmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assessment", "id", id));
        return mapToDto(assessment);
    }

    @Transactional(readOnly = true)
    public List<AssessmentDto> getAssessmentsByMentee(UUID menteeId) {
        return assessmentRepository.findByMenteeIdWithDetails(menteeId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AssessmentDto> getAssessmentsByEvaluator(UUID evaluatorId) {
        return assessmentRepository.findByEvaluatorIdWithDetails(evaluatorId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AssessmentDto> getPendingAssessments(UUID evaluatorId) {
        return assessmentRepository.findPendingAssessmentsByEvaluator(evaluatorId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AssessmentDto> getAssessmentsByJourney(UUID journeyId) {
        return assessmentRepository.findByLearningJourneyIdOrderByCreatedAtAsc(journeyId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public AssessmentDto createAssessment(CreateAssessmentRequest request) {
        SecurityUser currentUser = securityService.getCurrentUser();
        if (currentUser == null) {
            throw new ForbiddenException("Not authenticated");
        }

        // Only mentors and admins can create assessments
        if (currentUser.getRole() != UserRole.MENTOR && 
            currentUser.getRole() != UserRole.ADMIN && 
            currentUser.getRole() != UserRole.SUPER_ADMIN) {
            throw new ForbiddenException("Only mentors and admins can create assessments");
        }

        User mentee = userRepository.findById(request.getMenteeId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", request.getMenteeId()));

        if (mentee.getRole() != UserRole.MENTEE) {
            throw new BadRequestException("Assessments can only be created for mentees");
        }

        User evaluator = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", currentUser.getId()));

        // Check if assessment already exists for this type
        if (assessmentRepository.existsSubmittedAssessment(mentee.getId(), request.getAssessmentType())) {
            throw new BadRequestException("An assessment of this type has already been submitted for this mentee");
        }

        LearningJourney journey = null;
        if (request.getLearningJourneyId() != null) {
            journey = journeyRepository.findById(request.getLearningJourneyId())
                    .orElseThrow(() -> new ResourceNotFoundException("LearningJourney", "id", request.getLearningJourneyId()));
        }

        Assessment assessment = Assessment.builder()
                .mentee(mentee)
                .evaluator(evaluator)
                .learningJourney(journey)
                .assessmentType(request.getAssessmentType())
                .status("DRAFT")
                .scheduledDate(request.getScheduledDate())
                .overallScore(request.getOverallScore())
                .technicalCompetency(request.getTechnicalCompetency())
                .communicationSkills(request.getCommunicationSkills())
                .problemSolving(request.getProblemSolving())
                .initiative(request.getInitiative())
                .teamwork(request.getTeamwork())
                .adaptability(request.getAdaptability())
                .accomplishments(request.getAccomplishments())
                .goalsMet(request.getGoalsMet())
                .areasOfStrength(request.getAreasOfStrength())
                .areasForDevelopment(request.getAreasForDevelopment())
                .goalsForNextPeriod(request.getGoalsForNextPeriod())
                .evaluatorComments(request.getEvaluatorComments())
                .build();

        assessment = assessmentRepository.save(assessment);
        log.info("Created assessment {} for mentee {}", assessment.getId(), mentee.getId());

        return mapToDto(assessment);
    }

    @Transactional
    public AssessmentDto updateAssessment(UUID id, UpdateAssessmentRequest request) {
        Assessment assessment = assessmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assessment", "id", id));

        SecurityUser currentUser = securityService.getCurrentUser();
        if (currentUser == null) {
            throw new ForbiddenException("Not authenticated");
        }

        // Only evaluator or admin can update
        boolean isEvaluator = assessment.getEvaluator().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole() == UserRole.ADMIN || currentUser.getRole() == UserRole.SUPER_ADMIN;

        if (!isEvaluator && !isAdmin) {
            throw new ForbiddenException("You don't have permission to update this assessment");
        }

        // Update fields
        if (request.getOverallScore() != null) assessment.setOverallScore(request.getOverallScore());
        if (request.getOverallRating() != null) assessment.setOverallRating(request.getOverallRating());
        if (request.getTechnicalCompetency() != null) assessment.setTechnicalCompetency(request.getTechnicalCompetency());
        if (request.getCommunicationSkills() != null) assessment.setCommunicationSkills(request.getCommunicationSkills());
        if (request.getProblemSolving() != null) assessment.setProblemSolving(request.getProblemSolving());
        if (request.getInitiative() != null) assessment.setInitiative(request.getInitiative());
        if (request.getTeamwork() != null) assessment.setTeamwork(request.getTeamwork());
        if (request.getAdaptability() != null) assessment.setAdaptability(request.getAdaptability());
        if (request.getAccomplishments() != null) assessment.setAccomplishments(request.getAccomplishments());
        if (request.getGoalsMet() != null) assessment.setGoalsMet(request.getGoalsMet());
        if (request.getAreasOfStrength() != null) assessment.setAreasOfStrength(request.getAreasOfStrength());
        if (request.getAreasForDevelopment() != null) assessment.setAreasForDevelopment(request.getAreasForDevelopment());
        if (request.getGoalsForNextPeriod() != null) assessment.setGoalsForNextPeriod(request.getGoalsForNextPeriod());
        if (request.getEvaluatorComments() != null) assessment.setEvaluatorComments(request.getEvaluatorComments());
        if (request.getMenteeComments() != null) assessment.setMenteeComments(request.getMenteeComments());
        if (request.getRecommendation() != null) assessment.setRecommendation(request.getRecommendation());

        assessment = assessmentRepository.save(assessment);
        log.info("Updated assessment {}", id);

        return mapToDto(assessment);
    }

    @Transactional
    public AssessmentDto submitAssessment(UUID id) {
        Assessment assessment = assessmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assessment", "id", id));

        SecurityUser currentUser = securityService.getCurrentUser();
        if (currentUser == null) {
            throw new ForbiddenException("Not authenticated");
        }

        boolean isEvaluator = assessment.getEvaluator().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole() == UserRole.ADMIN || currentUser.getRole() == UserRole.SUPER_ADMIN;

        if (!isEvaluator && !isAdmin) {
            throw new ForbiddenException("You don't have permission to submit this assessment");
        }

        if (!"DRAFT".equals(assessment.getStatus())) {
            throw new BadRequestException("Only draft assessments can be submitted");
        }

        assessment.setStatus("SUBMITTED");
        assessment.setCompletedDate(LocalDate.now());

        assessment = assessmentRepository.save(assessment);
        log.info("Submitted assessment {}", id);

        return mapToDto(assessment);
    }

    @Transactional
    public AssessmentDto approveAssessment(UUID id) {
        Assessment assessment = assessmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assessment", "id", id));

        SecurityUser currentUser = securityService.getCurrentUser();
        if (currentUser == null) {
            throw new ForbiddenException("Not authenticated");
        }

        // Only admin can approve
        if (currentUser.getRole() != UserRole.ADMIN && currentUser.getRole() != UserRole.SUPER_ADMIN) {
            throw new ForbiddenException("Only admins can approve assessments");
        }

        if (!"SUBMITTED".equals(assessment.getStatus())) {
            throw new BadRequestException("Only submitted assessments can be approved");
        }

        assessment.setStatus("APPROVED");

        assessment = assessmentRepository.save(assessment);
        log.info("Approved assessment {}", id);

        return mapToDto(assessment);
    }

    @Transactional
    public AssessmentDto acknowledgeAssessment(UUID id, String menteeComments) {
        Assessment assessment = assessmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assessment", "id", id));

        SecurityUser currentUser = securityService.getCurrentUser();
        if (currentUser == null) {
            throw new ForbiddenException("Not authenticated");
        }

        // Only the mentee can acknowledge
        if (!assessment.getMentee().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("Only the assessed mentee can acknowledge this assessment");
        }

        assessment.setMenteeAcknowledged(true);
        assessment.setAcknowledgedDate(LocalDate.now());
        if (menteeComments != null) {
            assessment.setMenteeComments(menteeComments);
        }

        assessment = assessmentRepository.save(assessment);
        log.info("Mentee acknowledged assessment {}", id);

        return mapToDto(assessment);
    }

    @Transactional
    public void deleteAssessment(UUID id) {
        Assessment assessment = assessmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assessment", "id", id));

        SecurityUser currentUser = securityService.getCurrentUser();
        if (currentUser == null) {
            throw new ForbiddenException("Not authenticated");
        }

        boolean isAdmin = currentUser.getRole() == UserRole.ADMIN || currentUser.getRole() == UserRole.SUPER_ADMIN;

        if (!isAdmin) {
            throw new ForbiddenException("Only admins can delete assessments");
        }

        assessmentRepository.delete(assessment);
        log.info("Deleted assessment {}", id);
    }

    // ========== Mapping Methods ==========

    private AssessmentDto mapToDto(Assessment assessment) {
        return AssessmentDto.builder()
                .id(assessment.getId().toString())
                .menteeId(assessment.getMentee().getId().toString())
                .menteeName(assessment.getMentee().getName())
                .evaluatorId(assessment.getEvaluator().getId().toString())
                .evaluatorName(assessment.getEvaluator().getName())
                .learningJourneyId(assessment.getLearningJourney() != null ? assessment.getLearningJourney().getId().toString() : null)
                .assessmentType(assessment.getAssessmentType())
                .status(assessment.getStatus())
                .scheduledDate(assessment.getScheduledDate() != null ? assessment.getScheduledDate().format(ISO_FORMATTER) : null)
                .completedDate(assessment.getCompletedDate() != null ? assessment.getCompletedDate().format(ISO_FORMATTER) : null)
                .overallScore(assessment.getOverallScore())
                .overallRating(assessment.getOverallRating())
                .technicalCompetency(assessment.getTechnicalCompetency())
                .communicationSkills(assessment.getCommunicationSkills())
                .problemSolving(assessment.getProblemSolving())
                .initiative(assessment.getInitiative())
                .teamwork(assessment.getTeamwork())
                .adaptability(assessment.getAdaptability())
                .accomplishments(assessment.getAccomplishments())
                .goalsMet(assessment.getGoalsMet())
                .areasOfStrength(assessment.getAreasOfStrength())
                .areasForDevelopment(assessment.getAreasForDevelopment())
                .goalsForNextPeriod(assessment.getGoalsForNextPeriod())
                .evaluatorComments(assessment.getEvaluatorComments())
                .menteeComments(assessment.getMenteeComments())
                .menteeAcknowledged(assessment.isMenteeAcknowledged())
                .acknowledgedDate(assessment.getAcknowledgedDate() != null ? assessment.getAcknowledgedDate().format(ISO_FORMATTER) : null)
                .recommendation(assessment.getRecommendation())
                .createdAt(assessment.getCreatedAt() != null ? assessment.getCreatedAt().toLocalDate().format(ISO_FORMATTER) : null)
                .build();
    }
}
