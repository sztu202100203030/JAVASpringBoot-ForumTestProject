import api from './axios';
import { ApiResponse, CommentRequest, CommentResponse } from '../types';

export const commentApi = {
  createComment: (postId: number, data: CommentRequest): Promise<ApiResponse<CommentResponse>> => {
    return api.post(`/posts/${postId}/comments`, data);
  },

  getComments: (postId: number, page: number = 0, size: number = 10): Promise<ApiResponse<CommentResponse[]>> => {
    return api.get(`/posts/${postId}/comments`, { params: { page, size } });
  },

  getReplies: (commentId: number, page: number = 0, size: number = 2): Promise<ApiResponse<CommentResponse[]>> => {
    return api.get(`/comments/${commentId}/replies`, { params: { page, size } });
  },

  updateComment: (id: number, data: CommentRequest): Promise<ApiResponse<CommentResponse>> => {
    return api.put(`/comments/${id}`, data);
  },

  deleteComment: (id: number): Promise<ApiResponse<void>> => {
    return api.delete(`/comments/${id}`);
  },
};

