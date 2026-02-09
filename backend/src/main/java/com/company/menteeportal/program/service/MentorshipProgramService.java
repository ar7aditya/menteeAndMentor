package com.company.menteeportal.program.service;

import com.company.menteeportal.common.dto.PagedResponse;
import com.company.menteeportal.common.exception.BadRequestException;
import com.company.menteeportal.common.exception.DuplicateResourceException;
import com.company.menteeportal.common.exception.ResourceNotFoundException;
import com.company.menteeportal.program.dto.CreateProgramRequest;
import com.company.menteeportal.program.dto.MentorshipProgramDto;
import com.company.menteeportal.program.dto.UpdateProgramRequest;
import com.company.menteeportal.program.entity.MentorshipProgram;
import com.company.menteeportal.program.repository.MentorshipProgramRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
public class MentorshipProgramService {

    private final MentorshipProgramRepository programRepository;
    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;

    @Transactional(readOnly = true)
    public MentorshipProgramDto getProgramById(UUID id) {
        MentorshipProgram program = programRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("MentorshipProgram", "id", id));
        return mapToDto(program);
    }

    @Transactional(readOnly = true)
    public List<MentorshipProgramDto> getAllPrograms() {
        return programRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PagedResponse<MentorshipProgramDto> getAllPrograms(Pageable pageable) {
        Page<MentorshipProgram> programsPage = programRepository.findAll(pageable);
        List<MentorshipProgramDto> programDtos = programsPage.getContent().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
        return PagedResponse.from(programsPage, programDtos);
    }

    @Transactional(readOnly = true)
    public List<MentorshipProgramDto> getActivePrograms() {
        return programRepository.findByIsActiveTrue().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<MentorshipProgramDto> getProgramsByYear(Integer year) {
        return programRepository.findByYear(year).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<MentorshipProgramDto> getCurrentlyActivePrograms() {
        return programRepository.findCurrentlyActivePrograms(LocalDate.now()).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public MentorshipProgramDto createProgram(CreateProgramRequest request) {
        // Validate dates
        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new BadRequestException("End date must be after start date");
        }

        // Check for duplicate
        if (programRepository.existsByNameAndYear(request.getName(), request.getYear())) {
            throw new DuplicateResourceException("Program with same name and year already exists");
        }

        MentorshipProgram program = MentorshipProgram.builder()
                .name(request.getName())
                .year(request.getYear())
                .description(request.getDescription())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .build();

        program = programRepository.save(program);
        log.info("Created mentorship program with id: {}", program.getId());

        return mapToDto(program);
    }

    @Transactional
    public MentorshipProgramDto updateProgram(UUID id, UpdateProgramRequest request) {
        MentorshipProgram program = programRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("MentorshipProgram", "id", id));

        if (request.getName() != null) {
            program.setName(request.getName());
        }
        if (request.getYear() != null) {
            program.setYear(request.getYear());
        }
        if (request.getDescription() != null) {
            program.setDescription(request.getDescription());
        }
        if (request.getStartDate() != null) {
            program.setStartDate(request.getStartDate());
        }
        if (request.getEndDate() != null) {
            program.setEndDate(request.getEndDate());
        }
        if (request.getIsActive() != null) {
            program.setActive(request.getIsActive());
        }

        // Validate dates after update
        if (program.getEndDate().isBefore(program.getStartDate())) {
            throw new BadRequestException("End date must be after start date");
        }

        program = programRepository.save(program);
        log.info("Updated mentorship program with id: {}", id);

        return mapToDto(program);
    }

    @Transactional
    public void deleteProgram(UUID id) {
        if (!programRepository.existsById(id)) {
            throw new ResourceNotFoundException("MentorshipProgram", "id", id);
        }
        programRepository.deleteById(id);
        log.info("Deleted mentorship program with id: {}", id);
    }

    @Transactional
    public void activateProgram(UUID id) {
        MentorshipProgram program = programRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("MentorshipProgram", "id", id));
        program.setActive(true);
        programRepository.save(program);
        log.info("Activated mentorship program with id: {}", id);
    }

    @Transactional
    public void deactivateProgram(UUID id) {
        MentorshipProgram program = programRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("MentorshipProgram", "id", id));
        program.setActive(false);
        programRepository.save(program);
        log.info("Deactivated mentorship program with id: {}", id);
    }

    public long countActivePrograms() {
        return programRepository.countActivePrograms();
    }

    // ========== Mapping Methods ==========

    public MentorshipProgramDto mapToDto(MentorshipProgram program) {
        return MentorshipProgramDto.builder()
                .id(program.getId().toString())
                .name(program.getName())
                .year(program.getYear())
                .description(program.getDescription())
                .startDate(program.getStartDate().format(ISO_FORMATTER))
                .endDate(program.getEndDate().format(ISO_FORMATTER))
                .isActive(program.isActive())
                .createdAt(program.getCreatedAt() != null ? 
                        program.getCreatedAt().toLocalDate().format(ISO_FORMATTER) : null)
                .build();
    }
}
