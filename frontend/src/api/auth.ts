import api from './axios';
import { ApiResponse, LoginRequest, LoginResponse, UserRequest, UserResponse } from '../types';

export const authApi = {
  login: (data: LoginRequest): Promise<ApiResponse<LoginResponse>> => {
    return api.post('/auth/login', data);
  },

  getCurrentUser: (): Promise<ApiResponse<LoginResponse>> => {
    return api.get('/auth/me');
  },

  register: (data: UserRequest): Promise<ApiResponse<UserResponse>> => {
    return api.post('/user/register', data);
  },
};

