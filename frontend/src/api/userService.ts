import apiClient, { ApiResponse, PagedResponse } from './apiClient';
import { User, Mentor, Mentee, UserRole, MenteeStatus } from '../types';

// Backend DTO types
interface UserDto {
  id: string;
  email: string;
  name: string;
  role: string;
  avatar: string;
  department: string;
  active: boolean;
  joinedAt: string;
}

interface MentorDto {
  id: string;
  userId: string;
  name: string;
  email: string;
  avatar: string;
  department: string;
  specialization: string;
  yearsOfExperience: number;
  bio: string;
  activeMentees: number;
  totalMentored: number;
  currentMenteeIds: string[];
}

interface MenteeDto {
  id: string;
  userId: string;
  name: string;
  email: string;
  avatar: string;
  department: string;
  joinDate: string;
  status: string;
  targetRole: string;
  hireable: boolean;
  programId: string;
  programName: string;
  hireabilityScore: number;
  conversionReady: boolean;
  mentorId?: string;
  mentorName?: string;
}

// Map backend role to frontend enum
const mapRole = (role: string): UserRole => {
  const roleMap: Record<string, UserRole> = {
    super_admin: UserRole.SuperAdmin,
    admin: UserRole.Admin,
    mentor: UserRole.Mentor,
    mentee: UserRole.Mentee,
  };
  return roleMap[role.toLowerCase()] || UserRole.Mentee;
};

// Map backend status to frontend enum
const mapMenteeStatus = (status: string): MenteeStatus => {
  const statusMap: Record<string, MenteeStatus> = {
    active: MenteeStatus.Active,
    completed: MenteeStatus.Completed,
    graduated: MenteeStatus.Graduated,
    hired: MenteeStatus.Hired,
    on_leave: MenteeStatus.OnLeave,
  };
  return statusMap[status.toLowerCase()] || MenteeStatus.Active;
};

// Map UserDto to User
const mapUser = (dto: UserDto): User => ({
  id: dto.id,
  email: dto.email,
  name: dto.name,
  role: mapRole(dto.role),
  avatar: dto.avatar,
  department: dto.department,
  joinedAt: dto.joinedAt,
});

// Map MentorDto to Mentor
const mapMentor = (dto: MentorDto): Mentor => ({
  id: dto.userId, // Use userId as the User id
  email: dto.email,
  name: dto.name,
  role: UserRole.Mentor,
  avatar: dto.avatar,
  department: dto.department,
  joinedAt: new Date().toISOString(), // Backend doesn't return this for mentor profile
  specialization: dto.specialization,
  yearsOfExperience: dto.yearsOfExperience,
  assignedMentees: dto.currentMenteeIds || [],
  bio: dto.bio,
});

// Map MenteeDto to Mentee
const mapMentee = (dto: MenteeDto): Mentee => ({
  id: dto.userId, // Use userId as the User id
  email: dto.email,
  name: dto.name,
  role: UserRole.Mentee,
  avatar: dto.avatar,
  department: dto.department,
  joinedAt: dto.joinDate,
  joinDate: dto.joinDate,
  status: mapMenteeStatus(dto.status),
  targetRole: dto.targetRole,
  hireable: dto.hireable,
  programId: dto.programId,
  mentorId: dto.mentorId,
});

export const userService = {
  // ========== Users ==========
  
  async getAllUsers(): Promise<User[]> {
    const response = await apiClient.get<ApiResponse<UserDto[]>>('/users');
    return response.data.data.map(mapUser);
  },

  async getUserById(id: string): Promise<User> {
    const response = await apiClient.get<ApiResponse<UserDto>>(`/users/${id}`);
    return mapUser(response.data.data);
  },

  async createUser(data: {
    email: string;
    password: string;
    name: string;
    role: UserRole;
    department?: string;
  }): Promise<User> {
    const roleMap: Record<UserRole, string> = {
      [UserRole.SuperAdmin]: 'SUPER_ADMIN',
      [UserRole.Admin]: 'ADMIN',
      [UserRole.Mentor]: 'MENTOR',
      [UserRole.Mentee]: 'MENTEE',
    };
    
    const response = await apiClient.post<ApiResponse<UserDto>>('/users', {
      ...data,
      role: roleMap[data.role],
    });
    return mapUser(response.data.data);
  },

  async updateUser(id: string, data: Partial<{
    name: string;
    department: string;
    avatar: string;
  }>): Promise<User> {
    const response = await apiClient.put<ApiResponse<UserDto>>(`/users/${id}`, data);
    return mapUser(response.data.data);
  },

  async activateUser(id: string): Promise<User> {
    const response = await apiClient.patch<ApiResponse<UserDto>>(`/users/${id}/activate`);
    return mapUser(response.data.data);
  },

  async deactivateUser(id: string): Promise<User> {
    const response = await apiClient.patch<ApiResponse<UserDto>>(`/users/${id}/deactivate`);
    return mapUser(response.data.data);
  },

  // ========== Mentors ==========

  async getAllMentors(): Promise<Mentor[]> {
    const response = await apiClient.get<ApiResponse<MentorDto[]>>('/users/mentors');
    return response.data.data.map(mapMentor);
  },

  async getMentorById(id: string): Promise<Mentor> {
    const response = await apiClient.get<ApiResponse<MentorDto>>(`/users/mentors/${id}`);
    return mapMentor(response.data.data);
  },

  async getMentorByUserId(userId: string): Promise<Mentor> {
    const response = await apiClient.get<ApiResponse<MentorDto>>(`/users/${userId}/mentor-profile`);
    return mapMentor(response.data.data);
  },

  // ========== Mentees ==========

  async getAllMentees(): Promise<Mentee[]> {
    const response = await apiClient.get<ApiResponse<MenteeDto[]>>('/users/mentees');
    return response.data.data.map(mapMentee);
  },

  async getMenteeById(id: string): Promise<Mentee> {
    const response = await apiClient.get<ApiResponse<MenteeDto>>(`/users/mentees/${id}`);
    return mapMentee(response.data.data);
  },

  async getMenteeByUserId(userId: string): Promise<Mentee> {
    const response = await apiClient.get<ApiResponse<MenteeDto>>(`/users/${userId}/mentee-profile`);
    return mapMentee(response.data.data);
  },

  async updateMenteeHireability(id: string, hireable: boolean, score?: number): Promise<Mentee> {
    const response = await apiClient.patch<ApiResponse<MenteeDto>>(`/users/mentees/${id}/hireability`, {
      hireable,
      hireabilityScore: score,
    });
    return mapMentee(response.data.data);
  },
};

export default userService;
