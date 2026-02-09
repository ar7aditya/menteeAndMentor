package com.company.menteeportal.milestone.service;

import com.company.menteeportal.common.enums.TaskStatus;
import com.company.menteeportal.common.exception.ResourceNotFoundException;
import com.company.menteeportal.milestone.dto.CreateMilestoneRequest;
import com.company.menteeportal.milestone.dto.MilestoneDto;
import com.company.menteeportal.milestone.dto.UpdateMilestoneRequest;
import com.company.menteeportal.milestone.entity.Milestone;
import com.company.menteeportal.milestone.repository.MilestoneRepository;
import com.company.menteeportal.program.entity.MentorshipProgram;
import com.company.menteeportal.program.repository.MentorshipProgramRepository;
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
public class MilestoneService {

    private final MilestoneRepository milestoneRepository;
    private final MentorshipProgramRepository programRepository;

    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;

    @Transactional(readOnly = true)
    public MilestoneDto getMilestoneById(UUID id) {
        Milestone milestone = milestoneRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Milestone", "id", id));
        return mapToDto(milestone);
    }

    @Transactional(readOnly = true)
    public List<MilestoneDto> getMilestonesByProgram(UUID programId) {
        return milestoneRepository.findByProgramIdOrderByWeekAndOrder(programId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<MilestoneDto> getMilestonesByLearningJourney(UUID journeyId) {
        return milestoneRepository.findByLearningJourneyIdOrderByDisplayOrderAsc(journeyId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<MilestoneDto> getKeystoneMilestones(UUID programId) {
        return milestoneRepository.findKeystoneMilestonesByProgram(programId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public MilestoneDto createMilestone(CreateMilestoneRequest request) {
        MentorshipProgram program = null;
        if (request.getProgramId() != null) {
            program = programRepository.findById(request.getProgramId())
                    .orElseThrow(() -> new ResourceNotFoundException("Program", "id", request.getProgramId()));
        }

        Milestone milestone = Milestone.builder()
                .name(request.getName())
                .targetDate(request.getTargetDate())
                .status(TaskStatus.PENDING)
                .description(request.getDescription())
                .weekNumber(request.getWeekNumber())
                .isKeystoneEvent(request.getIsKeystoneEvent() != null ? request.getIsKeystoneEvent() : false)
                .program(program)
                .learningJourneyId(request.getLearningJourneyId())
                .displayOrder(request.getDisplayOrder() != null ? request.getDisplayOrder() : 0)
                .build();

        milestone = milestoneRepository.save(milestone);
        log.info("Created milestone {}", milestone.getId());

        return mapToDto(milestone);
    }

    @Transactional
    public MilestoneDto updateMilestone(UUID id, UpdateMilestoneRequest request) {
        Milestone milestone = milestoneRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Milestone", "id", id));

        if (request.getName() != null) {
            milestone.setName(request.getName());
        }
        if (request.getTargetDate() != null) {
            milestone.setTargetDate(request.getTargetDate());
        }
        if (request.getAchievedDate() != null) {
            milestone.setAchievedDate(request.getAchievedDate());
        }
        if (request.getStatus() != null) {
            milestone.setStatus(request.getStatus());
            // Auto-set achieved date when completed
            if (request.getStatus() == TaskStatus.COMPLETED && milestone.getAchievedDate() == null) {
                milestone.setAchievedDate(LocalDate.now());
            }
        }
        if (request.getDescription() != null) {
            milestone.setDescription(request.getDescription());
        }
        if (request.getWeekNumber() != null) {
            milestone.setWeekNumber(request.getWeekNumber());
        }
        if (request.getIsKeystoneEvent() != null) {
            milestone.setKeystoneEvent(request.getIsKeystoneEvent());
        }
        if (request.getDisplayOrder() != null) {
            milestone.setDisplayOrder(request.getDisplayOrder());
        }

        milestone = milestoneRepository.save(milestone);
        log.info("Updated milestone {}", id);

        return mapToDto(milestone);
    }

    @Transactional
    public MilestoneDto markMilestoneCompleted(UUID id) {
        Milestone milestone = milestoneRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Milestone", "id", id));

        milestone.setStatus(TaskStatus.COMPLETED);
        milestone.setAchievedDate(LocalDate.now());

        milestone = milestoneRepository.save(milestone);
        log.info("Marked milestone {} as completed", id);

        return mapToDto(milestone);
    }

    @Transactional
    public MilestoneDto updateMilestoneStatus(UUID id, String statusString) {
        Milestone milestone = milestoneRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Milestone", "id", id));

        TaskStatus status = TaskStatus.fromValue(statusString);
        milestone.setStatus(status);
        
        // Auto-set achieved date when completed
        if (status == TaskStatus.COMPLETED && milestone.getAchievedDate() == null) {
            milestone.setAchievedDate(LocalDate.now());
        }

        milestone = milestoneRepository.save(milestone);
        log.info("Updated milestone {} status to {}", id, status);

        return mapToDto(milestone);
    }

    @Transactional
    public void deleteMilestone(UUID id) {
        if (!milestoneRepository.existsById(id)) {
            throw new ResourceNotFoundException("Milestone", "id", id);
        }
        milestoneRepository.deleteById(id);
        log.info("Deleted milestone {}", id);
    }

    // ========== Mapping Methods ==========

    private MilestoneDto mapToDto(Milestone milestone) {
        return MilestoneDto.builder()
                .id(milestone.getId().toString())
                .name(milestone.getName())
                .date(milestone.getTargetDate() != null ? milestone.getTargetDate().format(ISO_FORMATTER) : null)
                .achievedDate(milestone.getAchievedDate() != null ? milestone.getAchievedDate().format(ISO_FORMATTER) : null)
                .status(milestone.getStatus())
                .description(milestone.getDescription())
                .weekNumber(milestone.getWeekNumber())
                .isKeystoneEvent(milestone.isKeystoneEvent())
                .programId(milestone.getProgram() != null ? milestone.getProgram().getId().toString() : null)
                .learningJourneyId(milestone.getLearningJourneyId() != null ? milestone.getLearningJourneyId().toString() : null)
                .displayOrder(milestone.getDisplayOrder())
                .build();
    }
}
