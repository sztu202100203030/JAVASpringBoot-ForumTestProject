import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { postApi } from '../api/post';
import { PostListResponse } from '../types';
import './MyPosts.css';

const MyPosts: React.FC = () => {
  const [posts, setPosts] = useState<PostListResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [editingId, setEditingId] = useState<number | null>(null);
  const [editTitle, setEditTitle] = useState('');
  const [editContent, setEditContent] = useState('');
  const [error, setError] = useState('');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const pageSize = 10;
  const navigate = useNavigate();

  useEffect(() => {
    loadPosts(0);
  }, []);

  const loadPosts = async (targetPage: number) => {
    try {
      const response = await postApi.getMyPosts(targetPage, pageSize);
      if (response.success && response.data) {
        setPosts(response.data.content);
        setPage(response.data.page);
        setTotalPages(response.data.totalPages);
      }
    } catch (error) {
      console.error('加载帖子失败:', error);
    } finally {
      setLoading(false);
    }
  };

  const startEdit = (post: PostListResponse) => {
    setEditingId(post.id);
    setEditTitle(post.title);
    setEditContent('');
    setError('');
  };

  const cancelEdit = () => {
    setEditingId(null);
    setEditTitle('');
    setEditContent('');
    setError('');
  };

  const handleDelete = async (id: number) => {
    if (!window.confirm('确定删除该帖子吗？')) return;
    try {
      await postApi.deletePost(id);
      await loadPosts(page);
    } catch (err: any) {
      setError(err.response?.data?.message || '删除失败');
    }
  };

  const handleUpdate = async (id: number) => {
    if (!editTitle.trim() || !editContent.trim()) {
      setError('标题和内容不能为空');
      return;
    }
    try {
      await postApi.updatePost(id, {
        title: editTitle,
        content: editContent,
        isLocked: false,
        isSticky: false,
      });
      await loadPosts(page);
      cancelEdit();
    } catch (err: any) {
      setError(err.response?.data?.message || '更新失败');
    }
  };

  if (loading) {
    return <div>加载中...</div>;
  }

  return (
    <div>
      <h2>我的帖子</h2>
      {error && <div className="error">{error}</div>}
      <div className="post-list">
        {posts.length === 0 ? (
          <div className="empty-state">你还没有发表过帖子</div>
        ) : (
          posts.map((post) => (
            <div key={post.id} className="post-item">
              {editingId === post.id ? (
                <div className="edit-form">
                  <div className="form-group">
                    <label>标题</label>
                    <input
                      type="text"
                      value={editTitle}
                      onChange={(e) => setEditTitle(e.target.value)}
                      maxLength={255}
                    />
                  </div>
                  <div className="form-group">
                    <label>内容</label>
                    <textarea
                      value={editContent}
                      onChange={(e) => setEditContent(e.target.value)}
                      rows={6}
                    />
                  </div>
                  <div className="edit-actions">
                    <button className="btn btn-primary" onClick={() => handleUpdate(post.id)}>
                      保存
                    </button>
                    <button className="btn btn-secondary" onClick={cancelEdit}>
                      取消
                    </button>
                  </div>
                </div>
              ) : (
                <>
                  <h3 onClick={() => navigate(`/posts/${post.id}`)} style={{ cursor: 'pointer' }}>
                    {post.title}
                  </h3>
                  <div className="post-meta">
                    <span>板块: {post.forumName}</span>
                    <span>浏览量: {post.viewCount}</span>
                    {post.commentCount !== undefined && <span>评论: {post.commentCount}</span>}
                  </div>
                  <div className="post-actions">
                    <button className="btn btn-secondary" onClick={() => startEdit(post)}>
                      编辑
                    </button>
                    <button className="btn btn-danger" onClick={() => handleDelete(post.id)}>
                      删除
                    </button>
                    <button className="btn btn-primary" onClick={() => navigate(`/posts/${post.id}`)}>
                      查看
                    </button>
                  </div>
                </>
              )}
            </div>
          ))
        )}
      </div>
      {totalPages > 1 && (
        <div className="pagination">
          {Array.from({ length: totalPages }, (_, idx) => (
            <button
              key={idx}
              className={idx === page ? 'page-btn active' : 'page-btn'}
              onClick={() => loadPosts(idx)}
            >
              {idx + 1}
            </button>
          ))}
        </div>
      )}
    </div>
  );
};

export default MyPosts;

