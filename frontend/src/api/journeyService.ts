import apiClient, { ApiResponse } from './apiClient';
import { LearningJourney, Task, Milestone, TaskStatus, TaskPriority } from '../types';

// Backend DTO types
interface PhaseProgressDto {
  totalTasks?: number;
  completedTasks?: number;
  totalMilestones?: number;
  completedMilestones?: number;
  progressPercent: number;
  status: string;
}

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
  category: string;
}

interface MilestoneDto {
  id: string;
  name: string;
  date: string;
  status: string;
  description: string;
  weekNumber: number;
  isKeystoneEvent: boolean;
}

interface LearningJourneyDto {
  id: string;
  menteeId: string;
  menteeName: string;
  programId: string;
  programName: string;
  mentorId?: string;
  mentorName?: string;
  startDate: string;
  day30TargetDate: string;
  day60TargetDate: string;
  day90TargetDate: string;
  day30Progress: number;
  day60Progress: number;
  day90Progress: number;
  overallProgress: number;
  currentPhase: number;
  currentPhaseName: string;
  daysIntoJourney: number;
  daysRemaining: number;
  isCompleted: boolean;
  completedDate?: string;
  tasks?: TaskDto[];
  milestones?: MilestoneDto[];
  phase30?: PhaseProgressDto;
  phase60?: PhaseProgressDto;
  phase90?: PhaseProgressDto;
}

// Map helpers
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

const mapTaskPriority = (priority: string): TaskPriority => {
  const priorityMap: Record<string, TaskPriority> = {
    low: TaskPriority.Low,
    medium: TaskPriority.Medium,
    high: TaskPriority.High,
    critical: TaskPriority.Critical,
  };
  return priorityMap[priority.toLowerCase()] || TaskPriority.Medium;
};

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
  createdAt: new Date().toISOString(), // Backend may not return this in journey context
  category: dto.category,
});

const mapMilestone = (dto: MilestoneDto): Milestone => ({
  id: dto.id,
  name: dto.name,
  date: dto.date,
  status: mapTaskStatus(dto.status),
  description: dto.description,
  weekNumber: dto.weekNumber,
  isKeystoneEvent: dto.isKeystoneEvent,
});

const mapJourney = (dto: LearningJourneyDto): LearningJourney => ({
  id: dto.id,
  menteeId: dto.menteeId,
  startDate: dto.startDate,
  progress30Days: dto.day30Progress,
  progress60Days: dto.day60Progress,
  progress90Days: dto.day90Progress,
  version: 1,
  tasks: dto.tasks?.map(mapTask) || [],
  milestones: dto.milestones?.map(mapMilestone) || [],
});

export const journeyService = {
  async getJourneyById(id: string, includeTasks = false, includeMilestones = false): Promise<LearningJourney> {
    const params = new URLSearchParams();
    if (includeTasks) params.append('includeTasks', 'true');
    if (includeMilestones) params.append('includeMilestones', 'true');
    
    const response = await apiClient.get<ApiResponse<LearningJourneyDto>>(
      `/learning-journeys/${id}?${params.toString()}`
    );
    return mapJourney(response.data.data);
  },

  async getJourneyByMentee(menteeId: string, includeTasks = false, includeMilestones = false): Promise<LearningJourney> {
    const params = new URLSearchParams();
    if (includeTasks) params.append('includeTasks', 'true');
    if (includeMilestones) params.append('includeMilestones', 'true');
    
    const response = await apiClient.get<ApiResponse<LearningJourneyDto>>(
      `/mentees/${menteeId}/learning-journey?${params.toString()}`
    );
    return mapJourney(response.data.data);
  },

  async getJourneysByProgram(programId: string): Promise<LearningJourney[]> {
    const response = await apiClient.get<ApiResponse<LearningJourneyDto[]>>(
      `/programs/${programId}/learning-journeys`
    );
    return response.data.data.map(mapJourney);
  },

  async createJourney(data: {
    menteeId: string;
    programId: string;
    mappingId?: string;
    startDate?: string;
    notes?: string;
  }): Promise<LearningJourney> {
    const response = await apiClient.post<ApiResponse<LearningJourneyDto>>('/learning-journeys', data);
    return mapJourney(response.data.data);
  },

  async updateJourney(id: string, data: Partial<{
    day30Progress: number;
    day60Progress: number;
    day90Progress: number;
    currentPhase: number;
    isCompleted: boolean;
    notes: string;
  }>): Promise<LearningJourney> {
    const response = await apiClient.put<ApiResponse<LearningJourneyDto>>(`/learning-journeys/${id}`, data);
    return mapJourney(response.data.data);
  },

  async recalculateProgress(id: string): Promise<LearningJourney> {
    const response = await apiClient.post<ApiResponse<LearningJourneyDto>>(`/learning-journeys/${id}/recalculate`);
    return mapJourney(response.data.data);
  },

  async deleteJourney(id: string): Promise<void> {
    await apiClient.delete(`/learning-journeys/${id}`);
  },
};

export default journeyService;
