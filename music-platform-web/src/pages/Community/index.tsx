import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { Card, List, Avatar, Button, Input, Space, Empty, message, Divider, Select, Modal } from 'antd'
import { LikeOutlined, LikeFilled, MessageOutlined, CustomerServiceOutlined, UserOutlined } from '@ant-design/icons'
import { postApi, musicApi } from '../../api'
import { useAuthStore, usePlayerStore } from '../../store'

export default function Community() {
  const navigate = useNavigate()
  const { isLoggedIn, userInfo } = useAuthStore()
  const { play } = usePlayerStore()
  const [posts, setPosts] = useState<any[]>([])
  const [total, setTotal] = useState(0)
  const [pageNum, setPageNum] = useState(1)
  const [newPostContent, setNewPostContent] = useState('')
  const [expandedComments, setExpandedComments] = useState<Record<number, boolean>>({})
  const [commentsMap, setCommentsMap] = useState<Record<number, any[]>>({})
  const [commentTextMap, setCommentTextMap] = useState<Record<number, string>>({})
  const [selectedMusicId, setSelectedMusicId] = useState<number | null>(null)
  const [musicSearchResults, setMusicSearchResults] = useState<any[]>([])
  const [musicSearchKeyword, setMusicSearchKeyword] = useState('')

  useEffect(() => {
    loadPosts()
  }, [pageNum])

  const loadPosts = async () => {
    const data: any = await postApi.getList(pageNum, 20)
    setPosts(data?.list || [])
    setTotal(data?.total || 0)
  }

  const handlePost = async () => {
    if (!isLoggedIn) { navigate('/login'); return }
    if (!newPostContent.trim()) return
    try {
      await postApi.create({ content: newPostContent, musicId: selectedMusicId || undefined })
      setNewPostContent('')
      setSelectedMusicId(null)
      setMusicSearchResults([])
      setMusicSearchKeyword('')
      message.success('发布成功')
      loadPosts()
    } catch {}
  }

  const handleMusicSearch = async (keyword: string) => {
    setMusicSearchKeyword(keyword)
    if (!keyword.trim()) { setMusicSearchResults([]); return }
    try {
      const data: any = await musicApi.search({ keyword, pageSize: 10 })
      setMusicSearchResults(data?.list || [])
    } catch {}
  }

  const handleLike = async (postId: number) => {
    if (!isLoggedIn) { navigate('/login'); return }
    try {
      await postApi.like(postId)
      loadPosts()
    } catch {}
  }

  const toggleComments = async (postId: number) => {
    if (expandedComments[postId]) {
      setExpandedComments(prev => ({ ...prev, [postId]: false }))
      return
    }
    try {
      const data: any = await postApi.getComments(postId, 1, 50)
      setCommentsMap(prev => ({ ...prev, [postId]: data?.list || [] }))
      setExpandedComments(prev => ({ ...prev, [postId]: true }))
    } catch {}
  }

  const handleComment = async (postId: number) => {
    if (!isLoggedIn) { navigate('/login'); return }
    const text = commentTextMap[postId]
    if (!text?.trim()) return
    try {
      await postApi.addComment(postId, { content: text })
      setCommentTextMap(prev => ({ ...prev, [postId]: '' }))
      message.success('评论成功')
      const data: any = await postApi.getComments(postId, 1, 50)
      setCommentsMap(prev => ({ ...prev, [postId]: data?.list || [] }))
      loadPosts()
    } catch {}
  }

  return (
    <div className="page-container">
      <h2 style={{ marginBottom: 24 }}>社区动态</h2>

      {isLoggedIn && (
        <Card style={{ marginBottom: 24 }}>
          <Input.TextArea
            value={newPostContent}
            onChange={(e) => setNewPostContent(e.target.value)}
            placeholder="分享你的音乐心情..."
            rows={3}
            maxLength={2000}
          />
          <div style={{ marginTop: 8 }}>
            <Select
              showSearch
              style={{ width: '100%' }}
              placeholder="选择要分享的歌曲（可选）"
              value={selectedMusicId}
              onChange={setSelectedMusicId}
              onSearch={handleMusicSearch}
              filterOption={false}
              allowClear
              notFoundContent={musicSearchKeyword ? '未找到歌曲' : '输入关键词搜索歌曲'}
            >
              {musicSearchResults.map((m: any) => (
                <Select.Option key={m.id} value={m.id}>
                  <CustomerServiceOutlined style={{ marginRight: 6 }} />{m.title} - {m.artist}
                </Select.Option>
              ))}
            </Select>
          </div>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginTop: 8 }}>
            <span style={{ color: '#999', fontSize: 12 }}>{newPostContent.length}/2000</span>
            <Button type="primary" onClick={handlePost}>发布动态</Button>
          </div>
        </Card>
      )}

      <List
        dataSource={posts}
        locale={{ emptyText: <Empty description="暂无动态" /> }}
        renderItem={(post: any) => (
          <Card style={{ marginBottom: 12 }}>
            <div style={{ display: 'flex', gap: 12 }}>
              <Avatar
                src={post.avatar}
                icon={<UserOutlined />}
                style={{ cursor: 'pointer' }}
                onClick={() => navigate(`/user/${post.userId}`)}
              />
              <div style={{ flex: 1 }}>
                <div style={{ marginBottom: 8 }}>
                  <span
                    style={{ fontWeight: 600, cursor: 'pointer', color: '#1890ff' }}
                    onClick={() => navigate(`/user/${post.userId}`)}
                  >
                    {post.username}
                  </span>
                  <span style={{ color: '#999', marginLeft: 8, fontSize: 13 }}>{post.createdAt}</span>
                </div>
                <p style={{ marginBottom: 12 }}>{post.content}</p>

                {post.musicTitle && (
                  <Card size="small" style={{ marginBottom: 12, background: '#f9f9f9', cursor: 'pointer' }}
                    onClick={() => navigate(`/music/${post.musicId}`)}>
                    <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                      <CustomerServiceOutlined />
                      <span>{post.musicTitle} - {post.musicArtist}</span>
                    </div>
                  </Card>
                )}

                <Space size={24}>
                  <span
                    style={{ cursor: 'pointer', color: post.liked ? '#ff4d4f' : '#999', fontSize: 14, userSelect: 'none' }}
                    onClick={() => handleLike(post.id)}
                  >
                    {post.liked ? <LikeFilled /> : <LikeOutlined />} {post.likeCount}
                  </span>
                  <span
                    style={{ cursor: 'pointer', color: expandedComments[post.id] ? '#1890ff' : '#999', fontSize: 14, userSelect: 'none' }}
                    onClick={() => toggleComments(post.id)}
                  >
                    <MessageOutlined /> {post.commentCount}
                  </span>
                </Space>

                {expandedComments[post.id] && (
                  <div style={{ marginTop: 12, paddingLeft: 8, borderLeft: '2px solid #f0f0f0' }}>
                    {(commentsMap[post.id] || []).length === 0 ? (
                      <div style={{ color: '#999', fontSize: 13, padding: '8px 0' }}>暂无评论</div>
                    ) : (
                      (commentsMap[post.id] || []).map((c: any) => (
                        <div key={c.id} style={{ padding: '8px 0' }}>
                          <div>
                            <span
                              style={{ fontWeight: 500, cursor: 'pointer', color: '#1890ff', fontSize: 13 }}
                              onClick={() => navigate(`/user/${c.userId}`)}
                            >
                              {c.username || '用户'}
                            </span>
                            <span style={{ color: '#999', marginLeft: 8, fontSize: 12 }}>{c.createdAt}</span>
                          </div>
                          <div style={{ color: '#333', fontSize: 13, marginTop: 2 }}>{c.content}</div>
                        </div>
                      ))
                    )}
                    {isLoggedIn && (
                      <div style={{ display: 'flex', gap: 8, marginTop: 8 }}>
                        <Input
                          size="small"
                          value={commentTextMap[post.id] || ''}
                          onChange={(e) => setCommentTextMap(prev => ({ ...prev, [post.id]: e.target.value }))}
                          placeholder="写下你的评论..."
                          onPressEnter={() => handleComment(post.id)}
                        />
                        <Button size="small" type="primary" onClick={() => handleComment(post.id)}>发送</Button>
                      </div>
                    )}
                  </div>
                )}
              </div>
            </div>
          </Card>
        )}
      />

      {total > 20 && (
        <div style={{ textAlign: 'center', marginTop: 16 }}>
          <Button onClick={() => setPageNum(pageNum + 1)}>加载更多</Button>
        </div>
      )}
    </div>
  )
}
