package com.company.menteeportal.program.web;

import com.company.menteeportal.common.dto.ApiResponse;
import com.company.menteeportal.common.dto.PagedResponse;
import com.company.menteeportal.program.dto.CreateProgramRequest;
import com.company.menteeportal.program.dto.MentorshipProgramDto;
import com.company.menteeportal.program.dto.UpdateProgramRequest;
import com.company.menteeportal.program.service.MentorshipProgramService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/programs")
@RequiredArgsConstructor
public class MentorshipProgramController {

    private final MentorshipProgramService programService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<MentorshipProgramDto>>> getAllPrograms(
            @RequestParam(required = false) Boolean activeOnly
    ) {
        List<MentorshipProgramDto> programs;
        if (Boolean.TRUE.equals(activeOnly)) {
            programs = programService.getActivePrograms();
        } else {
            programs = programService.getAllPrograms();
        }
        return ResponseEntity.ok(ApiResponse.success(programs));
    }

    @GetMapping("/paged")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<PagedResponse<MentorshipProgramDto>>> getAllProgramsPaged(
            @PageableDefault(size = 20, sort = "startDate", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        PagedResponse<MentorshipProgramDto> programs = programService.getAllPrograms(pageable);
        return ResponseEntity.ok(ApiResponse.success(programs));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MentorshipProgramDto>> getProgramById(@PathVariable UUID id) {
        MentorshipProgramDto program = programService.getProgramById(id);
        return ResponseEntity.ok(ApiResponse.success(program));
    }

    @GetMapping("/year/{year}")
    public ResponseEntity<ApiResponse<List<MentorshipProgramDto>>> getProgramsByYear(@PathVariable Integer year) {
        List<MentorshipProgramDto> programs = programService.getProgramsByYear(year);
        return ResponseEntity.ok(ApiResponse.success(programs));
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<MentorshipProgramDto>>> getActivePrograms() {
        List<MentorshipProgramDto> programs = programService.getActivePrograms();
        return ResponseEntity.ok(ApiResponse.success(programs));
    }

    @GetMapping("/current")
    public ResponseEntity<ApiResponse<List<MentorshipProgramDto>>> getCurrentlyActivePrograms() {
        List<MentorshipProgramDto> programs = programService.getCurrentlyActivePrograms();
        return ResponseEntity.ok(ApiResponse.success(programs));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<MentorshipProgramDto>> createProgram(
            @Valid @RequestBody CreateProgramRequest request
    ) {
        MentorshipProgramDto program = programService.createProgram(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Program created successfully", program));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<MentorshipProgramDto>> updateProgram(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateProgramRequest request
    ) {
        MentorshipProgramDto program = programService.updateProgram(id, request);
        return ResponseEntity.ok(ApiResponse.success("Program updated successfully", program));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteProgram(@PathVariable UUID id) {
        programService.deleteProgram(id);
        return ResponseEntity.ok(ApiResponse.success("Program deleted successfully"));
    }

    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<Void>> activateProgram(@PathVariable UUID id) {
        programService.activateProgram(id);
        return ResponseEntity.ok(ApiResponse.success("Program activated successfully"));
    }

    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deactivateProgram(@PathVariable UUID id) {
        programService.deactivateProgram(id);
        return ResponseEntity.ok(ApiResponse.success("Program deactivated successfully"));
    }
}
