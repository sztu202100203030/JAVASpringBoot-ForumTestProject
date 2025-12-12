import React, { useState, useEffect } from 'react';
import { commentApi } from '../api/comment';
import { useAuth } from '../context/AuthContext';
import { CommentResponse } from '../types';
import CommentItem from './CommentItem';
import './CommentList.css';

interface CommentListProps {
  comments: CommentResponse[];
  postId: number;
  postAuthorId: number;
}

const CommentList: React.FC<CommentListProps> = ({ comments, postId, postAuthorId }) => {
  return (
    <div className="comment-list">
      {comments.length === 0 ? (
        <div className="empty-comments">暂无评论</div>
      ) : (
        comments.map((comment) => (
          <CommentItem key={comment.id} comment={comment} postId={postId} postAuthorId={postAuthorId} />
        ))
      )}
    </div>
  );
};

export default CommentList;

