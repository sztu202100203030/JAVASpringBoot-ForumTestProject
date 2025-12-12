import api from './axios';
import { ApiResponse, PostRequest, PostResponse, PostListResponse, PostPageResponse } from '../types';

export const postApi = {
  createPost: (forumId: number, data: PostRequest): Promise<ApiResponse<PostResponse>> => {
    return api.post(`/me/posts?forumId=${forumId}`, data);
  },

  getMyPosts: (page = 0, size = 10): Promise<ApiResponse<PostPageResponse>> => {
    return api.get('/me/posts', { params: { page, size } });
  },

  getPostById: (id: number): Promise<ApiResponse<PostResponse>> => {
    return api.get(`/me/posts/${id}`);
  },

  getForumPosts: (forumId: number, page = 0, size = 10): Promise<ApiResponse<PostPageResponse>> => {
    return api.get(`/forums/${forumId}/posts`, { params: { page, size } });
  },

  getUserPosts: (userId: number, page = 0, size = 10): Promise<ApiResponse<PostPageResponse>> => {
    return api.get(`/${userId}/posts`, { params: { page, size } });
  },

  searchPosts: (keyword: string): Promise<ApiResponse<PostListResponse[]>> => {
    return api.get('/posts/search', { params: { keyword } });
  },

  updatePost: (id: number, data: PostRequest): Promise<ApiResponse<PostResponse>> => {
    return api.put(`/me/posts/${id}`, data);
  },

  deletePost: (id: number): Promise<ApiResponse<void>> => {
    return api.delete(`/me/posts/${id}`);
  },
};

