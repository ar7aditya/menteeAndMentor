import apiClient, { ApiResponse } from './apiClient';
import { Feedback, FeedbackType } from '../types';

// Backend DTO types
interface FeedbackDto {
  id: string;
  fromUserId?: string;
  fromUserName?: string;
  toUserId: string;
  toUserName: string;
  feedbackType: string;
  rating: number;
  comments: string;
  isAnonymous: boolean;
  weekNumber?: number;
  periodLabel?: string;
  createdAt: string;
  communicationRating?: number;
  technicalSkillsRating?: number;
  availabilityRating?: number;
  overallSatisfactionRating?: number;
  strengths?: string;
  areasForImprovement?: string;
}

interface FeedbackSummaryDto {
  userId: string;
  userName: string;
  averageRating: number;
  totalFeedbackReceived: number;
  totalFeedbackGiven: number;
}

// Map backend feedback type to frontend enum
const mapFeedbackType = (type: string): FeedbackType => {
  const typeMap: Record<string, FeedbackType> = {
    technical: FeedbackType.Technical,
    behavioral: FeedbackType.Behavioral,
    performance: FeedbackType.Performance,
    general: FeedbackType.General,
    'mentor to mentee': FeedbackType.General,
    'mentee to mentor': FeedbackType.General,
    'weekly check-in': FeedbackType.General,
  };
  return typeMap[type.toLowerCase()] || FeedbackType.General;
};

// Map FeedbackDto to Feedback
const mapFeedback = (dto: FeedbackDto): Feedback => ({
  id: dto.id,
  mentorId: dto.fromUserId || 'anonymous',
  menteeId: dto.toUserId,
  type: mapFeedbackType(dto.feedbackType),
  title: dto.periodLabel || 'Feedback',
  content: dto.comments || '',
  rating: dto.rating,
  createdAt: dto.createdAt,
  updatedAt: dto.createdAt,
});

export interface FeedbackSummary {
  userId: string;
  userName: string;
  averageRating: number;
  totalFeedbackReceived: number;
  totalFeedbackGiven: number;
}

export const feedbackService = {
  async getFeedbackById(id: string): Promise<Feedback> {
    const response = await apiClient.get<ApiResponse<FeedbackDto>>(`/feedback/${id}`);
    return mapFeedback(response.data.data);
  },

  async getFeedbackReceivedByUser(userId: string): Promise<Feedback[]> {
    const response = await apiClient.get<ApiResponse<FeedbackDto[]>>(`/users/${userId}/feedback/received`);
    return response.data.data.map(mapFeedback);
  },

  async getFeedbackGivenByUser(userId: string): Promise<Feedback[]> {
    const response = await apiClient.get<ApiResponse<FeedbackDto[]>>(`/users/${userId}/feedback/given`);
    return response.data.data.map(mapFeedback);
  },

  async getFeedbackSummary(userId: string): Promise<FeedbackSummary> {
    const response = await apiClient.get<ApiResponse<FeedbackSummaryDto>>(`/users/${userId}/feedback/summary`);
    return response.data.data;
  },

  async getMentorToMenteeFeedback(mentorId: string, menteeId: string): Promise<Feedback[]> {
    const response = await apiClient.get<ApiResponse<FeedbackDto[]>>(`/mentors/${mentorId}/mentees/${menteeId}/feedback`);
    return response.data.data.map(mapFeedback);
  },

  async createFeedback(data: {
    toUserId: string;
    feedbackType: FeedbackType;
    rating: number;
    comments?: string;
    isAnonymous?: boolean;
    weekNumber?: number;
    periodLabel?: string;
    communicationRating?: number;
    technicalSkillsRating?: number;
    availabilityRating?: number;
    overallSatisfactionRating?: number;
    strengths?: string;
    areasForImprovement?: string;
  }): Promise<Feedback> {
    const typeMap: Record<FeedbackType, string> = {
      [FeedbackType.Technical]: 'TECHNICAL',
      [FeedbackType.Behavioral]: 'BEHAVIORAL',
      [FeedbackType.Performance]: 'PERFORMANCE',
      [FeedbackType.General]: 'GENERAL',
    };

    const response = await apiClient.post<ApiResponse<FeedbackDto>>('/feedback', {
      ...data,
      feedbackType: typeMap[data.feedbackType],
    });
    return mapFeedback(response.data.data);
  },

  async deleteFeedback(id: string): Promise<void> {
    await apiClient.delete(`/feedback/${id}`);
  },
};

export default feedbackService;
