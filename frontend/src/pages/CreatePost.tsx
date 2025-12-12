import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { postApi } from '../api/post';
import { forumApi } from '../api/forum';
import { ForumResponse, PostRequest } from '../types';
import './CreatePost.css';

const CreatePost: React.FC = () => {
  const [parentForums, setParentForums] = useState<ForumResponse[]>([]);
  const [subForums, setSubForums] = useState<ForumResponse[]>([]);
  const [selectedParentId, setSelectedParentId] = useState<number>(0);
  const [selectedSubForumId, setSelectedSubForumId] = useState<number>(0);
  const [formData, setFormData] = useState<PostRequest>({
    title: '',
    content: '',
    isSticky: false,
    isLocked: false,
  });
  const [error, setError] = useState('');
  const [loadingSubForums, setLoadingSubForums] = useState(false);
  const navigate = useNavigate();

  useEffect(() => {
    loadParentForums();
  }, []);

  useEffect(() => {
    if (selectedParentId > 0) {
      loadSubForums(selectedParentId);
    } else {
      setSubForums([]);
      setSelectedSubForumId(0);
    }
  }, [selectedParentId]);

  const loadParentForums = async () => {
    try {
      const response = await forumApi.getForums();
      if (response.success && response.data) {
        setParentForums(response.data);
      }
    } catch (error) {
      console.error('加载主板块失败:', error);
    }
  };

  const loadSubForums = async (parentId: number) => {
    setLoadingSubForums(true);
    setSelectedSubForumId(0);
    try {
      const response = await forumApi.getSubForums(parentId);
      if (response.success && response.data) {
        setSubForums(response.data);
      } else {
        setSubForums([]);
      }
    } catch (error) {
      console.error('加载子板块失败:', error);
      setSubForums([]);
    } finally {
      setLoadingSubForums(false);
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    // 确定最终选择的板块ID：如果有子板块则选择子板块，否则选择主板块
    const finalForumId = selectedSubForumId > 0 ? selectedSubForumId : selectedParentId;
    
    if (!finalForumId) {
      setError('请选择板块');
      return;
    }

    // 如果选择了主板块但没有子板块，也可以直接在主板块发帖
    if (!selectedParentId) {
      setError('请先选择主板块');
      return;
    }

    setError('');
    try {
      const response = await postApi.createPost(finalForumId, formData);
      if (response.success && response.data) {
        navigate(`/posts/${response.data.id}`);
      }
    } catch (err: any) {
      setError(err.response?.data?.message || '发帖失败');
    }
  };

  const getSelectedForumName = () => {
    if (selectedSubForumId > 0) {
      const subForum = subForums.find(f => f.id === selectedSubForumId);
      return subForum?.name;
    } else if (selectedParentId > 0) {
      const parentForum = parentForums.find(f => f.id === selectedParentId);
      return parentForum?.name;
    }
    return null;
  };

  return (
    <div className="create-post">
      <h2>发表帖子</h2>
      {error && <div className="error">{error}</div>}
      <form onSubmit={handleSubmit}>
        <div className="form-group">
          <label>选择主板块</label>
          <select
            value={selectedParentId}
            onChange={(e) => setSelectedParentId(Number(e.target.value))}
            required
          >
            <option value={0}>请选择主板块</option>
            {parentForums.map((forum) => (
              <option key={forum.id} value={forum.id}>
                {forum.name}
              </option>
            ))}
          </select>
        </div>

        {selectedParentId > 0 && (
          <div className="form-group">
            <label>选择子板块（可选）</label>
            {loadingSubForums ? (
              <div className="loading-text">加载子板块中...</div>
            ) : subForums.length > 0 ? (
              <>
                <select
                  value={selectedSubForumId}
                  onChange={(e) => setSelectedSubForumId(Number(e.target.value))}
                >
                  <option value={0}>不选择子板块（在主板块发帖）</option>
                  {subForums.map((subForum) => (
                    <option key={subForum.id} value={subForum.id}>
                      {subForum.name}
                    </option>
                  ))}
                </select>
                <div className="form-hint">
                  如果该主板块有子板块，建议选择子板块发帖
                </div>
              </>
            ) : (
              <div className="form-hint">
                该主板块暂无子板块，将在主板块发帖
              </div>
            )}
          </div>
        )}

        {selectedParentId > 0 && (
          <div className="selected-forum-info">
            <strong>将在以下板块发帖：</strong>
            <span className="forum-name">
              {getSelectedForumName() || '未选择'}
            </span>
          </div>
        )}

        <div className="form-group">
          <label>标题</label>
          <input
            type="text"
            value={formData.title}
            onChange={(e) => setFormData({ ...formData, title: e.target.value })}
            required
            maxLength={255}
          />
        </div>
        <div className="form-group">
          <label>内容</label>
          <textarea
            value={formData.content}
            onChange={(e) => setFormData({ ...formData, content: e.target.value })}
            required
            minLength={10}
            rows={10}
          />
        </div>
        <button 
          type="submit" 
          className="btn btn-primary"
          disabled={!selectedParentId}
        >
          发表
        </button>
      </form>
    </div>
  );
};

export default CreatePost;

