export type UserType = 'STAFF' | 'CUSTOMER';

export interface UserSummary {
  id: number;
  email: string;
  firstName: string;
  lastName: string;
  phone: string | null;
  userType: UserType;
  emailVerified: boolean;
  roles: string[];
  permissions: string[];
}

export interface AuthResponse {
  accessToken: string;
  expiresIn: number;
  user: UserSummary;
}

export interface LoginRequest {
  email: string;
  password: string;
}
