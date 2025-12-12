// API响应类型
export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  timestamp: number;
}

// 用户相关
export interface LoginRequest {
  email: string;
  password: string;
}

export interface LoginResponse {
  token: string;
  email: string;
  userName: string;
  role: 'ADMIN' | 'USER';
  userId: number;
}

export interface UserRequest {
  userName: string;
  password: string;
  email: string;
}

export interface UserResponse {
  userId: number;
  userName: string;
  email: string;
  role: 'ADMIN' | 'USER';
}

// 论坛板块相关
export interface ForumRequest {
  name: string;
  description: string;
  displayOrder: number;
}

export interface ForumResponse {
  id: number;
  name: string;
  description: string;
  displayOrder: number;
  parentForumId?: number;
  subForumIds?: number[];
  subForums?: ForumResponse[];
  createdAt?: string;
  updatedAt?: string;
}

// 帖子相关
export interface PostRequest {
  title: string;
  content: string;
  isSticky: boolean;
  isLocked: boolean;
}

export interface PostResponse {
  id: number;
  title: string;
  content: string;
  authorId: number;
  authorName: string;
  forumId: number;
  forumName: string;
  viewCount: number;
   commentCount?: number;
  isLocked: boolean;
  isSticky: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface PostListResponse {
  id: number;
  title: string;
  authorName: string;
  authorId: number;
  forumName: string;
  forumId: number;
  viewCount: number;
  commentCount?: number;
}

export interface PostPageResponse {
  content: PostListResponse[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

// 评论相关
export interface CommentRequest {
  content: string;
  parentId?: number;
  replyToUserId?: number;
}

export interface CommentResponse {
  id: number;
  postId: number;
  parentId?: number;
  authorId: number;
  authorName: string;
  replyToUserId?: number;
  replyToUserName?: string;
  content: string;
  replyCount?: number;
  createdAt: string;
  updatedAt: string;
}

