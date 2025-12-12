import React, { useEffect, useState } from 'react';
import { authApi } from '../api/auth';
import { userApi } from '../api/user';
import { LoginResponse, UserRequest } from '../types';
import './Profile.css';

const Profile: React.FC = () => {
  const [me, setMe] = useState<LoginResponse | null>(null);
  const [formData, setFormData] = useState<UserRequest>({
    userName: '',
    email: '',
    password: '',
  });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  useEffect(() => {
    loadProfile();
  }, []);

  const loadProfile = async () => {
    try {
      const res = await authApi.getCurrentUser();
      if (res.success && res.data) {
        setMe(res.data);
        setFormData({
          userName: res.data.userName,
          email: res.data.email,
          password: '',
        });
      }
    } catch (err: any) {
      setError(err.response?.data?.message || '加载个人信息失败');
    } finally {
      setLoading(false);
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!me) return;
    setError('');
    setSuccess('');
    try {
      const res = await userApi.updateUser(me.userId, formData);
      if (res.success && res.data) {
        setSuccess('更新成功');
        setMe({
          ...me,
          userName: res.data.userName,
          email: res.data.email,
        });
        // 如果更新密码，清空输入框
        setFormData((prev) => ({ ...prev, password: '' }));
      } else {
        setError(res.message || '更新失败');
      }
    } catch (err: any) {
      setError(err.response?.data?.message || '更新失败');
    }
  };

  if (loading) {
    return <div>加载中...</div>;
  }

  if (!me) {
    return <div>未获取到个人信息</div>;
  }

  return (
    <div className="profile-page">
      <h2>个人信息</h2>
      {error && <div className="error">{error}</div>}
      {success && <div className="success">{success}</div>}
      <form onSubmit={handleSubmit} className="profile-form">
        <div className="form-group">
          <label>用户名</label>
          <input
            type="text"
            value={formData.userName}
            onChange={(e) => setFormData({ ...formData, userName: e.target.value })}
            minLength={4}
            maxLength={20}
            required
          />
        </div>
        <div className="form-group">
          <label>邮箱</label>
          <input
            type="email"
            value={formData.email}
            onChange={(e) => setFormData({ ...formData, email: e.target.value })}
            required
          />
        </div>
        <div className="form-group">
          <label>密码（如需修改）</label>
          <input
            type="password"
            value={formData.password}
            onChange={(e) => setFormData({ ...formData, password: e.target.value })}
            minLength={6}
            placeholder="不修改请留空"
          />
        </div>
        <button type="submit" className="btn btn-primary">
          保存修改
        </button>
      </form>
    </div>
  );
};

export default Profile;

