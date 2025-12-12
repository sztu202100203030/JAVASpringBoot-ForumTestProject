import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { forumApi } from '../api/forum';
import { postApi } from '../api/post';
import { ForumResponse, PostListResponse } from '../types';
import './ForumDetail.css';

const ForumDetail: React.FC = () => {
  const { forumId } = useParams<{ forumId: string }>();
  const [forum, setForum] = useState<ForumResponse | null>(null);
  const [subForums, setSubForums] = useState<ForumResponse[]>([]);
  const [posts, setPosts] = useState<PostListResponse[]>([]);
  const [filteredPosts, setFilteredPosts] = useState<PostListResponse[]>([]);
  const [search, setSearch] = useState('');
  const [loading, setLoading] = useState(true);
  const [isParentForum, setIsParentForum] = useState(false);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const pageSize = 10;
  const navigate = useNavigate();

  useEffect(() => {
    if (forumId) {
      loadForum();
      loadPosts(0);
    }
  }, [forumId]);

  const loadForum = async () => {
    try {
      const response = await forumApi.getForumById(Number(forumId));
      if (response.success && response.data) {
        setForum(response.data);
        // 检查是否是父板块（没有parentForumId）
        setIsParentForum(!response.data.parentForumId);
        // 如果是父板块，加载子板块列表
        if (!response.data.parentForumId) {
          loadSubForums();
        }
      }
    } catch (error) {
      console.error('加载板块失败:', error);
    }
  };

  const loadSubForums = async () => {
    try {
      const response = await forumApi.getSubForums(Number(forumId));
      if (response.success && response.data) {
        setSubForums(response.data);
      }
    } catch (error) {
      console.error('加载子板块失败:', error);
    }
  };

  const loadPosts = async (targetPage: number) => {
    try {
      const response = await postApi.getForumPosts(Number(forumId), targetPage, pageSize);
      if (response.success && response.data) {
        setPosts(response.data.content);
        setFilteredPosts(response.data.content);
        setPage(response.data.page);
        setTotalPages(response.data.totalPages);
      }
    } catch (error) {
      console.error('加载帖子失败:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleSearch = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!search.trim()) {
      setFilteredPosts(posts);
      return;
    }
    try {
      const res = await postApi.searchPosts(search);
      if (res.success && res.data) {
        const list = res.data.filter((p) => p.forumId === Number(forumId));
        setFilteredPosts(list);
      }
    } catch (err) {
      console.error('搜索失败', err);
    }
  };

  const clearSearch = () => {
    setSearch('');
    setFilteredPosts(posts);
  };

  const handlePageChange = (target: number) => {
    if (target === page) return;
    loadPosts(target);
  };

  if (loading) {
    return <div>加载中...</div>;
  }

  return (
    <div>
      {forum && (
        <div className="forum-header">
          {forum.parentForumId && (
            <div className="forum-breadcrumb">
              <span onClick={() => navigate(`/forums/${forum.parentForumId}`)}>
                返回父板块
              </span>
            </div>
          )}
          <h2>{forum.name}</h2>
          <p>{forum.description}</p>
        </div>
      )}

      {/* 如果是父板块，显示子板块列表 */}
      {isParentForum && subForums.length > 0 && (
        <div className="sub-forums-section">
          <h3>子板块</h3>
          <div className="sub-forum-list">
            {subForums.map((subForum) => (
              <div
                key={subForum.id}
                className="sub-forum-item"
                onClick={() => navigate(`/forums/${subForum.id}`)}
              >
                <h4>{subForum.name}</h4>
                <p>{subForum.description}</p>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* 帖子列表 */}
      <div className="posts-section">
        <h3>帖子列表</h3>
        <form className="search-bar" onSubmit={handleSearch}>
          <input
            type="text"
            placeholder="按标题或ID搜索帖子"
            value={search}
            onChange={(e) => setSearch(e.target.value)}
          />
          <button type="submit" className="btn btn-primary">搜索</button>
          <button type="button" className="btn btn-secondary" onClick={clearSearch}>清空</button>
        </form>
        <div className="post-list">
          {filteredPosts.length === 0 ? (
            <div className="empty-state">暂无帖子</div>
          ) : (
            filteredPosts.map((post) => (
              <div
                key={post.id}
                className="post-item"
                onClick={() => navigate(`/posts/${post.id}`)}
              >
                <h3>{post.title}</h3>
                <div className="post-meta">
                  <span>作者: {post.authorName}</span>
                  <span>浏览量: {post.viewCount}</span>
                    {post.commentCount !== undefined && <span>评论: {post.commentCount}</span>}
                </div>
              </div>
            ))
          )}
        </div>
        {/* 仅在未搜索时展示分页 */}
        {!search && totalPages > 1 && (
          <div className="pagination">
            {Array.from({ length: totalPages }, (_, idx) => (
              <button
                key={idx}
                className={idx === page ? 'page-btn active' : 'page-btn'}
                onClick={() => handlePageChange(idx)}
              >
                {idx + 1}
              </button>
            ))}
          </div>
        )}
      </div>
    </div>
  );
};

export default ForumDetail;

