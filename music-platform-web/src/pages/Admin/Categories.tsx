import { useEffect, useState } from 'react'
import { Table, Button, Modal, Form, Input, InputNumber, Space, message, Popconfirm } from 'antd'
import { adminApi } from '../../api'

export default function AdminCategories() {
  const [categories, setCategories] = useState<any[]>([])
  const [total, setTotal] = useState(0)
  const [pageNum, setPageNum] = useState(1)
  const [modalOpen, setModalOpen] = useState(false)
  const [editingId, setEditingId] = useState<number | null>(null)
  const [form] = Form.useForm()

  useEffect(() => { loadCategories() }, [pageNum])

  const loadCategories = async () => {
    const data: any = await adminApi.getCategories(pageNum, 50)
    setCategories(data?.list || [])
    setTotal(data?.total || 0)
  }

  const handleSave = async () => {
    const values = await form.validateFields()
    if (editingId) {
      await adminApi.updateCategory(editingId, values)
    } else {
      await adminApi.createCategory(values)
    }
    message.success('保存成功')
    setModalOpen(false)
    form.resetFields()
    setEditingId(null)
    loadCategories()
  }

  const handleDelete = async (id: number) => {
    await adminApi.deleteCategory(id)
    message.success('删除成功')
    loadCategories()
  }

  const columns = [
    { title: 'ID', dataIndex: 'id', key: 'id', width: 60 },
    { title: '类型名', dataIndex: 'name', key: 'name' },
    { title: '排序', dataIndex: 'sortOrder', key: 'sortOrder' },
    {
      title: '操作', key: 'action',
      render: (_: any, record: any) => (
        <Space>
          <Button size="small" onClick={() => { setEditingId(record.id); form.setFieldsValue(record); setModalOpen(true) }}>编辑</Button>
          <Popconfirm title="确定删除？" onConfirm={() => handleDelete(record.id)}>
            <Button size="small" danger>删除</Button>
          </Popconfirm>
        </Space>
      )
    }
  ]

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 16 }}>
        <h2>类型管理</h2>
        <Button type="primary" onClick={() => { setEditingId(null); form.resetFields(); setModalOpen(true) }}>新增类型</Button>
      </div>
      <Table rowKey="id" columns={columns} dataSource={categories}
        pagination={{ current: pageNum, total, pageSize: 50, onChange: setPageNum }} />
      <Modal title={editingId ? '编辑类型' : '新增类型'} open={modalOpen} onOk={handleSave} onCancel={() => setModalOpen(false)}>
        <Form form={form} layout="vertical">
          <Form.Item name="name" label="类型名" rules={[{ required: true }]}>
            <Input />
          </Form.Item>
          <Form.Item name="sortOrder" label="排序">
            <InputNumber min={0} />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  )
}
