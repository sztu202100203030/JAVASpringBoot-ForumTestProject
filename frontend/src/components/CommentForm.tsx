import React, { useState } from 'react';
import { commentApi } from '../api/comment';
import './CommentForm.css';

interface CommentFormProps {
  postId: number;
  parentId?: number;
  replyToUserId?: number;
  onCommentAdded: () => void;
  onCancel?: () => void;
  disabled?: boolean;
}

const CommentForm: React.FC<CommentFormProps> = ({
  postId,
  parentId,
  replyToUserId,
  onCommentAdded,
  onCancel,
  disabled = false,
}) => {
  const [content, setContent] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!content.trim()) return;

    setSubmitting(true);
    try {
      await commentApi.createComment(postId, { content, parentId, replyToUserId });
      setContent('');
      onCommentAdded();
      if (onCancel) onCancel();
    } catch (error: any) {
      alert(error.response?.data?.message || '评论失败');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <form onSubmit={handleSubmit} className="comment-form">
      <textarea
        value={content}
        onChange={(e) => setContent(e.target.value)}
        placeholder={parentId ? '回复评论...' : '发表评论...'}
        rows={3}
        required
        disabled={disabled}
      />
      <div className="comment-form-actions">
        {onCancel && (
          <button type="button" onClick={onCancel} className="btn btn-secondary">
            取消
          </button>
        )}
        <button type="submit" className="btn btn-primary" disabled={submitting}>
          {submitting ? '提交中...' : '提交'}
        </button>
      </div>
    </form>
  );
};

export default CommentForm;

