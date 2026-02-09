import apiClient, { ApiResponse, setTokens, clearTokens } from './apiClient';
import { User, UserRole } from '../types';

// Request/Response types
export interface LoginRequest {
  email: string;
  password: string;
}

export interface LoginResponse {
  accessToken: string;
  refreshToken: string;
  expiresIn: number;
  user: {
    id: string;
    name: string;
    email: string;
    role: string;
    avatar: string;
    department: string;
    joinedAt: string;
  };
}

export interface RefreshTokenRequest {
  refreshToken: string;
}

export interface RefreshTokenResponse {
  accessToken: string;
  refreshToken: string;
  expiresIn: number;
}

// Map backend role string to frontend UserRole enum
const mapRole = (role: string): UserRole => {
  const roleMap: Record<string, UserRole> = {
    super_admin: UserRole.SuperAdmin,
    admin: UserRole.Admin,
    mentor: UserRole.Mentor,
    mentee: UserRole.Mentee,
  };
  return roleMap[role.toLowerCase()] || UserRole.Mentee;
};

// Auth service functions
export const authService = {
  /**
   * Login with email and password
   */
  async login(email: string, password: string): Promise<User> {
    const response = await apiClient.post<ApiResponse<LoginResponse>>('/auth/login', {
      email,
      password,
    });

    const { accessToken, refreshToken, user } = response.data.data;
    
    // Store tokens
    setTokens(accessToken, refreshToken);

    // Map to frontend User type
    return {
      id: user.id,
      email: user.email,
      name: user.name,
      role: mapRole(user.role),
      avatar: user.avatar,
      department: user.department,
      joinedAt: user.joinedAt,
    };
  },

  /**
   * Logout - clear tokens
   */
  logout(): void {
    clearTokens();
  },

  /**
   * Refresh access token
   */
  async refreshToken(refreshToken: string): Promise<RefreshTokenResponse> {
    const response = await apiClient.post<ApiResponse<RefreshTokenResponse>>('/auth/refresh', {
      refreshToken,
    });
    return response.data.data;
  },

  /**
   * Get current user info (from stored token)
   */
  async getCurrentUser(): Promise<User | null> {
    try {
      const response = await apiClient.get<ApiResponse<LoginResponse['user']>>('/auth/me');
      const user = response.data.data;
      return {
        id: user.id,
        email: user.email,
        name: user.name,
        role: mapRole(user.role),
        avatar: user.avatar,
        department: user.department,
        joinedAt: user.joinedAt || new Date().toISOString(),
      };
    } catch {
      return null;
    }
  },

  /**
   * Change password
   */
  async changePassword(currentPassword: string, newPassword: string): Promise<void> {
    await apiClient.post('/auth/change-password', {
      currentPassword,
      newPassword,
    });
  },
};

export default authService;
