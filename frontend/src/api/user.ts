import api from './axios';
import { ApiResponse, UserRequest, UserResponse } from '../types';

export const userApi = {
  getUserById: (id: number): Promise<ApiResponse<UserResponse>> => {
    return api.get(`/user/${id}`);
  },

  updateUser: (id: number, data: UserRequest): Promise<ApiResponse<UserResponse>> => {
    return api.put(`/user/${id}`, data);
  },

    // 管理员接口
    adminCreateUser: (data: UserRequest): Promise<ApiResponse<UserResponse>> => {
        return api.post('/admin/users', data);
    },
    adminCreateAdmin: (data: UserRequest): Promise<ApiResponse<UserResponse>> => {
        return api.post('/admin/admins', data);
    },
    adminDeleteUser: (id: number): Promise<ApiResponse<void>> => {
        return api.delete(`/admin/users/${id}`);
    },
    adminGetUserById: (id: number): Promise<ApiResponse<UserResponse>> => {
        return api.get(`/admin/users/${id}`);
    },
    adminGetUserByEmail: (email: string): Promise<ApiResponse<UserResponse>> => {
        return api.get('/admin/users', { params: { email } });
    },
    adminGetUserByUserName: (userName: string): Promise<ApiResponse<UserResponse>> => {
        return api.get('/admin/users', { params: { userName } });
    },
};

