import apiClient, { ApiResponse } from './apiClient';
import { MentorshipProgram, MentorMapping } from '../types';

// Backend DTO types
interface ProgramDto {
  id: string;
  name: string;
  year: number;
  description: string;
  startDate: string;
  endDate: string;
  isActive: boolean;
  menteeCount?: number;
  mentorCount?: number;
}

interface MappingDto {
  id: string;
  programId: string;
  programName: string;
  mentorId: string;
  mentorName: string;
  menteeId: string;
  menteeName: string;
  assignedBy: string;
  assignedByName: string;
  assignedAt: string;
  isActive: boolean;
}

// Map ProgramDto to MentorshipProgram
const mapProgram = (dto: ProgramDto): MentorshipProgram => ({
  id: dto.id,
  name: dto.name,
  year: dto.year,
  description: dto.description,
  startDate: dto.startDate,
  endDate: dto.endDate,
  isActive: dto.isActive,
  createdAt: new Date().toISOString(), // Backend doesn't return createdAt
});

// Map MappingDto to MentorMapping
const mapMapping = (dto: MappingDto): MentorMapping => ({
  id: dto.id,
  programId: dto.programId,
  mentorId: dto.mentorId,
  menteeId: dto.menteeId,
  assignedBy: dto.assignedBy,
  assignedAt: dto.assignedAt,
});

export const programService = {
  // ========== Programs ==========

  async getAllPrograms(): Promise<MentorshipProgram[]> {
    const response = await apiClient.get<ApiResponse<ProgramDto[]>>('/programs');
    return response.data.data.map(mapProgram);
  },

  async getActivePrograms(): Promise<MentorshipProgram[]> {
    const response = await apiClient.get<ApiResponse<ProgramDto[]>>('/programs/active');
    return response.data.data.map(mapProgram);
  },

  async getProgramById(id: string): Promise<MentorshipProgram> {
    const response = await apiClient.get<ApiResponse<ProgramDto>>(`/programs/${id}`);
    return mapProgram(response.data.data);
  },

  async createProgram(data: {
    name: string;
    year: number;
    description: string;
    startDate: string;
    endDate: string;
    isActive?: boolean;
  }): Promise<MentorshipProgram> {
    const response = await apiClient.post<ApiResponse<ProgramDto>>('/programs', data);
    return mapProgram(response.data.data);
  },

  async updateProgram(id: string, data: Partial<{
    name: string;
    description: string;
    startDate: string;
    endDate: string;
    isActive: boolean;
  }>): Promise<MentorshipProgram> {
    const response = await apiClient.put<ApiResponse<ProgramDto>>(`/programs/${id}`, data);
    return mapProgram(response.data.data);
  },

  async deleteProgram(id: string): Promise<void> {
    await apiClient.delete(`/programs/${id}`);
  },

  // ========== Mentor-Mentee Mappings ==========

  async getMappingsByProgram(programId: string): Promise<MentorMapping[]> {
    const response = await apiClient.get<ApiResponse<MappingDto[]>>(`/programs/${programId}/mappings`);
    return response.data.data.map(mapMapping);
  },

  async getMappingsByMentor(mentorId: string): Promise<MentorMapping[]> {
    const response = await apiClient.get<ApiResponse<MappingDto[]>>(`/mentors/${mentorId}/mappings`);
    return response.data.data.map(mapMapping);
  },

  async getMappingsByMentee(menteeId: string): Promise<MentorMapping[]> {
    const response = await apiClient.get<ApiResponse<MappingDto[]>>(`/mentees/${menteeId}/mappings`);
    return response.data.data.map(mapMapping);
  },

  async createMapping(data: {
    programId: string;
    mentorId: string;
    menteeId: string;
  }): Promise<MentorMapping> {
    const response = await apiClient.post<ApiResponse<MappingDto>>(`/programs/${data.programId}/mappings`, {
      mentorId: data.mentorId,
      menteeId: data.menteeId,
    });
    return mapMapping(response.data.data);
  },

  async updateMapping(id: string, data: {
    mentorId?: string;
    isActive?: boolean;
  }): Promise<MentorMapping> {
    const response = await apiClient.put<ApiResponse<MappingDto>>(`/mappings/${id}`, data);
    return mapMapping(response.data.data);
  },

  async deactivateMapping(id: string): Promise<void> {
    await apiClient.patch(`/mappings/${id}/deactivate`);
  },
};

export default programService;
