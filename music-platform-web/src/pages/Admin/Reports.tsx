import { useEffect, useState } from 'react'
import { Table, Button, Tag, Space, Input, message } from 'antd'
import { adminApi } from '../../api'

export default function AdminReports() {
  const [reports, setReports] = useState<any[]>([])
  const [total, setTotal] = useState(0)
  const [pageNum, setPageNum] = useState(1)

  useEffect(() => { loadReports() }, [pageNum])

  const loadReports = async () => {
    const data: any = await adminApi.getReports(undefined, pageNum, 20)
    setReports(data?.list || [])
    setTotal(data?.total || 0)
  }

  const handleReport = async (id: number, status: number) => {
    await adminApi.handleReport(id, status, '')
    message.success('处理成功')
    loadReports()
  }

  const reasonMap: any = { 1: '色情', 2: '暴力', 3: '侵权', 4: '其他' }
  const typeMap: any = { 1: '评论', 2: '动态', 3: '音乐' }

  const columns = [
    { title: 'ID', dataIndex: 'id', key: 'id', width: 60 },
    { title: '目标类型', dataIndex: 'targetType', key: 'targetType', render: (v: number) => typeMap[v] || v },
    { title: '目标ID', dataIndex: 'targetId', key: 'targetId' },
    { title: '举报原因', dataIndex: 'reason', key: 'reason', render: (v: number) => reasonMap[v] || v },
    { title: '补充说明', dataIndex: 'description', key: 'description', ellipsis: true },
    { title: '状态', dataIndex: 'status', key: 'status', render: (v: number) => {
      const map: any = { 0: { color: 'orange', text: '待处理' }, 1: { color: 'green', text: '有效' }, 2: { color: 'default', text: '无效' } }
      const s = map[v] || map[0]
      return <Tag color={s.color}>{s.text}</Tag>
    }},
    { title: '举报时间', dataIndex: 'createdAt', key: 'createdAt' },
    {
      title: '操作', key: 'action',
      render: (_: any, record: any) => record.status === 0 ? (
        <Space>
          <Button size="small" type="primary" onClick={() => handleReport(record.id, 1)}>有效</Button>
          <Button size="small" onClick={() => handleReport(record.id, 2)}>无效</Button>
        </Space>
      ) : <span style={{ color: '#999' }}>已处理</span>
    }
  ]

  return (
    <div>
      <h2 style={{ marginBottom: 16 }}>举报管理</h2>
      <Table rowKey="id" columns={columns} dataSource={reports}
        pagination={{ current: pageNum, total, pageSize: 20, onChange: setPageNum }} />
    </div>
  )
}
