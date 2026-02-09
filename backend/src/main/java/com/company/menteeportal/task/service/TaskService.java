package com.company.menteeportal.task.service;

import com.company.menteeportal.common.dto.PagedResponse;
import com.company.menteeportal.common.enums.TaskStatus;
import com.company.menteeportal.common.enums.UserRole;
import com.company.menteeportal.common.exception.BadRequestException;
import com.company.menteeportal.common.exception.ForbiddenException;
import com.company.menteeportal.common.exception.ResourceNotFoundException;
import com.company.menteeportal.config.SecurityUser;
import com.company.menteeportal.task.dto.*;
import com.company.menteeportal.task.entity.Task;
import com.company.menteeportal.task.repository.TaskRepository;
import com.company.menteeportal.user.entity.User;
import com.company.menteeportal.user.repository.UserRepository;
import com.company.menteeportal.user.service.UserSecurityService;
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
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final UserSecurityService securityService;

    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;

    @Transactional(readOnly = true)
    public TaskDto getTaskById(UUID id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", id));
        return mapToDto(task);
    }

    @Transactional(readOnly = true)
    public List<TaskDto> getTasksByMentee(UUID menteeId) {
        return taskRepository.findByAssignedToIdWithDetails(menteeId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PagedResponse<TaskDto> getTasksByMenteePaged(UUID menteeId, Pageable pageable) {
        Page<Task> tasksPage = taskRepository.findByAssignedToId(menteeId, pageable);
        List<TaskDto> taskDtos = tasksPage.getContent().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
        return PagedResponse.from(tasksPage, taskDtos);
    }

    @Transactional(readOnly = true)
    public List<TaskDto> getTasksByMenteeAndStatus(UUID menteeId, TaskStatus status) {
        return taskRepository.findByAssignedToIdAndStatus(menteeId, status).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TaskDto> getTasksCreatedByMentor(UUID mentorId) {
        return taskRepository.findByCreatedById(mentorId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TaskDto> getOverdueTasks(UUID menteeId) {
        return taskRepository.findOverdueTasks(menteeId, LocalDate.now()).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TaskDto> getUpcomingTasks(UUID menteeId, int days) {
        LocalDate today = LocalDate.now();
        LocalDate endDate = today.plusDays(days);
        return taskRepository.findUpcomingTasks(menteeId, today, endDate).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public TaskDto createTask(CreateTaskRequest request) {
        SecurityUser currentUser = securityService.getCurrentUser();
        if (currentUser == null) {
            throw new ForbiddenException("Not authenticated");
        }

        // Only mentors and admins can create tasks
        if (currentUser.getRole() != UserRole.MENTOR && 
            currentUser.getRole() != UserRole.ADMIN && 
            currentUser.getRole() != UserRole.SUPER_ADMIN) {
            throw new ForbiddenException("Only mentors and admins can create tasks");
        }

        User assignedTo = userRepository.findById(request.getAssignedTo())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", request.getAssignedTo()));

        if (assignedTo.getRole() != UserRole.MENTEE) {
            throw new BadRequestException("Tasks can only be assigned to mentees");
        }

        User createdBy = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", currentUser.getId()));

        Task task = Task.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .status(TaskStatus.PENDING)
                .priority(request.getPriority() != null ? request.getPriority() : com.company.menteeportal.common.enums.TaskPriority.MEDIUM)
                .dueDate(request.getDueDate())
                .progress(0)
                .assignedTo(assignedTo)
                .createdBy(createdBy)
                .category(request.getCategory())
                .estimatedHours(request.getEstimatedHours())
                .learningJourneyId(request.getLearningJourneyId())
                .build();

        task = taskRepository.save(task);
        log.info("Created task {} for mentee {}", task.getId(), assignedTo.getId());

        return mapToDto(task);
    }

    @Transactional
    public TaskDto updateTask(UUID id, UpdateTaskRequest request) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", id));

        // Check permissions - mentor who created or admin
        SecurityUser currentUser = securityService.getCurrentUser();
        if (currentUser == null) {
            throw new ForbiddenException("Not authenticated");
        }

        boolean isCreator = task.getCreatedBy().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole() == UserRole.ADMIN || currentUser.getRole() == UserRole.SUPER_ADMIN;

        if (!isCreator && !isAdmin) {
            throw new ForbiddenException("You don't have permission to update this task");
        }

        if (request.getTitle() != null) {
            task.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            task.setDescription(request.getDescription());
        }
        if (request.getStatus() != null) {
            task.setStatus(request.getStatus());
        }
        if (request.getPriority() != null) {
            task.setPriority(request.getPriority());
        }
        if (request.getDueDate() != null) {
            task.setDueDate(request.getDueDate());
        }
        if (request.getProgress() != null) {
            task.setProgress(request.getProgress());
        }
        if (request.getCategory() != null) {
            task.setCategory(request.getCategory());
        }
        if (request.getEstimatedHours() != null) {
            task.setEstimatedHours(request.getEstimatedHours());
        }

        task = taskRepository.save(task);
        log.info("Updated task {}", id);

        return mapToDto(task);
    }

    @Transactional
    public TaskDto updateTaskStatus(UUID id, UpdateTaskStatusRequest request) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", id));

        // Check permissions - assigned mentee, creator mentor, or admin
        SecurityUser currentUser = securityService.getCurrentUser();
        if (currentUser == null) {
            throw new ForbiddenException("Not authenticated");
        }

        boolean isAssignee = task.getAssignedTo().getId().equals(currentUser.getId());
        boolean isCreator = task.getCreatedBy().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole() == UserRole.ADMIN || currentUser.getRole() == UserRole.SUPER_ADMIN;

        if (!isAssignee && !isCreator && !isAdmin) {
            throw new ForbiddenException("You don't have permission to update this task status");
        }

        task.setStatus(request.getStatus());

        // Auto-set progress based on status
        if (request.getProgress() != null) {
            task.setProgress(request.getProgress());
        } else if (request.getStatus() == TaskStatus.COMPLETED) {
            task.setProgress(100);
        } else if (request.getStatus() == TaskStatus.IN_PROGRESS && task.getProgress() == 0) {
            task.setProgress(10);
        }

        task = taskRepository.save(task);
        log.info("Updated task {} status to {}", id, request.getStatus());

        return mapToDto(task);
    }

    @Transactional
    public void deleteTask(UUID id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", id));

        // Check permissions
        SecurityUser currentUser = securityService.getCurrentUser();
        if (currentUser == null) {
            throw new ForbiddenException("Not authenticated");
        }

        boolean isCreator = task.getCreatedBy().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole() == UserRole.ADMIN || currentUser.getRole() == UserRole.SUPER_ADMIN;

        if (!isCreator && !isAdmin) {
            throw new ForbiddenException("You don't have permission to delete this task");
        }

        taskRepository.delete(task);
        log.info("Deleted task {}", id);
    }

    // ========== Statistics ==========

    @Transactional(readOnly = true)
    public TaskStatsDto getTaskStats(UUID menteeId) {
        long total = taskRepository.countByAssignedToId(menteeId);
        long completed = taskRepository.countByAssignedToIdAndStatus(menteeId, TaskStatus.COMPLETED);
        long inProgress = taskRepository.countByAssignedToIdAndStatus(menteeId, TaskStatus.IN_PROGRESS);
        long pending = taskRepository.countByAssignedToIdAndStatus(menteeId, TaskStatus.PENDING);
        long blocked = taskRepository.countByAssignedToIdAndStatus(menteeId, TaskStatus.BLOCKED);

        return TaskStatsDto.builder()
                .total(total)
                .completed(completed)
                .inProgress(inProgress)
                .pending(pending)
                .blocked(blocked)
                .completionRate(total > 0 ? (double) completed / total * 100 : 0)
                .build();
    }

    // ========== Mapping Methods ==========

    private TaskDto mapToDto(Task task) {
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
                .createdAt(task.getCreatedAt() != null ? task.getCreatedAt().toLocalDate().format(ISO_FORMATTER) : null)
                .category(task.getCategory())
                .estimatedHours(task.getEstimatedHours())
                .assignedToName(task.getAssignedTo().getName())
                .createdByName(task.getCreatedBy().getName())
                .build();
    }
}
