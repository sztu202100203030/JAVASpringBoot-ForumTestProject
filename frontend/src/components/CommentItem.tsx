import React, { useState, useEffect } from 'react';
import { commentApi } from '../api/comment';
import { useAuth } from '../context/AuthContext';
import { CommentResponse } from '../types';
import CommentForm from './CommentForm';
import './CommentItem.css';

interface CommentItemProps {
  comment: CommentResponse;
  postId: number;
  postAuthorId: number;
}

const CommentItem: React.FC<CommentItemProps> = ({ comment, postId, postAuthorId }) => {
  const [replies, setReplies] = useState<CommentResponse[]>([]);
  const [showReplies, setShowReplies] = useState(false);
  const [showReplyForm, setShowReplyForm] = useState(false);
  const [replyPage, setReplyPage] = useState(0);
  const [hasMoreReplies, setHasMoreReplies] = useState(false);
  const [loadingReplies, setLoadingReplies] = useState(false);
  const { user, isAdmin } = useAuth();

  useEffect(() => {
    if (comment.replyCount && comment.replyCount > 0) {
      loadReplies(0);
    }
  }, [comment.id]);

  const loadReplies = async (page: number) => {
    setLoadingReplies(true);
    try {
      const response = await commentApi.getReplies(comment.id, page, 2);
      if (response.success && response.data) {
        if (page === 0) {
          setReplies(response.data);
        } else {
          setReplies([...replies, ...response.data]);
        }
        setHasMoreReplies(response.data.length === 2);
      }
    } catch (error) {
      console.error('加载回复失败:', error);
    } finally {
      setLoadingReplies(false);
    }
  };

  const handleLoadMoreReplies = () => {
    const nextPage = replyPage + 1;
    setReplyPage(nextPage);
    loadReplies(nextPage);
  };

  const handleReplyAdded = () => {
    loadReplies(0);
    setReplyPage(0);
    setShowReplyForm(false);
  };

  const handleDelete = async () => {
    if (window.confirm('确定要删除这条评论吗？')) {
      try {
        await commentApi.deleteComment(comment.id);
        window.location.reload();
      } catch (error) {
        alert('删除失败');
      }
    }
  };

  const canDelete = isAdmin || user?.userId === comment.authorId || user?.userId === postAuthorId;

  return (
    <div className="comment-item">
      <div className="comment-header">
        <span className="comment-author">
          {comment.authorName}
          {comment.replyToUserName ? ` @ ${comment.replyToUserName}` : ''}
        </span>
        <span className="comment-time">
          {new Date(comment.createdAt).toLocaleString()}
        </span>
      </div>
      <div className="comment-content">{comment.content}</div>
      <div className="comment-actions">
        <button
          className="reply-btn"
          onClick={() => setShowReplyForm(!showReplyForm)}
        >
          回复
        </button>
        {comment.replyCount && comment.replyCount > 0 && (
          <button
            className="reply-btn"
            onClick={() => {
              setShowReplies(!showReplies);
              if (!showReplies && replies.length === 0) {
                loadReplies(0);
              }
            }}
          >
            {showReplies ? '收起回复' : `查看回复 (${comment.replyCount})`}
          </button>
        )}
        {canDelete && (
          <button className="reply-btn" onClick={handleDelete}>
            删除
          </button>
        )}
      </div>

      {showReplyForm && (
        <div className="reply-form-container">
          <CommentForm
            postId={postId}
            parentId={comment.id}
            replyToUserId={comment.authorId}
            onCommentAdded={handleReplyAdded}
            onCancel={() => setShowReplyForm(false)}
          />
        </div>
      )}

      {showReplies && (
        <div className="comment-replies">
          {loadingReplies ? (
            <div>加载中...</div>
          ) : (
            <>
              {replies.map((reply) => (
                <CommentItem
                  key={reply.id}
                  comment={reply}
                  postId={postId}
                  postAuthorId={postAuthorId}
                />
              ))}
              {hasMoreReplies && (
                <button
                  className="load-more-replies"
                  onClick={handleLoadMoreReplies}
                >
                  加载更多回复
                </button>
              )}
            </>
          )}
        </div>
      )}
    </div>
  );
};

export default CommentItem;

