import { useEffect, useState } from 'react'
import { Card, Row, Col, Statistic } from 'antd'
import { UserOutlined, CustomerServiceOutlined, PlayCircleOutlined, HeartOutlined, FlagOutlined, MessageOutlined } from '@ant-design/icons'
import { adminApi } from '../../api'

export default function AdminDashboard() {
  const [stats, setStats] = useState<any>(null)

  useEffect(() => {
    adminApi.getStats().then((data: any) => setStats(data))
  }, [])

  if (!stats) return null

  return (
    <div>
      <h2 style={{ marginBottom: 24 }}>平台概览</h2>
      <Row gutter={[16, 16]}>
        <Col xs={12} sm={8} md={6}>
          <Card><Statistic title="用户数" value={stats.userCount} prefix={<UserOutlined />} /></Card>
        </Col>
        <Col xs={12} sm={8} md={6}>
          <Card><Statistic title="歌曲数" value={stats.musicCount} prefix={<CustomerServiceOutlined />} /></Card>
        </Col>
        <Col xs={12} sm={8} md={6}>
          <Card><Statistic title="播放量" value={stats.playCount} prefix={<PlayCircleOutlined />} /></Card>
        </Col>
        <Col xs={12} sm={8} md={6}>
          <Card><Statistic title="收藏量" value={stats.collectCount} prefix={<HeartOutlined />} /></Card>
        </Col>
        <Col xs={12} sm={8} md={6}>
          <Card><Statistic title="评论数" value={stats.commentCount} prefix={<MessageOutlined />} /></Card>
        </Col>
        <Col xs={12} sm={8} md={6}>
          <Card><Statistic title="动态数" value={stats.postCount} /></Card>
        </Col>
        <Col xs={12} sm={8} md={6}>
          <Card><Statistic title="待审核音乐" value={stats.pendingMusicCount} valueStyle={{ color: '#faad14' }} prefix={<CustomerServiceOutlined />} /></Card>
        </Col>
        <Col xs={12} sm={8} md={6}>
          <Card><Statistic title="待处理举报" value={stats.pendingReportCount} valueStyle={{ color: '#ff4d4f' }} prefix={<FlagOutlined />} /></Card>
        </Col>
      </Row>
    </div>
  )
}
