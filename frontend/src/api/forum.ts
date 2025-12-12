import api from './axios';
import { ApiResponse, ForumRequest, ForumResponse } from '../types';

export const forumApi = {
  getForums: (): Promise<ApiResponse<ForumResponse[]>> => {
    return api.get('/forums');
  },

  getForumById: (id: number): Promise<ApiResponse<ForumResponse>> => {
    return api.get(`/forums/${id}`);
  },

  getSubForums: (id: number): Promise<ApiResponse<ForumResponse[]>> => {
    return api.get(`/forums/${id}/subForums`);
  },

  searchForum: (name: string): Promise<ApiResponse<ForumResponse>> => {
    return api.get('/forums/search', { params: { name } });
  },

  createForum: (data: ForumRequest): Promise<ApiResponse<ForumResponse>> => {
    return api.post('/forums', data);
  },

  createSubForum: (parentId: number, data: ForumRequest): Promise<ApiResponse<ForumResponse>> => {
    return api.post(`/forums/${parentId}/subForums`, data);
  },

  updateForum: (id: number, data: ForumRequest): Promise<ApiResponse<ForumResponse>> => {
    return api.put(`/forums/${id}`, data);
  },

  deleteForum: (id: number): Promise<ApiResponse<void>> => {
    return api.delete(`/forums/${id}`);
  },
};

