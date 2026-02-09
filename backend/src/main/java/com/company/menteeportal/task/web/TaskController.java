package com.company.menteeportal.task.web;

import com.company.menteeportal.common.dto.ApiResponse;
import com.company.menteeportal.common.dto.PagedResponse;
import com.company.menteeportal.common.enums.TaskStatus;
import com.company.menteeportal.task.dto.*;
import com.company.menteeportal.task.service.TaskService;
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
@RequestMapping
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    // ========== Task CRUD ==========

    @GetMapping("/tasks/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<TaskDto>> getTaskById(@PathVariable UUID id) {
        TaskDto task = taskService.getTaskById(id);
        return ResponseEntity.ok(ApiResponse.success(task));
    }

    @PostMapping("/tasks")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'MENTOR')")
    public ResponseEntity<ApiResponse<TaskDto>> createTask(@Valid @RequestBody CreateTaskRequest request) {
        TaskDto task = taskService.createTask(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Task created successfully", task));
    }

    @PutMapping("/tasks/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'MENTOR')")
    public ResponseEntity<ApiResponse<TaskDto>> updateTask(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateTaskRequest request
    ) {
        TaskDto task = taskService.updateTask(id, request);
        return ResponseEntity.ok(ApiResponse.success("Task updated successfully", task));
    }

    @PatchMapping("/tasks/{id}/status")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<TaskDto>> updateTaskStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateTaskStatusRequest request
    ) {
        TaskDto task = taskService.updateTaskStatus(id, request);
        return ResponseEntity.ok(ApiResponse.success("Task status updated successfully", task));
    }

    @DeleteMapping("/tasks/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'MENTOR')")
    public ResponseEntity<ApiResponse<Void>> deleteTask(@PathVariable UUID id) {
        taskService.deleteTask(id);
        return ResponseEntity.ok(ApiResponse.success("Task deleted successfully"));
    }

    // ========== Mentee Tasks ==========

    @GetMapping("/mentees/{menteeId}/tasks")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'MENTOR') or @userSecurityService.isCurrentUser(#menteeId)")
    public ResponseEntity<ApiResponse<List<TaskDto>>> getTasksByMentee(
            @PathVariable UUID menteeId,
            @RequestParam(required = false) TaskStatus status
    ) {
        List<TaskDto> tasks;
        if (status != null) {
            tasks = taskService.getTasksByMenteeAndStatus(menteeId, status);
        } else {
            tasks = taskService.getTasksByMentee(menteeId);
        }
        return ResponseEntity.ok(ApiResponse.success(tasks));
    }

    @GetMapping("/mentees/{menteeId}/tasks/paged")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'MENTOR') or @userSecurityService.isCurrentUser(#menteeId)")
    public ResponseEntity<ApiResponse<PagedResponse<TaskDto>>> getTasksByMenteePaged(
            @PathVariable UUID menteeId,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        PagedResponse<TaskDto> tasks = taskService.getTasksByMenteePaged(menteeId, pageable);
        return ResponseEntity.ok(ApiResponse.success(tasks));
    }

    @GetMapping("/mentees/{menteeId}/tasks/overdue")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'MENTOR') or @userSecurityService.isCurrentUser(#menteeId)")
    public ResponseEntity<ApiResponse<List<TaskDto>>> getOverdueTasks(@PathVariable UUID menteeId) {
        List<TaskDto> tasks = taskService.getOverdueTasks(menteeId);
        return ResponseEntity.ok(ApiResponse.success(tasks));
    }

    @GetMapping("/mentees/{menteeId}/tasks/upcoming")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'MENTOR') or @userSecurityService.isCurrentUser(#menteeId)")
    public ResponseEntity<ApiResponse<List<TaskDto>>> getUpcomingTasks(
            @PathVariable UUID menteeId,
            @RequestParam(defaultValue = "7") int days
    ) {
        List<TaskDto> tasks = taskService.getUpcomingTasks(menteeId, days);
        return ResponseEntity.ok(ApiResponse.success(tasks));
    }

    @GetMapping("/mentees/{menteeId}/tasks/stats")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'MENTOR') or @userSecurityService.isCurrentUser(#menteeId)")
    public ResponseEntity<ApiResponse<TaskStatsDto>> getTaskStats(@PathVariable UUID menteeId) {
        TaskStatsDto stats = taskService.getTaskStats(menteeId);
        return ResponseEntity.ok(ApiResponse.success(stats));
    }

    // ========== Mentor Tasks ==========

    @GetMapping("/mentors/{mentorId}/tasks")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN') or @userSecurityService.isCurrentUser(#mentorId)")
    public ResponseEntity<ApiResponse<List<TaskDto>>> getTasksCreatedByMentor(@PathVariable UUID mentorId) {
        List<TaskDto> tasks = taskService.getTasksCreatedByMentor(mentorId);
        return ResponseEntity.ok(ApiResponse.success(tasks));
    }
}
