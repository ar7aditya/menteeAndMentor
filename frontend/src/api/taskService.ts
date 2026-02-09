import apiClient, { ApiResponse } from './apiClient';
import { Task, TaskStatus, TaskPriority } from '../types';

// Backend DTO types
interface TaskDto {
  id: string;
  title: string;
  description: string;
  status: string;
  priority: string;
  dueDate: string;
  progress: number;
  assignedTo: string;
  createdBy: string;
  createdAt: string;
  category: string;
  estimatedHours: number;
  assignedToName?: string;
  createdByName?: string;
}

interface TaskStatsDto {
  total: number;
  completed: number;
  inProgress: number;
  pending: number;
  blocked: number;
  completionRate: number;
}

// Map backend status to frontend enum
const mapTaskStatus = (status: string): TaskStatus => {
  const statusMap: Record<string, TaskStatus> = {
    pending: TaskStatus.Pending,
    'in progress': TaskStatus.InProgress,
    in_progress: TaskStatus.InProgress,
    completed: TaskStatus.Completed,
    blocked: TaskStatus.Blocked,
  };
  return statusMap[status.toLowerCase()] || TaskStatus.Pending;
};

// Map backend priority to frontend enum
const mapTaskPriority = (priority: string): TaskPriority => {
  const priorityMap: Record<string, TaskPriority> = {
    low: TaskPriority.Low,
    medium: TaskPriority.Medium,
    high: TaskPriority.High,
    critical: TaskPriority.Critical,
  };
  return priorityMap[priority.toLowerCase()] || TaskPriority.Medium;
};

// Map TaskDto to Task
const mapTask = (dto: TaskDto): Task => ({
  id: dto.id,
  title: dto.title,
  description: dto.description,
  status: mapTaskStatus(dto.status),
  priority: mapTaskPriority(dto.priority),
  dueDate: dto.dueDate,
  progress: dto.progress,
  assignedTo: dto.assignedTo,
  createdBy: dto.createdBy,
  createdAt: dto.createdAt,
  category: dto.category,
  estimatedHours: dto.estimatedHours,
});

export interface TaskStats {
  total: number;
  completed: number;
  inProgress: number;
  pending: number;
  blocked: number;
  completionRate: number;
}

export const taskService = {
  // ========== Tasks ==========

  async getTaskById(id: string): Promise<Task> {
    const response = await apiClient.get<ApiResponse<TaskDto>>(`/tasks/${id}`);
    return mapTask(response.data.data);
  },

  async getTasksByMentee(menteeId: string): Promise<Task[]> {
    const response = await apiClient.get<ApiResponse<TaskDto[]>>(`/mentees/${menteeId}/tasks`);
    return response.data.data.map(mapTask);
  },

  async getTasksByMenteeAndStatus(menteeId: string, status: TaskStatus): Promise<Task[]> {
    const statusMap: Record<TaskStatus, string> = {
      [TaskStatus.Pending]: 'PENDING',
      [TaskStatus.InProgress]: 'IN_PROGRESS',
      [TaskStatus.Completed]: 'COMPLETED',
      [TaskStatus.Blocked]: 'BLOCKED',
    };
    const response = await apiClient.get<ApiResponse<TaskDto[]>>(
      `/mentees/${menteeId}/tasks?status=${statusMap[status]}`
    );
    return response.data.data.map(mapTask);
  },

  async getTasksCreatedByMentor(mentorId: string): Promise<Task[]> {
    const response = await apiClient.get<ApiResponse<TaskDto[]>>(`/mentors/${mentorId}/tasks`);
    return response.data.data.map(mapTask);
  },

  async getOverdueTasks(menteeId: string): Promise<Task[]> {
    const response = await apiClient.get<ApiResponse<TaskDto[]>>(`/mentees/${menteeId}/tasks/overdue`);
    return response.data.data.map(mapTask);
  },

  async getUpcomingTasks(menteeId: string, days: number = 7): Promise<Task[]> {
    const response = await apiClient.get<ApiResponse<TaskDto[]>>(
      `/mentees/${menteeId}/tasks/upcoming?days=${days}`
    );
    return response.data.data.map(mapTask);
  },

  async getTaskStats(menteeId: string): Promise<TaskStats> {
    const response = await apiClient.get<ApiResponse<TaskStatsDto>>(`/mentees/${menteeId}/tasks/stats`);
    return response.data.data;
  },

  async createTask(data: {
    title: string;
    description?: string;
    assignedTo: string;
    dueDate?: string;
    priority?: TaskPriority;
    category?: string;
    estimatedHours?: number;
    learningJourneyId?: string;
  }): Promise<Task> {
    const priorityMap: Record<TaskPriority, string> = {
      [TaskPriority.Low]: 'LOW',
      [TaskPriority.Medium]: 'MEDIUM',
      [TaskPriority.High]: 'HIGH',
      [TaskPriority.Critical]: 'CRITICAL',
    };

    const response = await apiClient.post<ApiResponse<TaskDto>>('/tasks', {
      ...data,
      priority: data.priority ? priorityMap[data.priority] : undefined,
    });
    return mapTask(response.data.data);
  },

  async updateTask(id: string, data: Partial<{
    title: string;
    description: string;
    status: TaskStatus;
    priority: TaskPriority;
    dueDate: string;
    progress: number;
    category: string;
    estimatedHours: number;
  }>): Promise<Task> {
    const statusMap: Record<TaskStatus, string> = {
      [TaskStatus.Pending]: 'PENDING',
      [TaskStatus.InProgress]: 'IN_PROGRESS',
      [TaskStatus.Completed]: 'COMPLETED',
      [TaskStatus.Blocked]: 'BLOCKED',
    };
    const priorityMap: Record<TaskPriority, string> = {
      [TaskPriority.Low]: 'LOW',
      [TaskPriority.Medium]: 'MEDIUM',
      [TaskPriority.High]: 'HIGH',
      [TaskPriority.Critical]: 'CRITICAL',
    };

    const payload: Record<string, unknown> = { ...data };
    if (data.status) payload.status = statusMap[data.status];
    if (data.priority) payload.priority = priorityMap[data.priority];

    const response = await apiClient.put<ApiResponse<TaskDto>>(`/tasks/${id}`, payload);
    return mapTask(response.data.data);
  },

  async updateTaskStatus(id: string, status: TaskStatus, progress?: number): Promise<Task> {
    const statusMap: Record<TaskStatus, string> = {
      [TaskStatus.Pending]: 'PENDING',
      [TaskStatus.InProgress]: 'IN_PROGRESS',
      [TaskStatus.Completed]: 'COMPLETED',
      [TaskStatus.Blocked]: 'BLOCKED',
    };

    const response = await apiClient.patch<ApiResponse<TaskDto>>(`/tasks/${id}/status`, {
      status: statusMap[status],
      progress,
    });
    return mapTask(response.data.data);
  },

  async deleteTask(id: string): Promise<void> {
    await apiClient.delete(`/tasks/${id}`);
  },
};

export default taskService;
