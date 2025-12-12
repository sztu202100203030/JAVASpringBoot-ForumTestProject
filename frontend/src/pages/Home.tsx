import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { forumApi } from '../api/forum';
import { ForumResponse } from '../types';
import './Home.css';

const Home: React.FC = () => {
  const [forums, setForums] = useState<ForumResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();

  useEffect(() => {
    loadForums();
  }, []);

  const loadForums = async () => {
    try {
      const response = await forumApi.getForums();
      if (response.success && response.data) {
        setForums(response.data);
      }
    } catch (error) {
      console.error('加载论坛列表失败:', error);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return <div>加载中...</div>;
  }

  return (
    <div>
      <h2>论坛板块</h2>
      <div className="forum-list">
        {forums.map((forum) => (
          <div
            key={forum.id}
            className="forum-item"
            onClick={() => navigate(`/forums/${forum.id}`)}
          >
            <h3>{forum.name}</h3>
            <p>{forum.description}</p>
            {forum.subForums && forum.subForums.length > 0 && (
              <div className="sub-forum-preview">
                <span className="sub-forum-label">子板块:</span>
                  {forum.subForums.map((sf) => (
                  <span
                    key={sf.id}
                    className="sub-forum-tag"
                    onClick={(e) => {
                      e.stopPropagation();
                      navigate(`/forums/${sf.id}`);
                    }}
                  >
                    {sf.name}
                  </span>
                ))}
              </div>
            )}
          </div>
        ))}
      </div>
    </div>
  );
};

export default Home;

