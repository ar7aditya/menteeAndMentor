package com.company.menteeportal.journey.service;

import com.company.menteeportal.common.enums.TaskStatus;
import com.company.menteeportal.common.enums.UserRole;
import com.company.menteeportal.common.exception.BadRequestException;
import com.company.menteeportal.common.exception.ResourceNotFoundException;
import com.company.menteeportal.journey.dto.*;
import com.company.menteeportal.journey.entity.LearningJourney;
import com.company.menteeportal.journey.repository.LearningJourneyRepository;
import com.company.menteeportal.mapping.entity.MentorMenteeMapping;
import com.company.menteeportal.mapping.repository.MentorMenteeMappingRepository;
import com.company.menteeportal.milestone.dto.MilestoneDto;
import com.company.menteeportal.milestone.entity.Milestone;
import com.company.menteeportal.milestone.repository.MilestoneRepository;
import com.company.menteeportal.program.entity.MentorshipProgram;
import com.company.menteeportal.program.repository.MentorshipProgramRepository;
import com.company.menteeportal.task.dto.TaskDto;
import com.company.menteeportal.task.entity.Task;
import com.company.menteeportal.task.repository.TaskRepository;
import com.company.menteeportal.user.entity.User;
import com.company.menteeportal.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class LearningJourneyService {

    private final LearningJourneyRepository journeyRepository;
    private final TaskRepository taskRepository;
    private final MilestoneRepository milestoneRepository;
    private final UserRepository userRepository;
    private final MentorshipProgramRepository programRepository;
    private final MentorMenteeMappingRepository mappingRepository;

    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;

    @Transactional(readOnly = true)
    public LearningJourneyDto getJourneyByMentee(UUID menteeId, boolean includeTasks, boolean includeMilestones) {
        LearningJourney journey = journeyRepository.findByMenteeIdWithDetails(menteeId)
                .orElseThrow(() -> new ResourceNotFoundException("LearningJourney", "menteeId", menteeId));
        return mapToDto(journey, includeTasks, includeMilestones);
    }

    @Transactional(readOnly = true)
    public LearningJourneyDto getJourneyById(UUID id, boolean includeTasks, boolean includeMilestones) {
        LearningJourney journey = journeyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("LearningJourney", "id", id));
        return mapToDto(journey, includeTasks, includeMilestones);
    }

    @Transactional(readOnly = true)
    public List<LearningJourneyDto> getJourneysByProgram(UUID programId) {
        return journeyRepository.findActiveJourneysByProgram(programId).stream()
                .map(j -> mapToDto(j, false, false))
                .collect(Collectors.toList());
    }

    @Transactional
    public LearningJourneyDto createJourney(CreateLearningJourneyRequest request) {
        // Check if journey already exists
        if (journeyRepository.findByMenteeIdAndProgramId(request.getMenteeId(), request.getProgramId()).isPresent()) {
            throw new BadRequestException("Learning journey already exists for this mentee and program");
        }

        User mentee = userRepository.findById(request.getMenteeId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", request.getMenteeId()));

        if (mentee.getRole() != UserRole.MENTEE) {
            throw new BadRequestException("Learning journeys can only be created for mentees");
        }

        MentorshipProgram program = programRepository.findById(request.getProgramId())
                .orElseThrow(() -> new ResourceNotFoundException("Program", "id", request.getProgramId()));

        MentorMenteeMapping mapping = null;
        if (request.getMappingId() != null) {
            mapping = mappingRepository.findById(request.getMappingId())
                    .orElseThrow(() -> new ResourceNotFoundException("Mapping", "id", request.getMappingId()));
        }

        LocalDate startDate = request.getStartDate() != null ? request.getStartDate() : LocalDate.now();

        LearningJourney journey = LearningJourney.builder()
                .mentee(mentee)
                .program(program)
                .mapping(mapping)
                .startDate(startDate)
                .day30TargetDate(startDate.plusDays(30))
                .day60TargetDate(startDate.plusDays(60))
                .day90TargetDate(startDate.plusDays(90))
                .day30Progress(0)
                .day60Progress(0)
                .day90Progress(0)
                .overallProgress(0)
                .currentPhase(1)
                .isCompleted(false)
                .notes(request.getNotes())
                .build();

        journey = journeyRepository.save(journey);
        log.info("Created learning journey {} for mentee {}", journey.getId(), mentee.getId());

        return mapToDto(journey, false, false);
    }

    @Transactional
    public LearningJourneyDto updateJourney(UUID id, UpdateLearningJourneyRequest request) {
        LearningJourney journey = journeyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("LearningJourney", "id", id));

        if (request.getDay30Progress() != null) {
            journey.setDay30Progress(request.getDay30Progress());
        }
        if (request.getDay60Progress() != null) {
            journey.setDay60Progress(request.getDay60Progress());
        }
        if (request.getDay90Progress() != null) {
            journey.setDay90Progress(request.getDay90Progress());
        }
        if (request.getCurrentPhase() != null) {
            journey.setCurrentPhase(request.getCurrentPhase());
        }
        if (request.getIsCompleted() != null) {
            journey.setCompleted(request.getIsCompleted());
            if (request.getIsCompleted() && journey.getCompletedDate() == null) {
                journey.setCompletedDate(LocalDate.now());
            }
        }
        if (request.getNotes() != null) {
            journey.setNotes(request.getNotes());
        }

        // Recalculate overall progress
        int overallProgress = (journey.getDay30Progress() + journey.getDay60Progress() + journey.getDay90Progress()) / 3;
        journey.setOverallProgress(overallProgress);

        journey = journeyRepository.save(journey);
        log.info("Updated learning journey {}", id);

        return mapToDto(journey, false, false);
    }

    @Transactional
    public LearningJourneyDto recalculateProgress(UUID id) {
        LearningJourney journey = journeyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("LearningJourney", "id", id));

        UUID journeyId = journey.getId();
        UUID menteeId = journey.getMentee().getId();

        // Get tasks
        List<Task> tasks = taskRepository.findByLearningJourneyId(journeyId);
        if (tasks.isEmpty()) {
            tasks = taskRepository.findByAssignedToId(menteeId);
        }

        // Get milestones
        List<Milestone> milestones = milestoneRepository.findByLearningJourneyIdOrderByDisplayOrderAsc(journeyId);

        // Calculate progress based on completed tasks/milestones
        long totalTasks = tasks.size();
        long completedTasks = tasks.stream().filter(t -> t.getStatus() == TaskStatus.COMPLETED).count();

        long totalMilestones = milestones.size();
        long completedMilestones = milestones.stream().filter(m -> m.getStatus() == TaskStatus.COMPLETED).count();

        // Weighted calculation: tasks = 60%, milestones = 40%
        int taskProgress = totalTasks > 0 ? (int) ((completedTasks * 100) / totalTasks) : 0;
        int milestoneProgress = totalMilestones > 0 ? (int) ((completedMilestones * 100) / totalMilestones) : 0;
        int overallProgress = (int) (taskProgress * 0.6 + milestoneProgress * 0.4);

        // Determine current phase based on date
        LocalDate today = LocalDate.now();
        int currentPhase = 1;
        if (today.isAfter(journey.getDay60TargetDate())) {
            currentPhase = 3;
        } else if (today.isAfter(journey.getDay30TargetDate())) {
            currentPhase = 2;
        }

        // Update journey
        journey.setOverallProgress(overallProgress);
        journey.setCurrentPhase(currentPhase);

        // Phase-specific progress (simplified - assign overall to current phase for now)
        if (currentPhase == 1) {
            journey.setDay30Progress(overallProgress);
        } else if (currentPhase == 2) {
            journey.setDay30Progress(100); // Assume phase 1 complete if in phase 2
            journey.setDay60Progress(overallProgress);
        } else {
            journey.setDay30Progress(100);
            journey.setDay60Progress(100);
            journey.setDay90Progress(overallProgress);
        }

        journey = journeyRepository.save(journey);
        log.info("Recalculated progress for journey {}: {}%", id, overallProgress);

        return mapToDto(journey, true, true);
    }

    @Transactional
    public void deleteJourney(UUID id) {
        if (!journeyRepository.existsById(id)) {
            throw new ResourceNotFoundException("LearningJourney", "id", id);
        }
        journeyRepository.deleteById(id);
        log.info("Deleted learning journey {}", id);
    }

    // ========== Mapping Methods ==========

    private LearningJourneyDto mapToDto(LearningJourney journey, boolean includeTasks, boolean includeMilestones) {
        LearningJourneyDto.LearningJourneyDtoBuilder builder = LearningJourneyDto.builder()
                .id(journey.getId().toString())
                .menteeId(journey.getMentee().getId().toString())
                .menteeName(journey.getMentee().getName())
                .programId(journey.getProgram().getId().toString())
                .programName(journey.getProgram().getName())
                .startDate(journey.getStartDate().format(ISO_FORMATTER))
                .day30TargetDate(journey.getDay30TargetDate() != null ? journey.getDay30TargetDate().format(ISO_FORMATTER) : null)
                .day60TargetDate(journey.getDay60TargetDate() != null ? journey.getDay60TargetDate().format(ISO_FORMATTER) : null)
                .day90TargetDate(journey.getDay90TargetDate() != null ? journey.getDay90TargetDate().format(ISO_FORMATTER) : null)
                .day30Progress(journey.getDay30Progress())
                .day60Progress(journey.getDay60Progress())
                .day90Progress(journey.getDay90Progress())
                .overallProgress(journey.getOverallProgress())
                .currentPhase(journey.getCurrentPhase())
                .currentPhaseName(getPhaseName(journey.getCurrentPhase()))
                .isCompleted(journey.isCompleted())
                .completedDate(journey.getCompletedDate() != null ? journey.getCompletedDate().format(ISO_FORMATTER) : null);

        // Calculate days into journey
        long daysIntoJourney = ChronoUnit.DAYS.between(journey.getStartDate(), LocalDate.now());
        builder.daysIntoJourney((int) Math.max(0, daysIntoJourney));
        builder.daysRemaining((int) Math.max(0, 90 - daysIntoJourney));

        // Add mentor info if mapping exists
        if (journey.getMapping() != null) {
            builder.mentorId(journey.getMapping().getMentor().getId().toString());
            builder.mentorName(journey.getMapping().getMentor().getName());
        }

        if (includeTasks) {
            List<Task> tasks = taskRepository.findByLearningJourneyId(journey.getId());
            if (tasks.isEmpty()) {
                tasks = taskRepository.findByAssignedToId(journey.getMentee().getId());
            }
            builder.tasks(tasks.stream().map(this::mapTaskToDto).collect(Collectors.toList()));
        }

        if (includeMilestones) {
            List<Milestone> milestones = milestoneRepository.findByLearningJourneyIdOrderByDisplayOrderAsc(journey.getId());
            builder.milestones(milestones.stream().map(this::mapMilestoneToDto).collect(Collectors.toList()));
        }

        // Build phase progress
        builder.phase30(calculatePhaseProgress(journey, 1, includeTasks ? builder.build().getTasks() : null));
        builder.phase60(calculatePhaseProgress(journey, 2, includeTasks ? builder.build().getTasks() : null));
        builder.phase90(calculatePhaseProgress(journey, 3, includeTasks ? builder.build().getTasks() : null));

        return builder.build();
    }

    private PhaseProgress calculatePhaseProgress(LearningJourney journey, int phase, List<TaskDto> tasks) {
        // Simple phase progress calculation
        int progress = switch (phase) {
            case 1 -> journey.getDay30Progress();
            case 2 -> journey.getDay60Progress();
            case 3 -> journey.getDay90Progress();
            default -> 0;
        };

        String status = "NOT_STARTED";
        if (progress >= 100) {
            status = "COMPLETED";
        } else if (progress > 0) {
            status = "IN_PROGRESS";
        } else if (journey.getCurrentPhase() >= phase) {
            status = "IN_PROGRESS";
        }

        return PhaseProgress.builder()
                .progressPercent(progress)
                .status(status)
                .build();
    }

    private String getPhaseName(Integer phase) {
        return switch (phase) {
            case 1 -> "30-Day Foundation";
            case 2 -> "60-Day Growth";
            case 3 -> "90-Day Mastery";
            default -> "Unknown";
        };
    }

    private TaskDto mapTaskToDto(Task task) {
        return TaskDto.builder()
                .id(task.getId().toString())
                .title(task.getTitle())
                .description(task.getDescription())
                .status(task.getStatus())
                .priority(task.getPriority())
                .dueDate(task.getDueDate() != null ? task.getDueDate().format(ISO_FORMATTER) : null)
                .progress(task.getProgress())
                .assignedTo(task.getAssignedTo().getId().toString())
                .createdBy(task.getCreatedBy().getId().toString())
                .category(task.getCategory())
                .build();
    }

    private MilestoneDto mapMilestoneToDto(Milestone milestone) {
        return MilestoneDto.builder()
                .id(milestone.getId().toString())
                .name(milestone.getName())
                .date(milestone.getTargetDate() != null ? milestone.getTargetDate().format(ISO_FORMATTER) : null)
                .status(milestone.getStatus())
                .description(milestone.getDescription())
                .weekNumber(milestone.getWeekNumber())
                .isKeystoneEvent(milestone.isKeystoneEvent())
                .build();
    }
}
