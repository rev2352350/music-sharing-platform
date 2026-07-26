import { Outlet, useNavigate, Link } from 'react-router-dom'
import { Layout, Input, Avatar, Dropdown, Space, Badge } from 'antd'
import { SearchOutlined, UserOutlined, LogoutOutlined, SettingOutlined, CustomerServiceOutlined, MessageOutlined } from '@ant-design/icons'
import { useAuthStore, usePlayerStore } from '../store'
import PlayerBar from '../components/Player/PlayerBar'
import { useEffect, useState } from 'react'
import { messageApi, notificationApi } from '../api'

const { Header, Content, Footer } = Layout

export default function MainLayout() {
  const navigate = useNavigate()
  const { userInfo, isLoggedIn, logout, initFromStorage } = useAuthStore()
  const { currentMusic } = usePlayerStore()
  const [unreadTotal, setUnreadTotal] = useState(0)

  useEffect(() => {
    initFromStorage()
  }, [])

  useEffect(() => {
    if (isLoggedIn) {
      const fetchUnread = async () => {
        try {
          const [msgCount, notifCount]: any[] = await Promise.all([
            messageApi.getUnreadCount(),
            notificationApi.getUnreadCount()
          ])
          setUnreadTotal((msgCount || 0) + (notifCount || 0))
        } catch {}
      }
      fetchUnread()
      const timer = setInterval(fetchUnread, 30000)
      return () => clearInterval(timer)
    }
  }, [isLoggedIn])

  const handleSearch = (value: string) => {
    if (value.trim()) {
      navigate(`/search?q=${encodeURIComponent(value.trim())}`)
    }
  }

  const handleLogout = () => {
    logout()
    navigate('/login')
  }

  const userMenuItems = isLoggedIn ? [
    { key: 'profile', label: <Link to={`/user/${userInfo?.id}`}>个人主页</Link>, icon: <UserOutlined /> },
    { key: 'my', label: <Link to="/my">我的音乐</Link>, icon: <CustomerServiceOutlined /> },
    { key: 'messages', label: <Link to="/messages">消息中心</Link>, icon: <MessageOutlined /> },
    ...(userInfo?.role === 1 ? [{ key: 'admin', label: <Link to="/admin">管理后台</Link>, icon: <SettingOutlined /> }] : []),
    { type: 'divider' as const },
    { key: 'logout', label: '退出登录', icon: <LogoutOutlined />, danger: true },
  ] : []

  return (
    <Layout style={{ minHeight: '100vh' }}>
      <Header style={{
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'space-between',
        background: '#1a1a2e',
        padding: '0 24px',
        position: 'sticky',
        top: 0,
        zIndex: 100,
      }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: 32 }}>
          <Link to="/" style={{ color: '#fff', fontSize: 20, fontWeight: 700, textDecoration: 'none' }}>
            🎵 音乐平台
          </Link>
          <Space size={24}>
            <Link to="/" style={{ color: '#ddd', textDecoration: 'none' }}>首页</Link>
            <Link to="/community" style={{ color: '#ddd', textDecoration: 'none' }}>社区</Link>
            <Link to="/upload" style={{ color: '#ddd', textDecoration: 'none' }}>上传</Link>
          </Space>
        </div>

        <div style={{ display: 'flex', alignItems: 'center', gap: 16 }}>
          <Input.Search
            placeholder="搜索音乐、歌手..."
            allowClear
            onSearch={handleSearch}
            style={{ width: 280 }}
          />
          {isLoggedIn && (
            <Badge count={unreadTotal} size="small" offset={[-4, 4]}>
              <Link to="/messages">
                <MessageOutlined style={{ color: '#fff', fontSize: 18, cursor: 'pointer' }} />
              </Link>
            </Badge>
          )}
          {isLoggedIn ? (
            <Dropdown menu={{
              items: userMenuItems,
              onClick: ({ key }) => {
                if (key === 'logout') handleLogout()
              }
            }}>
              <Avatar
                src={userInfo?.avatar}
                icon={!userInfo?.avatar && <UserOutlined />}
                style={{ cursor: 'pointer', backgroundColor: '#ff4d4f' }}
              />
            </Dropdown>
          ) : (
            <Space>
              <Link to="/login" style={{ color: '#fff' }}>登录</Link>
              <Link to="/register" style={{ color: '#fff' }}>注册</Link>
            </Space>
          )}
        </div>
      </Header>

      <Content style={{ padding: currentMusic ? '0 0 80px 0' : '0' }}>
        <Outlet />
      </Content>

      {currentMusic && <PlayerBar />}

      <Footer style={{ textAlign: 'center', color: '#999', background: '#1a1a2e' }}>
        音乐共享平台 ©2026 教学演示项目 | 请勿用于商业用途
      </Footer>
    </Layout>
  )
}
