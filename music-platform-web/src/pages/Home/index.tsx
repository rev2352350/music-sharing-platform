import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { Carousel, Card, Tag, Row, Col, Typography } from 'antd'
import { PlayCircleOutlined } from '@ant-design/icons'
import { recommendApi, commonApi, musicApi } from '../../api'
import { usePlayerStore } from '../../store'

const { Title, Text } = Typography

interface MusicItem {
  id: number
  title: string
  artist: string
  coverUrl: string
  playCount: number
  avgScore: number
}

export default function Home() {
  const navigate = useNavigate()
  const { play } = usePlayerStore()
  const [hotMusic, setHotMusic] = useState<MusicItem[]>([])
  const [newMusic, setNewMusic] = useState<MusicItem[]>([])
  const [categories, setCategories] = useState<any[]>([])

  useEffect(() => {
    recommendApi.hot(12).then((data: any) => setHotMusic(data?.list || data || []))
    recommendApi.new(12).then((data: any) => setNewMusic(data?.list || data || []))
    commonApi.getCategories().then((data: any) => setCategories(data || []))
  }, [])

  const renderMusicGrid = (list: MusicItem[]) => (
    <div className="music-grid">
      {list.map((m) => (
        <div key={m.id} className="music-card" onClick={() => navigate(`/music/${m.id}`)}>
          <div style={{ position: 'relative' }}>
            <img className="cover" src={m.coverUrl || '/default-cover.png'} alt={m.title} />
            <PlayCircleOutlined
              style={{
                position: 'absolute', right: 8, bottom: 8, fontSize: 28, color: '#fff',
                background: 'rgba(0,0,0,0.5)', borderRadius: '50%', cursor: 'pointer'
              }}
              onClick={(e) => { e.stopPropagation(); play(m as any) }}
            />
          </div>
          <div className="info">
            <div className="title">{m.title}</div>
            <div className="artist">{m.artist}</div>
          </div>
        </div>
      ))}
    </div>
  )

  return (
    <div className="page-container">
      <Carousel autoplay style={{ marginBottom: 32, borderRadius: 8, overflow: 'hidden' }}>
        {hotMusic.slice(0, 5).map((m) => (
          <div key={m.id}>
            <div style={{
              height: 300, background: `linear-gradient(135deg, #1a1a2e, #16213e)`,
              display: 'flex', alignItems: 'center', justifyContent: 'center',
              cursor: 'pointer', padding: '0 60px'
            }} onClick={() => navigate(`/music/${m.id}`)}>
              <div style={{ textAlign: 'center', color: '#fff' }}>
                <Title level={2} style={{ color: '#fff', marginBottom: 8 }}>{m.title}</Title>
                <Text style={{ color: '#ccc', fontSize: 18 }}>{m.artist}</Text>
              </div>
            </div>
          </div>
        ))}
      </Carousel>

      <div style={{ marginBottom: 40 }}>
        <div className="section-title">
          <span>🔥 热门推荐</span>
          <a onClick={() => navigate('/search?sort=hot')} style={{ fontSize: 14 }}>查看更多</a>
        </div>
        {renderMusicGrid(hotMusic)}
      </div>

      <div style={{ marginBottom: 40 }}>
        <div className="section-title">
          <span>🆕 最新上传</span>
          <a onClick={() => navigate('/search?sort=new')} style={{ fontSize: 14 }}>查看更多</a>
        </div>
        {renderMusicGrid(newMusic)}
      </div>

      <div style={{ marginBottom: 40 }}>
        <div className="section-title"><span>📂 按类型发现</span></div>
        <Row gutter={[16, 16]}>
          {categories.map((cat) => (
            <Col key={cat.id} xs={8} sm={6} md={4} lg={3}>
              <Card
                hoverable
                size="small"
                style={{ textAlign: 'center' }}
                onClick={() => navigate(`/search?categoryId=${cat.id}`)}
              >
                {cat.name}
              </Card>
            </Col>
          ))}
        </Row>
      </div>
    </div>
  )
}
