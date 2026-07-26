import { useEffect, useState } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { Card, Button, Rate, Tag, Tabs, List, Input, Form, Space, message, Avatar, Empty, Row, Col, Modal } from 'antd'
import {
  HeartOutlined, HeartFilled, PlayCircleOutlined, ShareAltOutlined,
  UserOutlined, FlagOutlined
} from '@ant-design/icons'
import { musicApi, collectionApi, ratingApi, commentApi, postApi } from '../../api'
import { usePlayerStore, useAuthStore } from '../../store'

export default function MusicDetail() {
  const { id } = useParams()
  const navigate = useNavigate()
  const { play } = usePlayerStore()
  const { isLoggedIn } = useAuthStore()
  const [music, setMusic] = useState<any>(null)
  const [collected, setCollected] = useState(false)
  const [myScore, setMyScore] = useState<number | null>(null)
  const [comments, setComments] = useState<any[]>([])
  const [commentTotal, setCommentTotal] = useState(0)
  const [commentPage, setCommentPage] = useState(1)
  const [related, setRelated] = useState<any[]>([])
  const [commentText, setCommentText] = useState('')
  const [shareOpen, setShareOpen] = useState(false)
  const [shareText, setShareText] = useState('')

  useEffect(() => {
    if (!id) return
    musicApi.getDetail(Number(id)).then((data: any) => setMusic(data))
    collectionApi.check(Number(id)).then((data: any) => setCollected(!!data))
    ratingApi.getMyRating(Number(id)).then((data: any) => setMyScore(data))
    commentApi.getMusicComments(Number(id)).then((data: any) => {
      setComments(data?.list || [])
      setCommentTotal(data?.total || 0)
    })
    musicApi.getRelated(Number(id)).then((data: any) => setRelated(Array.isArray(data) ? data : []))
  }, [id])

  const handlePlay = () => {
    if (music) {
      play(music)
      musicApi.play(music.id)
    }
  }

  const handleCollect = async () => {
    if (!isLoggedIn) { navigate('/login'); return }
    try {
      const result: any = await collectionApi.collect(Number(id))
      const isCollected = !!result
      setCollected(isCollected)
      message.success(isCollected ? '已收藏' : '已取消收藏')
    } catch {}
  }

  const handleRate = async (value: number) => {
    if (!isLoggedIn) { navigate('/login'); return }
    try {
      await ratingApi.rate(Number(id), value)
      setMyScore(value)
      message.success('评分成功')
    } catch {}
  }

  const handleComment = async () => {
    if (!isLoggedIn) { navigate('/login'); return }
    if (!commentText.trim()) return
    try {
      await commentApi.add({ musicId: Number(id), content: commentText })
      setCommentText('')
      message.success('评论成功')
      commentApi.getMusicComments(Number(id), commentPage).then((data: any) => {
        setComments(data?.list || [])
        setCommentTotal(data?.total || 0)
      })
    } catch {}
  }

  const handleShare = async () => {
    if (!isLoggedIn) { navigate('/login'); return }
    if (!shareText.trim()) { message.warning('请输入分享文案'); return }
    try {
      await postApi.create({ content: shareText, musicId: Number(id) })
      setShareOpen(false)
      setShareText('')
      message.success('已分享到社区')
    } catch {}
  }

  if (!music) return <div className="page-container"><Empty /></div>

  return (
    <div className="page-container">
      <Card style={{ marginBottom: 24 }}>
        <div style={{ display: 'flex', gap: 32 }}>
          <img
            src={music.coverUrl || '/default-cover.png'}
            alt={music.title}
            style={{ width: 240, height: 240, borderRadius: 8, objectFit: 'cover', background: '#eee' }}
          />
          <div style={{ flex: 1 }}>
            <h1 style={{ fontSize: 28, marginBottom: 8 }}>{music.title}</h1>
            <p style={{ color: '#666', fontSize: 16, marginBottom: 4 }}>演唱者：{music.artist}</p>
            {music.album && <p style={{ color: '#666' }}>专辑：{music.album}</p>}
            {music.categoryName && <p style={{ color: '#666' }}>类型：{music.categoryName}</p>}
            {music.language && <p style={{ color: '#666' }}>语种：{music.language}</p>}
            {music.recommender && <p style={{ color: '#666' }}>推荐者：{music.recommender}</p>}
            {music.uploaderId && <p style={{ color: '#666' }}>上传者：<span style={{ cursor: 'pointer', color: '#1890ff' }} onClick={() => navigate(`/user/${music.uploaderId}`)}>{music.uploaderName || '未知'}</span></p>}
            <p style={{ color: '#999', fontSize: 13 }}>
              播放 {music.playCount} | 收藏 {music.collectCount} | 评分 {music.avgScore} ({music.scoreCount}人)
            </p>
            <div style={{ margin: '12px 0' }}>
              {music.tags?.map((t: string) => <Tag key={t}>{t}</Tag>)}
            </div>
            <Space size={12} style={{ marginTop: 16 }}>
              <Button type="primary" size="large" icon={<PlayCircleOutlined />} onClick={handlePlay}>播放</Button>
              <Button size="large" icon={collected ? <HeartFilled /> : <HeartOutlined />}
                danger={collected} onClick={handleCollect}>
                {collected ? '已收藏' : '收藏'}
              </Button>
              <Button size="large" icon={<ShareAltOutlined />} onClick={() => setShareOpen(true)}>
                分享
              </Button>
              <span>评分：</span>
              <Rate value={myScore || 0} onChange={handleRate} />
            </Space>
          </div>
        </div>
        {music.description && (
          <div style={{ marginTop: 16, padding: '12px 0', borderTop: '1px solid #f0f0f0' }}>
            <h3>简介</h3>
            <p style={{ color: '#666' }}>{music.description}</p>
          </div>
        )}
      </Card>

      <Tabs items={[
        {
          key: 'lyrics',
          label: '歌词',
          children: music.lyrics ? (
            <div style={{ textAlign: 'center', lineHeight: 2.5, color: '#555', fontSize: 15, padding: '24px 0', maxHeight: 600, overflowY: 'auto' }}>
              {music.lyrics.replace(/\\n/g, '\n').split('\n').map((line: string, i: number) => {
                const text = line.replace(/\[\d{2}:\d{2}\.\d{2,3}\]/g, '').trim()
                if (!text) return <div key={i} style={{ height: 16 }} />
                return <div key={i}>{text}</div>
              })}
            </div>
          ) : (
            <Empty description="暂无歌词" />
          )
        },
        {
          key: 'comments',
          label: `评论 (${commentTotal})`,
          children: (
            <div>
              {isLoggedIn && (
                <div style={{ display: 'flex', gap: 8, marginBottom: 16 }}>
                  <Input value={commentText} onChange={(e) => setCommentText(e.target.value)} placeholder="写下你的评论..." />
                  <Button type="primary" onClick={handleComment}>发表</Button>
                </div>
              )}
              <List
                dataSource={comments}
                locale={{ emptyText: <Empty description="暂无评论" /> }}
                renderItem={(c: any) => (
                  <List.Item>
                    <List.Item.Meta
                      avatar={<Avatar src={c.avatar} icon={<UserOutlined />} style={{ cursor: 'pointer' }} onClick={() => navigate(`/user/${c.userId}`)} />}
                      title={<span><span style={{ cursor: 'pointer', color: '#1890ff' }} onClick={() => navigate(`/user/${c.userId}`)}>{c.username}</span> <span style={{ color: '#999', fontSize: 12 }}>{c.createdAt}</span></span>}
                      description={c.content}
                    />
                  </List.Item>
                )}
              />
              {commentTotal > 20 && (
                <div style={{ textAlign: 'center', marginTop: 16 }}>
                  <Button onClick={() => { setCommentPage(commentPage + 1) }}>加载更多</Button>
                </div>
              )}
            </div>
          )
        },
        {
          key: 'related',
          label: '相关推荐',
          children: (
            <Row gutter={[16, 16]}>
              {related.map((m: any) => (
                <Col key={m.id} xs={12} sm={8} md={6}>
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

      <Modal
        title={`分享「${music.title}」到社区`}
        open={shareOpen}
        onOk={handleShare}
        onCancel={() => { setShareOpen(false); setShareText('') }}
        okText="分享"
      >
        <Input.TextArea
          rows={4}
          value={shareText}
          onChange={(e) => setShareText(e.target.value)}
          placeholder="写点什么吧..."
          maxLength={2000}
        />
        <div style={{ color: '#999', fontSize: 12, marginTop: 4, textAlign: 'right' }}>{shareText.length}/2000</div>
      </Modal>
    </div>
  )
}
