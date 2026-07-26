import { useEffect, useState } from 'react'
import { Table, Button, Modal, Form, Input, Space, message, Popconfirm } from 'antd'
import { adminApi } from '../../api'

export default function AdminTags() {
  const [tags, setTags] = useState<any[]>([])
  const [total, setTotal] = useState(0)
  const [pageNum, setPageNum] = useState(1)
  const [modalOpen, setModalOpen] = useState(false)
  const [form] = Form.useForm()

  useEffect(() => { loadTags() }, [pageNum])

  const loadTags = async () => {
    const data: any = await adminApi.getTags(pageNum, 50)
    setTags(data?.list || [])
    setTotal(data?.total || 0)
  }

  const handleCreate = async () => {
    const values = await form.validateFields()
    await adminApi.createTag(values)
    message.success('创建成功')
    setModalOpen(false)
    form.resetFields()
    loadTags()
  }

  const handleDelete = async (id: number) => {
    await adminApi.deleteTag(id)
    message.success('删除成功')
    loadTags()
  }

  const columns = [
    { title: 'ID', dataIndex: 'id', key: 'id', width: 60 },
    { title: '标签名', dataIndex: 'name', key: 'name' },
    {
      title: '操作', key: 'action',
      render: (_: any, record: any) => (
        <Popconfirm title="确定删除？" onConfirm={() => handleDelete(record.id)}>
          <Button size="small" danger>删除</Button>
        </Popconfirm>
      )
    }
  ]

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 16 }}>
        <h2>标签管理</h2>
        <Button type="primary" onClick={() => { form.resetFields(); setModalOpen(true) }}>新增标签</Button>
      </div>
      <Table rowKey="id" columns={columns} dataSource={tags}
        pagination={{ current: pageNum, total, pageSize: 50, onChange: setPageNum }} />
      <Modal title="新增标签" open={modalOpen} onOk={handleCreate} onCancel={() => setModalOpen(false)}>
        <Form form={form} layout="vertical">
          <Form.Item name="name" label="标签名" rules={[{ required: true }]}>
            <Input />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  )
}
