package com.company.menteeportal.mapping.service;

import com.company.menteeportal.common.enums.UserRole;
import com.company.menteeportal.common.exception.BadRequestException;
import com.company.menteeportal.common.exception.DuplicateResourceException;
import com.company.menteeportal.common.exception.ResourceNotFoundException;
import com.company.menteeportal.config.SecurityUser;
import com.company.menteeportal.mapping.dto.CreateMappingRequest;
import com.company.menteeportal.mapping.dto.MentorMappingDto;
import com.company.menteeportal.mapping.dto.UpdateMappingRequest;
import com.company.menteeportal.mapping.entity.MentorMenteeMapping;
import com.company.menteeportal.mapping.repository.MentorMenteeMappingRepository;
import com.company.menteeportal.program.entity.MentorshipProgram;
import com.company.menteeportal.program.repository.MentorshipProgramRepository;
import com.company.menteeportal.user.dto.MenteeDto;
import com.company.menteeportal.user.dto.MentorDto;
import com.company.menteeportal.user.entity.User;
import com.company.menteeportal.user.repository.UserRepository;
import com.company.menteeportal.user.service.UserSecurityService;
import com.company.menteeportal.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class MentorMenteeMappingService {

    private final MentorMenteeMappingRepository mappingRepository;
    private final MentorshipProgramRepository programRepository;
    private final UserRepository userRepository;
    private final UserService userService;
    private final UserSecurityService securityService;

    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;

    @Transactional(readOnly = true)
    public MentorMappingDto getMappingById(UUID id) {
        MentorMenteeMapping mapping = mappingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mapping", "id", id));
        return mapToDto(mapping);
    }

    @Transactional(readOnly = true)
    public List<MentorMappingDto> getMappingsByProgram(UUID programId) {
        return mappingRepository.findByProgramIdWithDetails(programId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<MentorMappingDto> getActiveMappingsByProgram(UUID programId) {
        return mappingRepository.findByProgramIdAndIsActiveTrue(programId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<MenteeDto> getMenteesByMentor(UUID mentorId) {
        List<MentorMenteeMapping> mappings = mappingRepository.findActiveMappingsByMentorWithDetails(mentorId);
        return mappings.stream()
                .map(mapping -> userService.mapToMenteeDto(mapping.getMentee(), mentorId.toString()))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<MentorMappingDto> getMappingsByMentor(UUID mentorId) {
        List<MentorMenteeMapping> mappings = mappingRepository.findActiveMappingsByMentorWithDetails(mentorId);
        return mappings.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<MentorMappingDto> getMappingsByMentee(UUID menteeId) {
        List<MentorMenteeMapping> mappings = mappingRepository.findActiveMappingsByMenteeWithDetails(menteeId);
        return mappings.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public MentorDto getMentorByMentee(UUID menteeId) {
        MentorMenteeMapping mapping = mappingRepository.findActiveMappingByMenteeWithDetails(menteeId)
                .orElse(null);
        
        if (mapping == null) {
            return null;  // No active mentor assigned
        }
        
        return userService.mapToMentorDto(mapping.getMentor());
    }

    @Transactional(readOnly = true)
    public List<MentorDto> getMentorsWithMentees() {
        List<User> mentors = userRepository.findAllActiveMentorsWithProfile();
        return mentors.stream()
                .map(mentor -> {
                    MentorDto dto = userService.mapToMentorDto(mentor);
                    List<UUID> menteeIds = mappingRepository.findMenteeIdsByMentorId(mentor.getId());
                    dto.setAssignedMentees(menteeIds.stream()
                            .map(UUID::toString)
                            .collect(Collectors.toList()));
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Transactional
    public MentorMappingDto createMapping(CreateMappingRequest request) {
        // Validate program exists
        MentorshipProgram program = programRepository.findById(request.getProgramId())
                .orElseThrow(() -> new ResourceNotFoundException("Program", "id", request.getProgramId()));

        // Validate mentor exists and is a mentor
        User mentor = userRepository.findById(request.getMentorId())
                .orElseThrow(() -> new ResourceNotFoundException("Mentor", "id", request.getMentorId()));
        if (mentor.getRole() != UserRole.MENTOR) {
            throw new BadRequestException("User is not a mentor");
        }

        // Validate mentee exists and is a mentee
        User mentee = userRepository.findById(request.getMenteeId())
                .orElseThrow(() -> new ResourceNotFoundException("Mentee", "id", request.getMenteeId()));
        if (mentee.getRole() != UserRole.MENTEE) {
            throw new BadRequestException("User is not a mentee");
        }

        // Check for duplicate mapping in same program
        if (mappingRepository.existsByProgramIdAndMenteeId(request.getProgramId(), request.getMenteeId())) {
            throw new DuplicateResourceException("Mentee is already assigned in this program");
        }

        // Get current user who is creating the mapping
        SecurityUser currentUser = securityService.getCurrentUser();
        User assignedBy = currentUser != null ? 
                userRepository.findById(currentUser.getId()).orElse(null) : null;

        MentorMenteeMapping mapping = MentorMenteeMapping.builder()
                .program(program)
                .mentor(mentor)
                .mentee(mentee)
                .assignedBy(assignedBy)
                .assignedAt(LocalDateTime.now())
                .isActive(true)
                .build();

        mapping = mappingRepository.save(mapping);
        log.info("Created mentor-mentee mapping: mentor={}, mentee={}, program={}", 
                mentor.getId(), mentee.getId(), program.getId());

        // TODO: Emit notification event for mentor and mentee assignment

        return mapToDto(mapping);
    }

    @Transactional
    public MentorMappingDto updateMapping(UUID id, UpdateMappingRequest request) {
        MentorMenteeMapping mapping = mappingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mapping", "id", id));

        if (request.getMentorId() != null) {
            User newMentor = userRepository.findById(request.getMentorId())
                    .orElseThrow(() -> new ResourceNotFoundException("Mentor", "id", request.getMentorId()));
            if (newMentor.getRole() != UserRole.MENTOR) {
                throw new BadRequestException("User is not a mentor");
            }
            mapping.setMentor(newMentor);
            log.info("Changed mentor for mapping {}: new mentor={}", id, request.getMentorId());
        }

        if (request.getIsActive() != null) {
            mapping.setActive(request.getIsActive());
        }

        mapping = mappingRepository.save(mapping);
        return mapToDto(mapping);
    }

    @Transactional
    public void deleteMapping(UUID id) {
        if (!mappingRepository.existsById(id)) {
            throw new ResourceNotFoundException("Mapping", "id", id);
        }
        mappingRepository.deleteById(id);
        log.info("Deleted mentor-mentee mapping: {}", id);
    }

    @Transactional
    public void deactivateMapping(UUID id) {
        MentorMenteeMapping mapping = mappingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mapping", "id", id));
        mapping.setActive(false);
        mappingRepository.save(mapping);
        log.info("Deactivated mentor-mentee mapping: {}", id);
    }

    // ========== Utility Methods ==========

    @Transactional(readOnly = true)
    public boolean isMentorOfMentee(UUID mentorId, UUID menteeId) {
        return mappingRepository.existsByMentorIdAndMenteeIdAndIsActiveTrue(mentorId, menteeId);
    }

    @Transactional(readOnly = true)
    public long countMenteesByMentor(UUID mentorId) {
        return mappingRepository.countActiveMenteesByMentorId(mentorId);
    }

    // ========== Mapping Methods ==========

    private MentorMappingDto mapToDto(MentorMenteeMapping mapping) {
        return MentorMappingDto.builder()
                .id(mapping.getId().toString())
                .programId(mapping.getProgram().getId().toString())
                .mentorId(mapping.getMentor().getId().toString())
                .menteeId(mapping.getMentee().getId().toString())
                .assignedAt(mapping.getAssignedAt().toLocalDate().format(ISO_FORMATTER))
                .assignedBy(mapping.getAssignedBy() != null ? mapping.getAssignedBy().getId().toString() : null)
                .programName(mapping.getProgram().getName())
                .mentorName(mapping.getMentor().getName())
                .menteeName(mapping.getMentee().getName())
                .isActive(mapping.isActive())
                .build();
    }
}
