import { useEffect, useState } from 'react'
import { Table, Button, Input, Tag, message, Space } from 'antd'
import { adminApi } from '../../api'

export default function AdminUsers() {
  const [users, setUsers] = useState<any[]>([])
  const [total, setTotal] = useState(0)
  const [pageNum, setPageNum] = useState(1)
  const [keyword, setKeyword] = useState('')

  useEffect(() => { loadUsers() }, [pageNum])

  const loadUsers = async () => {
    const data: any = await adminApi.getUsers(pageNum, 20, keyword || undefined)
    setUsers(data?.list || [])
    setTotal(data?.total || 0)
  }

  const handleStatus = async (userId: number, status: number) => {
    await adminApi.updateUserStatus(userId, status)
    message.success('操作成功')
    loadUsers()
  }

  const columns = [
    { title: 'ID', dataIndex: 'id', key: 'id', width: 60 },
    { title: '用户名', dataIndex: 'username', key: 'username' },
    { title: '昵称', dataIndex: 'nickname', key: 'nickname' },
    { title: '角色', dataIndex: 'role', key: 'role', render: (v: number) => v === 1 ? <Tag color="red">管理员</Tag> : <Tag>普通用户</Tag> },
    { title: '状态', dataIndex: 'status', key: 'status', render: (v: number) => v === 1 ? <Tag color="green">正常</Tag> : <Tag color="red">禁用</Tag> },
    { title: '注册时间', dataIndex: 'createdAt', key: 'createdAt' },
    {
      title: '操作', key: 'action',
      render: (_: any, record: any) => (
        <Space>
          {record.status === 1 ? (
            <Button size="small" danger onClick={() => handleStatus(record.id, 0)}>禁用</Button>
          ) : (
            <Button size="small" type="primary" onClick={() => handleStatus(record.id, 1)}>启用</Button>
          )}
        </Space>
      )
    }
  ]

  return (
    <div>
      <h2 style={{ marginBottom: 16 }}>用户管理</h2>
      <div style={{ marginBottom: 16, display: 'flex', gap: 8 }}>
        <Input.Search placeholder="搜索用户名/昵称" onSearch={setKeyword} style={{ width: 300 }} />
      </div>
      <Table
        rowKey="id"
        columns={columns}
        dataSource={users}
        pagination={{ current: pageNum, total, pageSize: 20, onChange: setPageNum }}
      />
    </div>
  )
}
