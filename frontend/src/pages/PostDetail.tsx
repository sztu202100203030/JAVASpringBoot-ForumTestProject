import React, { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { postApi } from '../api/post';
import { commentApi } from '../api/comment';
import { useAuth } from '../context/AuthContext';
import { PostResponse, CommentResponse } from '../types';
import CommentList from '../components/CommentList';
import CommentForm from '../components/CommentForm';
import './PostDetail.css';

const PostDetail: React.FC = () => {
  const { postId } = useParams<{ postId: string }>();
  const [post, setPost] = useState<PostResponse | null>(null);
  const [comments, setComments] = useState<CommentResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [commentPage, setCommentPage] = useState(0);
  const [hasMoreComments, setHasMoreComments] = useState(false);
  const { user } = useAuth();

  useEffect(() => {
    if (postId) {
      loadPost();
      loadComments(0);
    }
  }, [postId]);

  const loadPost = async () => {
    try {
      const response = await postApi.getPostById(Number(postId));
      if (response.success && response.data) {
        setPost(response.data);
        if (response.data.commentCount !== undefined) {
          // nothing else, already used
        }
      }
    } catch (error) {
      console.error('加载帖子失败:', error);
    } finally {
      setLoading(false);
    }
  };

  const loadComments = async (page: number) => {
    try {
      const response = await commentApi.getComments(Number(postId), page, 10);
      if (response.success && response.data) {
        if (page === 0) {
          setComments(response.data);
        } else {
          setComments([...comments, ...response.data]);
        }
        setHasMoreComments(response.data.length === 10);
      }
    } catch (error) {
      console.error('加载评论失败:', error);
    }
  };

  const handleLoadMoreComments = () => {
    const nextPage = commentPage + 1;
    setCommentPage(nextPage);
    loadComments(nextPage);
  };

  const handleCommentAdded = () => {
    loadComments(0);
    setCommentPage(0);
  };

  if (loading) {
    return <div>加载中...</div>;
  }

  if (!post) {
    return <div>帖子不存在</div>;
  }

  return (
    <div className="post-detail">
      <div className="post-content">
        <h1>{post.title}</h1>
        <div className="post-meta">
          <span>作者: {post.authorName}</span>
          <span>板块: {post.forumName}</span>
          <span>浏览量: {post.viewCount}</span>
          {post.commentCount !== undefined && <span>评论: {post.commentCount}</span>}
          <span>发布时间: {new Date(post.createdAt).toLocaleString()}</span>
        </div>
        <div className="post-body">{post.content}</div>
      </div>

      <div className="comments-section">
        <h2>评论 ({comments.length})</h2>
        <CommentForm postId={Number(postId)} onCommentAdded={handleCommentAdded} />
        <CommentList comments={comments} postId={Number(postId)} postAuthorId={post.authorId} />
        {hasMoreComments && (
          <div className="load-more">
            <button onClick={handleLoadMoreComments}>加载更多评论</button>
          </div>
        )}
      </div>
    </div>
  );
};

export default PostDetail;

