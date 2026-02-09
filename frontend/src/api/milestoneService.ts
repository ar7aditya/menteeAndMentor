import apiClient, { ApiResponse } from './apiClient';
import { Milestone, TaskStatus } from '../types';

// Backend DTO types
interface MilestoneDto {
  id: string;
  name: string;
  date: string;
  achievedDate?: string;
  status: string;
  description: string;
  weekNumber: number;
  isKeystoneEvent: boolean;
  programId?: string;
  learningJourneyId?: string;
  displayOrder: number;
}

// Map backend status to frontend enum
const mapStatus = (status: string): TaskStatus => {
  const statusMap: Record<string, TaskStatus> = {
    pending: TaskStatus.Pending,
    'in progress': TaskStatus.InProgress,
    in_progress: TaskStatus.InProgress,
    completed: TaskStatus.Completed,
    blocked: TaskStatus.Blocked,
  };
  return statusMap[status.toLowerCase()] || TaskStatus.Pending;
};

// Map MilestoneDto to Milestone
const mapMilestone = (dto: MilestoneDto): Milestone => ({
  id: dto.id,
  name: dto.name,
  date: dto.date,
  status: mapStatus(dto.status),
  description: dto.description,
  weekNumber: dto.weekNumber,
  isKeystoneEvent: dto.isKeystoneEvent,
});

export const milestoneService = {
  async getMilestoneById(id: string): Promise<Milestone> {
    const response = await apiClient.get<ApiResponse<MilestoneDto>>(`/milestones/${id}`);
    return mapMilestone(response.data.data);
  },

  async getMilestonesByProgram(programId: string): Promise<Milestone[]> {
    const response = await apiClient.get<ApiResponse<MilestoneDto[]>>(`/programs/${programId}/milestones`);
    return response.data.data.map(mapMilestone);
  },

  async getKeystoneMilestones(programId: string): Promise<Milestone[]> {
    const response = await apiClient.get<ApiResponse<MilestoneDto[]>>(`/programs/${programId}/milestones/keystone`);
    return response.data.data.map(mapMilestone);
  },

  async getMilestonesByLearningJourney(journeyId: string): Promise<Milestone[]> {
    const response = await apiClient.get<ApiResponse<MilestoneDto[]>>(`/learning-journeys/${journeyId}/milestones`);
    return response.data.data.map(mapMilestone);
  },

  async createMilestone(data: {
    name: string;
    targetDate?: string;
    description?: string;
    weekNumber?: number;
    isKeystoneEvent?: boolean;
    programId?: string;
    learningJourneyId?: string;
    displayOrder?: number;
  }): Promise<Milestone> {
    const response = await apiClient.post<ApiResponse<MilestoneDto>>('/milestones', data);
    return mapMilestone(response.data.data);
  },

  async updateMilestone(id: string, data: Partial<{
    name: string;
    targetDate: string;
    achievedDate: string;
    status: TaskStatus;
    description: string;
    weekNumber: number;
    isKeystoneEvent: boolean;
    displayOrder: number;
  }>): Promise<Milestone> {
    const statusMap: Record<TaskStatus, string> = {
      [TaskStatus.Pending]: 'PENDING',
      [TaskStatus.InProgress]: 'IN_PROGRESS',
      [TaskStatus.Completed]: 'COMPLETED',
      [TaskStatus.Blocked]: 'BLOCKED',
    };

    const payload: Record<string, unknown> = { ...data };
    if (data.status) payload.status = statusMap[data.status];

    const response = await apiClient.put<ApiResponse<MilestoneDto>>(`/milestones/${id}`, payload);
    return mapMilestone(response.data.data);
  },

  async markMilestoneCompleted(id: string): Promise<Milestone> {
    const response = await apiClient.patch<ApiResponse<MilestoneDto>>(`/milestones/${id}/complete`);
    return mapMilestone(response.data.data);
  },

  async deleteMilestone(id: string): Promise<void> {
    await apiClient.delete(`/milestones/${id}`);
  },
};

export default milestoneService;
