import React, { useState, useEffect } from 'react';
import { forumApi } from '../api/forum';
import { userApi } from '../api/user';
import { ForumRequest, ForumResponse, UserRequest, UserResponse } from '../types';
import './AdminPanel.css';

const AdminPanel: React.FC = () => {
  const [activeTab, setActiveTab] = useState<'forum' | 'user'>('forum');
  const [showCreateForum, setShowCreateForum] = useState(false);
  const [createType, setCreateType] = useState<'main' | 'sub'>('main');
  const [parentForums, setParentForums] = useState<ForumResponse[]>([]);
  const [selectedParentId, setSelectedParentId] = useState<number>(0);
  const [forumForm, setForumForm] = useState<ForumRequest>({
    name: '',
    description: '',
    displayOrder: 0,
  });
  const [userForm, setUserForm] = useState<UserRequest>({
    userName: '',
    email: '',
    password: '',
  });
  const [userSearchId, setUserSearchId] = useState<number | ''>('');
  const [userSearchEmail, setUserSearchEmail] = useState('');
  const [userSearchName, setUserSearchName] = useState('');
  const [userResult, setUserResult] = useState<UserResponse | null>(null);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  useEffect(() => {
    if (createType === 'sub') {
      loadParentForums();
    }
  }, [createType]);

  const loadParentForums = async () => {
    try {
      const response = await forumApi.getForums();
      if (response.success && response.data) {
        setParentForums(response.data);
      }
    } catch (error) {
      console.error('加载父板块失败:', error);
    }
  };

  const handleCreateForum = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setSuccess('');
    try {
      let response;
      if (createType === 'main') {
        response = await forumApi.createForum(forumForm);
      } else {
        if (!selectedParentId) {
          setError('请选择父板块');
          return;
        }
        response = await forumApi.createSubForum(selectedParentId, forumForm);
      }
      if (response.success) {
        setSuccess(createType === 'main' ? '主板块创建成功' : '子板块创建成功');
        setForumForm({ name: '', description: '', displayOrder: 0 });
        setSelectedParentId(0);
        setShowCreateForum(false);
        if (createType === 'sub') {
          loadParentForums();
        }
      }
    } catch (err: any) {
      setError(err.response?.data?.message || '创建失败');
    }
  };

  const handleCreateUser = async (isAdminCreate: boolean) => {
    setError('');
    setSuccess('');
    try {
      const apiCall = isAdminCreate ? userApi.adminCreateAdmin : userApi.adminCreateUser;
      const res = await apiCall(userForm);
      if (res.success) {
        setSuccess(isAdminCreate ? '管理员创建成功' : '用户创建成功');
        setUserForm({ userName: '', email: '', password: '' });
      } else {
        setError(res.message || '创建失败');
      }
    } catch (err: any) {
      setError(err.response?.data?.message || '创建失败');
    }
  };

  const handleDeleteUser = async (id: number) => {
    if (!window.confirm('确定删除该用户吗？')) return;
    setError('');
    setSuccess('');
    try {
      const res = await userApi.adminDeleteUser(id);
      if (res.success) {
        setSuccess('删除成功');
        setUserResult(null);
      } else {
        setError(res.message || '删除失败');
      }
    } catch (err: any) {
      setError(err.response?.data?.message || '删除失败');
    }
  };

  const handleSearchUser = async () => {
    setError('');
    setSuccess('');
    setUserResult(null);
    try {
      let res: any = null;
      if (userSearchId) {
        res = await userApi.adminGetUserById(Number(userSearchId));
      } else if (userSearchEmail) {
        res = await userApi.adminGetUserByEmail(userSearchEmail);
      } else if (userSearchName) {
        res = await userApi.adminGetUserByUserName(userSearchName);
      } else {
        setError('请输入搜索条件');
        return;
      }
      if (res.success && res.data) {
        setUserResult(res.data);
      } else {
        setError(res.message || '未找到用户');
      }
    } catch (err: any) {
      setError(err.response?.data?.message || '查询失败');
    }
  };

  return (
    <div className="admin-panel">
      <h2>管理面板</h2>
      <div className="admin-tabs">
        <button
          className={activeTab === 'forum' ? 'active' : ''}
          onClick={() => setActiveTab('forum')}
        >
          板块管理
        </button>
        <button
          className={activeTab === 'user' ? 'active' : ''}
          onClick={() => setActiveTab('user')}
        >
          用户管理
        </button>
      </div>

      {activeTab === 'forum' && (
        <div className="admin-content">
          <div className="admin-actions">
            <button
              className={`btn ${createType === 'main' ? 'btn-primary' : 'btn-secondary'}`}
              onClick={() => {
                setCreateType('main');
                setShowCreateForum(true);
              }}
            >
              创建主板块
            </button>
            <button
              className={`btn ${createType === 'sub' ? 'btn-primary' : 'btn-secondary'}`}
              onClick={() => {
                setCreateType('sub');
                setShowCreateForum(true);
              }}
            >
              创建子板块
            </button>
            {showCreateForum && (
              <button
                className="btn btn-secondary"
                onClick={() => {
                  setShowCreateForum(false);
                  setForumForm({ name: '', description: '', displayOrder: 0 });
                  setSelectedParentId(0);
                }}
              >
                取消
              </button>
            )}
          </div>

          {showCreateForum && (
            <div className="admin-form">
              {error && <div className="error">{error}</div>}
              {success && <div className="success">{success}</div>}
              <h3>{createType === 'main' ? '创建主板块' : '创建子板块'}</h3>
              <form onSubmit={handleCreateForum}>
                {createType === 'sub' && (
                  <div className="form-group">
                    <label>选择父板块</label>
                    <select
                      value={selectedParentId}
                      onChange={(e) => setSelectedParentId(Number(e.target.value))}
                      required
                    >
                      <option value={0}>请选择父板块</option>
                      {parentForums.map((forum) => (
                        <option key={forum.id} value={forum.id}>
                          {forum.name}
                        </option>
                      ))}
                    </select>
                  </div>
                )}
                <div className="form-group">
                  <label>板块名称</label>
                  <input
                    type="text"
                    value={forumForm.name}
                    onChange={(e) =>
                      setForumForm({ ...forumForm, name: e.target.value })
                    }
                    required
                    placeholder={createType === 'sub' ? '例如：Java代码板块' : '例如：代码板块'}
                  />
                </div>
                <div className="form-group">
                  <label>板块描述</label>
                  <textarea
                    value={forumForm.description}
                    onChange={(e) =>
                      setForumForm({ ...forumForm, description: e.target.value })
                    }
                    required
                  />
                </div>
                <div className="form-group">
                  <label>排序优先级</label>
                  <input
                    type="number"
                    value={forumForm.displayOrder}
                    onChange={(e) =>
                      setForumForm({
                        ...forumForm,
                        displayOrder: Number(e.target.value),
                      })
                    }
                    required
                  />
                </div>
                <button type="submit" className="btn btn-primary">
                  创建
                </button>
              </form>
            </div>
          )}
        </div>
      )}

      {activeTab === 'user' && (
        <div className="admin-content">
          {error && <div className="error">{error}</div>}
          {success && <div className="success">{success}</div>}

          <h3>创建用户 / 管理员</h3>
          <div className="admin-form">
            <div className="form-group">
              <label>用户名</label>
              <input
                type="text"
                value={userForm.userName}
                onChange={(e) => setUserForm({ ...userForm, userName: e.target.value })}
                minLength={4}
                maxLength={20}
                required
              />
            </div>
            <div className="form-group">
              <label>邮箱</label>
              <input
                type="email"
                value={userForm.email}
                onChange={(e) => setUserForm({ ...userForm, email: e.target.value })}
                required
              />
            </div>
            <div className="form-group">
              <label>密码</label>
              <input
                type="password"
                value={userForm.password}
                onChange={(e) => setUserForm({ ...userForm, password: e.target.value })}
                minLength={6}
                required
              />
            </div>
            <div className="admin-actions">
              <button className="btn btn-primary" onClick={() => handleCreateUser(false)}>
                创建用户
              </button>
              <button className="btn btn-secondary" onClick={() => handleCreateUser(true)}>
                创建管理员
              </button>
            </div>
          </div>

          <h3>查询 / 删除用户</h3>
          <div className="admin-form">
            <div className="form-row">
              <div className="form-group">
                <label>按ID查询</label>
                <input
                  type="number"
                  value={userSearchId}
                  onChange={(e) => setUserSearchId(e.target.value ? Number(e.target.value) : '')}
                  placeholder="用户ID"
                />
              </div>
              <div className="form-group">
                <label>按邮箱查询</label>
                <input
                  type="email"
                  value={userSearchEmail}
                  onChange={(e) => setUserSearchEmail(e.target.value)}
                  placeholder="user@example.com"
                />
              </div>
              <div className="form-group">
                <label>按用户名查询</label>
                <input
                  type="text"
                  value={userSearchName}
                  onChange={(e) => setUserSearchName(e.target.value)}
                  placeholder="用户名"
                />
              </div>
            </div>
            <div className="admin-actions">
              <button className="btn btn-primary" onClick={handleSearchUser}>
                查询
              </button>
              {userResult && (
                <button
                  className="btn btn-danger"
                  onClick={() => handleDeleteUser(userResult.userId)}
                >
                  删除该用户
                </button>
              )}
            </div>
            {userResult && (
              <div className="user-result">
                <p>ID: {userResult.userId}</p>
                <p>用户名: {userResult.userName}</p>
                <p>邮箱: {userResult.email}</p>
                <p>角色: {userResult.role}</p>
              </div>
            )}
          </div>
        </div>
      )}
    </div>
  );
};

export default AdminPanel;

