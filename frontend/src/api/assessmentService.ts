import apiClient, { ApiResponse } from './apiClient';

// Assessment types (not in frontend types yet)
export interface Assessment {
  id: string;
  menteeId: string;
  menteeName: string;
  evaluatorId: string;
  evaluatorName: string;
  learningJourneyId?: string;
  assessmentType: string;
  status: string;
  scheduledDate?: string;
  completedDate?: string;
  overallScore?: number;
  overallRating?: string;
  technicalCompetency?: number;
  communicationSkills?: number;
  problemSolving?: number;
  initiative?: number;
  teamwork?: number;
  adaptability?: number;
  accomplishments?: string;
  goalsMet?: string;
  areasOfStrength?: string;
  areasForDevelopment?: string;
  goalsForNextPeriod?: string;
  evaluatorComments?: string;
  menteeComments?: string;
  menteeAcknowledged: boolean;
  acknowledgedDate?: string;
  recommendation?: string;
  createdAt: string;
}

// Backend DTO types
interface AssessmentDto {
  id: string;
  menteeId: string;
  menteeName: string;
  evaluatorId: string;
  evaluatorName: string;
  learningJourneyId?: string;
  assessmentType: string;
  status: string;
  scheduledDate?: string;
  completedDate?: string;
  overallScore?: number;
  overallRating?: string;
  technicalCompetency?: number;
  communicationSkills?: number;
  problemSolving?: number;
  initiative?: number;
  teamwork?: number;
  adaptability?: number;
  accomplishments?: string;
  goalsMet?: string;
  areasOfStrength?: string;
  areasForDevelopment?: string;
  goalsForNextPeriod?: string;
  evaluatorComments?: string;
  menteeComments?: string;
  menteeAcknowledged: boolean;
  acknowledgedDate?: string;
  recommendation?: string;
  createdAt: string;
}

const mapAssessment = (dto: AssessmentDto): Assessment => ({ ...dto });

export const assessmentService = {
  async getAssessmentById(id: string): Promise<Assessment> {
    const response = await apiClient.get<ApiResponse<AssessmentDto>>(`/assessments/${id}`);
    return mapAssessment(response.data.data);
  },

  async getAssessmentsByMentee(menteeId: string): Promise<Assessment[]> {
    const response = await apiClient.get<ApiResponse<AssessmentDto[]>>(`/mentees/${menteeId}/assessments`);
    return response.data.data.map(mapAssessment);
  },

  async getAssessmentsByEvaluator(evaluatorId: string): Promise<Assessment[]> {
    const response = await apiClient.get<ApiResponse<AssessmentDto[]>>(`/mentors/${evaluatorId}/assessments`);
    return response.data.data.map(mapAssessment);
  },

  async getPendingAssessments(evaluatorId: string): Promise<Assessment[]> {
    const response = await apiClient.get<ApiResponse<AssessmentDto[]>>(`/mentors/${evaluatorId}/assessments/pending`);
    return response.data.data.map(mapAssessment);
  },

  async getAssessmentsByJourney(journeyId: string): Promise<Assessment[]> {
    const response = await apiClient.get<ApiResponse<AssessmentDto[]>>(`/learning-journeys/${journeyId}/assessments`);
    return response.data.data.map(mapAssessment);
  },

  async createAssessment(data: {
    menteeId: string;
    assessmentType: string;
    learningJourneyId?: string;
    scheduledDate?: string;
    overallScore?: number;
    technicalCompetency?: number;
    communicationSkills?: number;
    problemSolving?: number;
    initiative?: number;
    teamwork?: number;
    adaptability?: number;
    accomplishments?: string;
    goalsMet?: string;
    areasOfStrength?: string;
    areasForDevelopment?: string;
    goalsForNextPeriod?: string;
    evaluatorComments?: string;
  }): Promise<Assessment> {
    const response = await apiClient.post<ApiResponse<AssessmentDto>>('/assessments', data);
    return mapAssessment(response.data.data);
  },

  async updateAssessment(id: string, data: Partial<{
    overallScore: number;
    overallRating: string;
    technicalCompetency: number;
    communicationSkills: number;
    problemSolving: number;
    initiative: number;
    teamwork: number;
    adaptability: number;
    accomplishments: string;
    goalsMet: string;
    areasOfStrength: string;
    areasForDevelopment: string;
    goalsForNextPeriod: string;
    evaluatorComments: string;
    menteeComments: string;
    recommendation: string;
  }>): Promise<Assessment> {
    const response = await apiClient.put<ApiResponse<AssessmentDto>>(`/assessments/${id}`, data);
    return mapAssessment(response.data.data);
  },

  async submitAssessment(id: string): Promise<Assessment> {
    const response = await apiClient.post<ApiResponse<AssessmentDto>>(`/assessments/${id}/submit`);
    return mapAssessment(response.data.data);
  },

  async approveAssessment(id: string): Promise<Assessment> {
    const response = await apiClient.post<ApiResponse<AssessmentDto>>(`/assessments/${id}/approve`);
    return mapAssessment(response.data.data);
  },

  async acknowledgeAssessment(id: string, menteeComments?: string): Promise<Assessment> {
    const response = await apiClient.post<ApiResponse<AssessmentDto>>(`/assessments/${id}/acknowledge`, {
      menteeComments,
    });
    return mapAssessment(response.data.data);
  },

  async deleteAssessment(id: string): Promise<void> {
    await apiClient.delete(`/assessments/${id}`);
  },
};

export default assessmentService;
