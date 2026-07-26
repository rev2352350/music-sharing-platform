import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { Card, Tabs, List, Avatar, Button, Badge, Empty, Space, Input, message } from 'antd'
import { UserOutlined, MessageOutlined, BellOutlined, TeamOutlined, SendOutlined } from '@ant-design/icons'
import { friendApi, messageApi, notificationApi } from '../../api'
import { useAuthStore } from '../../store'

export default function Messages() {
  const navigate = useNavigate()
  const { isLoggedIn } = useAuthStore()
  const [activeTab, setActiveTab] = useState('chats')
  const [chats, setChats] = useState<any[]>([])
  const [notifications, setNotifications] = useState<any[]>([])
  const [pendingRequests, setPendingRequests] = useState<any[]>([])
  const [friends, setFriends] = useState<any[]>([])
  const [chatOpen, setChatOpen] = useState(false)
  const [chatFriendId, setChatFriendId] = useState<number>(0)
  const [chatFriendName, setChatFriendName] = useState('')
  const [chatMessages, setChatMessages] = useState<any[]>([])
  const [chatInput, setChatInput] = useState('')

  useEffect(() => {
    loadData()
  }, [])

  const loadData = async () => {
    messageApi.getChatList().then((data: any) => setChats(data || []))
    notificationApi.getList(1, 50).then((data: any) => setNotifications(Array.isArray(data) ? data : []))
    friendApi.getPendingRequests().then((data: any) => setPendingRequests(data || []))
    friendApi.getFriendList().then((data: any) => setFriends(data || []))
  }

  const handleAccept = async (id: number) => {
    try { await friendApi.acceptRequest(id); message.success('已通过'); loadData() } catch {}
  }

  const handleReject = async (id: number) => {
    try { await friendApi.rejectRequest(id); message.success('已拒绝'); loadData() } catch {}
  }

  const openChat = async (friendId: number, friendName: string) => {
    setChatFriendId(friendId)
    setChatFriendName(friendName)
    const data: any = await messageApi.getChatMessages(friendId)
    setChatMessages((data || []).reverse())
    setChatOpen(true)
  }

  const handleSend = async () => {
    if (!chatInput.trim()) return
    try {
      await messageApi.send(chatFriendId, chatInput)
      setChatInput('')
      const data: any = await messageApi.getChatMessages(chatFriendId)
      setChatMessages((data || []).reverse())
    } catch {}
  }

  const handleMarkRead = async () => {
    try { await notificationApi.markAllRead(); loadData() } catch {}
  }

  if (!isLoggedIn) { navigate('/login'); return null }

  return (
    <div className="page-container">
      <h2 style={{ marginBottom: 24 }}>消息中心</h2>

      <Tabs activeKey={activeTab} onChange={setActiveTab} items={[
        {
          key: 'chats', label: <span><MessageOutlined /> 私聊 {chats.filter(c => c.unreadCount > 0).length > 0 && <Badge count={chats.filter(c => c.unreadCount > 0).length} size="small" />}</span>,
          children: chats.length === 0 ? <Empty description="暂无聊天" /> : (
            <List dataSource={chats} renderItem={(chat: any) => (
              <List.Item style={{ cursor: 'pointer' }} onClick={() => openChat(chat.friendId, chat.friendName)}>
                <List.Item.Meta
                  avatar={<Badge count={chat.unreadCount} offset={[-4, 0]}><Avatar src={chat.friendAvatar} icon={<UserOutlined />} /></Badge>}
                  title={chat.friendName}
                  description={<div style={{ overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap', maxWidth: 400 }}>{chat.lastMessage}</div>}
                />
                <span style={{ color: '#999', fontSize: 12 }}>{chat.lastTime?.substring(5, 16)}</span>
              </List.Item>
            )} />
          )
        },
        {
          key: 'notifications', label: <span><BellOutlined /> 通知 {notifications.filter(n => !n.isRead).length > 0 && <Badge count={notifications.filter(n => !n.isRead).length} size="small" />}</span>,
          children: (
            <>
              {notifications.length > 0 && <div style={{ textAlign: 'right', marginBottom: 12 }}><Button size="small" onClick={handleMarkRead}>全部已读</Button></div>}
              {notifications.length === 0 ? <Empty description="暂无通知" /> : (
                <List dataSource={notifications} renderItem={(n: any) => (
                  <List.Item style={{ background: n.isRead ? '#fff' : '#f0f5ff', padding: '8px 12px', borderRadius: 4 }}>
                    <List.Item.Meta
                      avatar={<Avatar src={n.fromUserAvatar} icon={<UserOutlined />} />}
                      title={<span style={{ fontWeight: n.isRead ? 400 : 600 }}>{n.content}</span>}
                      description={<span style={{ fontSize: 12, color: '#999' }}>{n.createdAt}</span>}
                    />
                  </List.Item>
                )} />
              )}
            </>
          )
        },
        {
          key: 'friends', label: <span><TeamOutlined /> 好友请求 {pendingRequests.length > 0 && <Badge count={pendingRequests.length} size="small" />}</span>,
          children: (
            <>
              {pendingRequests.length > 0 && (
                <div style={{ marginBottom: 16 }}>
                  <h4>待处理请求</h4>
                  <List dataSource={pendingRequests} renderItem={(req: any) => (
                    <List.Item actions={[
                      <Button type="primary" size="small" onClick={() => handleAccept(req.id)}>通过</Button>,
                      <Button size="small" onClick={() => handleReject(req.id)}>拒绝</Button>
                    ]}>
                      <List.Item.Meta avatar={<Avatar icon={<UserOutlined />} />} title={`用户 ${req.userId}`} description={req.createdAt} />
                    </List.Item>
                  )} />
                </div>
              )}
              <h4>我的好友 ({friends.length})</h4>
              {friends.length === 0 ? <Empty description="暂无好友" /> : (
                <List dataSource={friends} renderItem={(f: any) => (
                  <List.Item actions={[<Button size="small" icon={<MessageOutlined />} onClick={() => openChat(f.id, f.nickname)}>发消息</Button>]}>
                    <List.Item.Meta
                      avatar={<Avatar src={f.avatar} icon={<UserOutlined />} style={{ cursor: 'pointer' }} onClick={() => navigate(`/user/${f.id}`)} />}
                      title={<span style={{ cursor: 'pointer' }} onClick={() => navigate(`/user/${f.id}`)}>{f.nickname}</span>}
                      description={`@${f.username}`}
                    />
                  </List.Item>
                )} />
              )}
            </>
          )
        }
      ]} />

      {chatOpen && (
        <div style={{
          position: 'fixed', bottom: 80, right: 24, width: 400, maxHeight: 500, zIndex: 1001,
          boxShadow: '0 4px 12px rgba(0,0,0,0.15)', background: '#fff', borderRadius: 8, overflow: 'hidden'
        }}>
          <div style={{ padding: '12px 16px', background: '#1a1a2e', color: '#fff', fontWeight: 600, display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
            <span>与 {chatFriendName} 的对话</span>
            <Button size="small" type="text" style={{ color: '#fff' }} onClick={() => setChatOpen(false)}>✕</Button>
          </div>
          <div style={{ height: 300, overflowY: 'auto', padding: 12, background: '#f5f5f5' }}>
            {chatMessages.map((msg: any) => (
              <div key={msg.id} style={{
                display: 'flex', justifyContent: msg.senderId === chatFriendId ? 'flex-start' : 'flex-end', marginBottom: 8
              }}>
                <div style={{
                  maxWidth: '70%', padding: '8px 12px', borderRadius: 8,
                  background: msg.senderId === chatFriendId ? '#fff' : '#1890ff', color: msg.senderId === chatFriendId ? '#333' : '#fff'
                }}>
                  {msg.content}
                  <div style={{ fontSize: 10, opacity: 0.7, marginTop: 4 }}>{msg.createdAt?.substring(11, 16)}</div>
                </div>
              </div>
            ))}
          </div>
          <div style={{ padding: 8, borderTop: '1px solid #f0f0f0' }}>
            <Space.Compact style={{ width: '100%' }}>
              <Input value={chatInput} onChange={(e) => setChatInput(e.target.value)}
                placeholder="输入消息..." onPressEnter={handleSend} />
              <Button type="primary" onClick={handleSend}>发送</Button>
            </Space.Compact>
          </div>
        </div>
      )}
    </div>
  )
}
