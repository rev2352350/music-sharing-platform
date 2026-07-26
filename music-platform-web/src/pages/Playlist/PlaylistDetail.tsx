import { useEffect, useState } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { Card, Button, List, Empty, message } from 'antd'
import { PlayCircleOutlined, HeartOutlined } from '@ant-design/icons'
import { playlistApi } from '../../api'
import { usePlayerStore, useAuthStore } from '../../store'

export default function PlaylistDetail() {
  const { id } = useParams()
  const navigate = useNavigate()
  const { play } = usePlayerStore()
  const { isLoggedIn, userInfo } = useAuthStore()
  const [playlist, setPlaylist] = useState<any>(null)

  useEffect(() => {
    if (!id) return
    playlistApi.getDetail(Number(id)).then((data: any) => setPlaylist(data)).catch(() => {
      message.error('无法查看该歌单')
      navigate(-1)
    })
  }, [id])

  if (!playlist) return <div className="page-container"><Empty /></div>

  const isOwner = isLoggedIn && userInfo?.id === playlist.userId

  return (
    <div className="page-container">
      <Card>
        <div style={{ display: 'flex', gap: 24, marginBottom: 24 }}>
          <img src={playlist.coverUrl || '/default-cover.png'} alt={playlist.name}
            style={{ width: 180, height: 180, borderRadius: 8, objectFit: 'cover', background: '#eee' }} />
          <div>
            <h1 style={{ fontSize: 24, marginBottom: 8 }}>{playlist.name}</h1>
            <p style={{ color: '#666' }}>创建者：{playlist.username}</p>
            {playlist.description && <p style={{ color: '#999' }}>{playlist.description}</p>}
            <p style={{ color: '#999', fontSize: 13 }}>
              {playlist.musicCount} 首歌曲 | {playlist.isPublic ? '公开' : '私密'}
            </p>
            {isOwner && (
              <Button onClick={() => navigate(`/playlist/edit/${id}`)} style={{ marginTop: 8 }}>编辑歌单</Button>
            )}
          </div>
        </div>

        <List
          dataSource={playlist.musics || []}
          locale={{ emptyText: <Empty description="歌单暂无歌曲" /> }}
          renderItem={(m: any, idx: number) => (
            <List.Item
              actions={[
                <PlayCircleOutlined key="play" onClick={() => play(m)} style={{ fontSize: 18, cursor: 'pointer' }} />,
              ]}
              style={{ cursor: 'pointer' }}
              onClick={() => navigate(`/music/${m.id}`)}
            >
              <List.Item.Meta
                avatar={<span style={{ width: 24, textAlign: 'center', color: '#999' }}>{idx + 1}</span>}
                title={m.title}
                description={`${m.artist} ${m.album ? '· ' + m.album : ''}`}
              />
            </List.Item>
          )}
        />
      </Card>
    </div>
  )
}
