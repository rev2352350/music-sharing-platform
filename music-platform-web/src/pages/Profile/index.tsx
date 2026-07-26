import { useEffect, useState } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { Card, Tabs, List, Row, Col, Empty, Avatar, Tag, Space, Button, Input, message, Modal, Form } from 'antd'
import { UserOutlined, CustomerServiceOutlined, LikeOutlined, LikeFilled, MessageOutlined, EditOutlined, UserAddOutlined, TeamOutlined } from '@ant-design/icons'
import { userApi, postApi, friendApi, messageApi } from '../../api'
import { useAuthStore, usePlayerStore } from '../../store'

export default function Profile() {
  const { id } = useParams()
  const navigate = useNavigate()
  const { isLoggedIn, userInfo } = useAuthStore()
  const { play } = usePlayerStore()
  const [user, setUser] = useState<any>(null)
  const [playlists, setPlaylists] = useState<any[]>([])
  const [collections, setCollections] = useState<any[]>([])
  const [posts, setPosts] = useState<any[]>([])
  const [uploadedMusic, setUploadedMusic] = useState<any[]>([])
  const [friendStatus, setFriendStatus] = useState<number>(0)
  const [friends, setFriends] = useState<any[]>([])
  const [editOpen, setEditOpen] = useState(false)
  const [editForm] = Form.useForm()
  const [chatOpen, setChatOpen] = useState(false)
  const [chatMsg, setChatMsg] = useState('')

  const isMe = userInfo?.id === Number(id)

  useEffect(() => {
    if (!id) return
    userApi.getUser(Number(id)).then((data: any) => {
      setUser(data)
      editForm.setFieldsValue({ nickname: data.nickname, bio: data.bio })
    })
    userApi.getUserPlaylists(Number(id)).then((data: any) => setPlaylists(data?.list || []))
    userApi.getUserCollections(Number(id)).then((data: any) => setCollections(data?.list || []))
    userApi.getUserPosts(Number(id)).then((data: any) => setPosts(data?.list || []))
    userApi.getUserUploadedMusic(Number(id)).then((data: any) => setUploadedMusic(data?.list || []))
    friendApi.getFriendList().then((data: any) => setFriends(data || []))
    if (!isMe && isLoggedIn) {
      friendApi.getFriendStatus(Number(id)).then((data: any) => setFriendStatus(data))
    }
  }, [id])

  const handleEdit = async () => {
    try {
      const values = await editForm.validateFields()
      await userApi.updateProfile(values)
      message.success('修改成功')
      setEditOpen(false)
      userApi.getUser(Number(id)).then((data: any) => setUser(data))
    } catch {}
  }

  const handleAvatarUpload = async (file: File) => {
    try {
      await userApi.uploadAvatar(file)
      message.success('头像更新成功')
      userApi.getUser(Number(id)).then((data: any) => setUser(data))
    } catch {}
  }

  const handleAddFriend = async () => {
    try {
      await friendApi.sendRequest(Number(id))
      setFriendStatus(2)
      message.success('好友请求已发送')
    } catch {}
  }

  const handleStartChat = () => setChatOpen(true)

  const handleSendMsg = async () => {
    if (!chatMsg.trim()) return
    try {
      await messageApi.send(Number(id), chatMsg)
      setChatMsg('')
      setChatOpen(false)
      message.success('消息已发送')
      navigate('/messages')
    } catch {}
  }

  if (!user) return <div className="page-container"><Empty /></div>

  return (
    <div className="page-container">
      <Card style={{ marginBottom: 24 }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: 24 }}>
          <div style={{ position: 'relative' }}>
            <Avatar size={80} src={user.avatar} icon={<UserOutlined />} style={{ backgroundColor: '#ff4d4f' }} />
            {isMe && (
              <label style={{
                position: 'absolute', bottom: -4, right: -4, background: '#1890ff', color: '#fff',
                borderRadius: '50%', width: 24, height: 24, display: 'flex', alignItems: 'center',
                justifyContent: 'center', cursor: 'pointer', fontSize: 12
              }}>
                <EditOutlined />
                <input type="file" accept="image/*" style={{ display: 'none' }}
                  onChange={(e) => { const f = e.target.files?.[0]; if (f) handleAvatarUpload(f) }} />
              </label>
            )}
          </div>
          <div style={{ flex: 1 }}>
            <h1 style={{ fontSize: 24, marginBottom: 4 }}>{user.nickname}</h1>
            <p style={{ color: '#999' }}>@{user.username}</p>
            {user.bio && <p style={{ color: '#666' }}>{user.bio}</p>}
          </div>
          <Space>
            {isMe && <Button icon={<EditOutlined />} onClick={() => setEditOpen(true)}>编辑资料</Button>}
            {!isMe && friendStatus === 0 && (
              <Button type="primary" icon={<UserAddOutlined />} onClick={handleAddFriend}>加好友</Button>
            )}
            {!isMe && friendStatus === 2 && (
              <Button disabled>已申请</Button>
            )}
            {!isMe && friendStatus === 3 && (
              <Button disabled>对方已申请</Button>
            )}
            {!isMe && friendStatus === 1 && (
              <Button icon={<MessageOutlined />} onClick={handleStartChat}>发消息</Button>
            )}
          </Space>
        </div>
      </Card>

      <Tabs items={[
        {
          key: 'posts', label: `动态 (${posts.length})`,
          children: posts.length === 0 ? <Empty description="暂无动态" /> : (
            <List dataSource={posts} renderItem={(post: any) => (
              <Card style={{ marginBottom: 12 }}>
                <p>{post.content}</p>
                {post.musicTitle && (
                  <Card size="small" style={{ marginBottom: 12, background: '#f9f9f9', cursor: 'pointer' }}
                    onClick={() => navigate(`/music/${post.musicId}`)}>
                    <Space><CustomerServiceOutlined />{post.musicTitle} - {post.musicArtist}</Space>
                  </Card>
                )}
                <div style={{ color: '#999', fontSize: 12 }}>{post.createdAt}</div>
                <Space size={24} style={{ marginTop: 8 }}>
                  <span style={{ cursor: 'pointer', color: post.liked ? '#ff4d4f' : '#999' }}>
                    {post.liked ? <LikeFilled /> : <LikeOutlined />} {post.likeCount}
                  </span>
                  <span style={{ color: '#999' }}><MessageOutlined /> {post.commentCount}</span>
                </Space>
              </Card>
            )} />
          )
        },
        {
          key: 'uploaded', label: `上传的歌曲 (${uploadedMusic.length})`,
          children: uploadedMusic.length === 0 ? <Empty description="暂无上传的歌曲" /> : (
            <Row gutter={[16, 16]}>
              {uploadedMusic.map((m: any) => (
                <Col key={m.id} xs={12} sm={8} md={6} lg={4}>
                  <div className="music-card" onClick={() => navigate(`/music/${m.id}`)}>
                    <img className="cover" src={m.coverUrl || '/default-cover.png'} alt={m.title} />
                    <div className="info"><div className="title">{m.title}</div><div className="artist">{m.artist}</div></div>
                  </div>
                </Col>
              ))}
            </Row>
          )
        },
        {
          key: 'friends', label: `好友 (${friends.length})`,
          children: friends.length === 0 ? <Empty description="暂无好友" /> : (
            <Row gutter={[16, 16]}>
              {friends.map((f: any) => (
                <Col key={f.id} xs={12} sm={8} md={6}>
                  <Card hoverable size="small" onClick={() => navigate(`/user/${f.id}`)}>
                    <Card.Meta avatar={<Avatar src={f.avatar} icon={<UserOutlined />} />} title={f.nickname} description={`@${f.username}`} />
                  </Card>
                </Col>
              ))}
            </Row>
          )
        },
        {
          key: 'playlists', label: '歌单',
          children: playlists.length === 0 ? <Empty description="暂无公开歌单" /> : (
            <Row gutter={[16, 16]}>
              {playlists.map((p: any) => (
                <Col key={p.id} xs={12} sm={8} md={6}>
                  <Card hoverable size="small" onClick={() => navigate(`/playlist/${p.id}`)}>
                    <Card.Meta title={p.name} description={`${p.musicCount || 0} 首`} />
                    {p.isPublic === 0 && <Tag color="orange" style={{ marginTop: 4 }}>私密</Tag>}
                  </Card>
                </Col>
              ))}
            </Row>
          )
        },
        {
          key: 'collections', label: '收藏',
          children: collections.length === 0 ? <Empty description="暂无收藏" /> : (
            <Row gutter={[16, 16]}>
              {collections.map((m: any) => (
                <Col key={m.id} xs={12} sm={8} md={6} lg={4}>
                  <div className="music-card" onClick={() => navigate(`/music/${m.id}`)}>
                    <img className="cover" src={m.coverUrl || '/default-cover.png'} alt={m.title} />
                    <div className="info"><div className="title">{m.title}</div><div className="artist">{m.artist}</div></div>
                  </div>
                </Col>
              ))}
            </Row>
          )
        }
      ]} />

      <Modal title="编辑资料" open={editOpen} onOk={handleEdit} onCancel={() => setEditOpen(false)}>
        <Form form={editForm} layout="vertical">
          <Form.Item name="nickname" label="昵称" rules={[{ required: true, message: '请输入昵称' }]}>
            <Input />
          </Form.Item>
          <Form.Item name="bio" label="简介">
            <Input.TextArea rows={3} maxLength={200} />
          </Form.Item>
        </Form>
      </Modal>

      <Modal title={`发消息给 ${user.nickname}`} open={chatOpen} onOk={handleSendMsg} onCancel={() => setChatOpen(false)}>
        <Input.TextArea rows={4} value={chatMsg} onChange={(e) => setChatMsg(e.target.value)} placeholder="输入消息..." maxLength={500} />
      </Modal>
    </div>
  )
}
