import { useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { Card, Form, Input, Switch, Button, message } from 'antd'
import { playlistApi } from '../../api'
import { useAuthStore } from '../../store'

export default function PlaylistEdit() {
  const { id } = useParams()
  const navigate = useNavigate()
  const { isLoggedIn } = useAuthStore()
  const [loading, setLoading] = useState(false)

  if (!isLoggedIn) { navigate('/login'); return null }

  const onFinish = async (values: any) => {
    setLoading(true)
    try {
      const data = {
        name: values.name,
        description: values.description,
        isPublic: values.isPublic ? 1 : 0,
      }
      if (id) {
        await playlistApi.update(Number(id), data)
        message.success('歌单已更新')
      } else {
        const newId = await playlistApi.create(data)
        message.success('歌单已创建')
        navigate(`/playlist/${newId}`)
        return
      }
      navigate(`/playlist/${id}`)
    } catch {
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="page-container">
      <Card title={id ? '编辑歌单' : '创建歌单'} style={{ maxWidth: 600, margin: '0 auto' }}>
        <Form layout="vertical" onFinish={onFinish} initialValues={{ isPublic: true }}>
          <Form.Item name="name" label="歌单名称" rules={[{ required: true, message: '请输入歌单名称' }]}>
            <Input maxLength={100} />
          </Form.Item>
          <Form.Item name="description" label="简介">
            <Input.TextArea rows={3} maxLength={500} />
          </Form.Item>
          <Form.Item name="isPublic" label="公开歌单" valuePropName="checked">
            <Switch />
          </Form.Item>
          <Form.Item>
            <Button type="primary" htmlType="submit" loading={loading}>
              {id ? '保存修改' : '创建歌单'}
            </Button>
          </Form.Item>
        </Form>
      </Card>
    </div>
  )
}
