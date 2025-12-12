import React from 'react';
import { Outlet, Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import './Layout.css';

const Layout: React.FC = () => {
  const { user, logout, isAdmin } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <div>
      <header className="header">
        <Link to="/" style={{ textDecoration: 'none' }}>
          <h1>论坛系统</h1>
        </Link>
        <div className="header-actions">
          <span>欢迎, {user?.userName}</span>
          {isAdmin && (
            <Link to="/admin" className="btn btn-secondary">
              管理面板
            </Link>
          )}
          <Link to="/profile" className="btn btn-secondary">
            个人信息
          </Link>
          <Link to="/my-posts" className="btn btn-secondary">
            我的帖子
          </Link>
          <Link to="/create-post" className="btn btn-primary">
            发帖
          </Link>
          <button onClick={handleLogout} className="btn btn-danger">
            退出
          </button>
        </div>
      </header>
      <main className="container">
        <Outlet />
      </main>
    </div>
  );
};

export default Layout;

