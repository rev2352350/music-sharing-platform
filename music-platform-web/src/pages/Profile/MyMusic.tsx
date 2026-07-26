import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { Card, Tabs, Row, Col, Empty, message } from 'antd'
import { userApi } from '../../api'
import { useAuthStore } from '../../store'

export default function MyMusic() {
  const navigate = useNavigate()
  const { isLoggedIn, userInfo } = useAuthStore()
  const [playlists, setPlaylists] = useState<any[]>([])
  const [downloads, setDownloads] = useState<any[]>([])

  useEffect(() => {
    if (!isLoggedIn) { navigate('/login'); return }
    if (!userInfo) return
    userApi.getUserPlaylists(userInfo.id).then((data: any) => setPlaylists(data?.list || []))
    userApi.getMyDownloads().then((data: any) => setDownloads(data?.list || []))
  }, [isLoggedIn, userInfo])

  return (
    <div className="page-container">
      <h2 style={{ marginBottom: 24 }}>我的音乐</h2>
      <Tabs items={[
        {
          key: 'playlists',
          label: '我的歌单',
          children: (
            <Row gutter={[16, 16]}>
              {playlists.map((p: any) => (
                <Col key={p.id} xs={12} sm={8} md={6}>
                  <Card hoverable size="small" onClick={() => navigate(`/playlist/${p.id}`)}>
                    <Card.Meta title={p.name} description={`${p.musicCount || 0} 首`} />
                  </Card>
                </Col>
              ))}
              <Col xs={12} sm={8} md={6}>
                <Card hoverable size="small" onClick={() => navigate('/playlist/edit')} style={{ textAlign: 'center', color: '#999' }}>
                  + 创建新歌单
                </Card>
              </Col>
            </Row>
          )
        },
        {
          key: 'downloads',
          label: '下载的歌（仅自己可见）',
          children: downloads.length === 0 ? <Empty description="暂无下载" /> : (
            <Row gutter={[16, 16]}>
              {downloads.map((m: any) => (
                <Col key={m.id} xs={12} sm={8} md={6} lg={4}>
                  <div className="music-card" onClick={() => navigate(`/music/${m.id}`)}>
                    <img className="cover" src={m.coverUrl || '/default-cover.png'} alt={m.title} />
                    <div className="info">
                      <div className="title">{m.title}</div>
                      <div className="artist">{m.artist}</div>
                    </div>
                  </div>
                </Col>
              ))}
            </Row>
          )
        }
      ]} />
    </div>
  )
}
