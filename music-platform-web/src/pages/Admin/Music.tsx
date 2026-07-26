import { useEffect, useState } from 'react'
import { Table, Button, Tag, Space, message } from 'antd'
import { adminApi } from '../../api'

export default function AdminMusic() {
  const [music, setMusic] = useState<any[]>([])
  const [total, setTotal] = useState(0)
  const [pageNum, setPageNum] = useState(1)

  useEffect(() => { loadMusic() }, [pageNum])

  const loadMusic = async () => {
    const data: any = await adminApi.getPendingMusic(pageNum, 20)
    setMusic(data?.list || [])
    setTotal(data?.total || 0)
  }

  const handleAudit = async (id: number, status: number) => {
    await adminApi.auditMusic(id, status)
    message.success(status === 1 ? '已通过' : '已拒绝')
    loadMusic()
  }

  const columns = [
    { title: 'ID', dataIndex: 'id', key: 'id', width: 60 },
    { title: '歌曲名', dataIndex: 'title', key: 'title' },
    { title: '演唱者', dataIndex: 'artist', key: 'artist' },
    { title: '上传者', dataIndex: 'uploaderName', key: 'uploaderName' },
    { title: '状态', dataIndex: 'status', key: 'status', render: (v: number) => {
      const map: any = { 0: { color: 'orange', text: '待审核' }, 1: { color: 'green', text: '已通过' }, 2: { color: 'red', text: '已拒绝' } }
      const s = map[v] || map[0]
      return <Tag color={s.color}>{s.text}</Tag>
    }},
    { title: '上传时间', dataIndex: 'createdAt', key: 'createdAt' },
    {
      title: '操作', key: 'action',
      render: (_: any, record: any) => (
        <Space>
          <Button size="small" type="primary" onClick={() => handleAudit(record.id, 1)}>通过</Button>
          <Button size="small" danger onClick={() => handleAudit(record.id, 2)}>拒绝</Button>
        </Space>
      )
    }
  ]

  return (
    <div>
      <h2 style={{ marginBottom: 16 }}>音乐审核</h2>
      <Table rowKey="id" columns={columns} dataSource={music}
        pagination={{ current: pageNum, total, pageSize: 20, onChange: setPageNum }} />
    </div>
  )
}
