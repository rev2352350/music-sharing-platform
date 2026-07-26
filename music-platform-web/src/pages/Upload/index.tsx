import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { Card, Form, Input, Select, Button, message, Switch } from 'antd'
import { UploadOutlined } from '@ant-design/icons'
import { musicApi, commonApi } from '../../api'
import { useAuthStore } from '../../store'

export default function UploadPage() {
  const navigate = useNavigate()
  const { isLoggedIn } = useAuthStore()
  const [categories, setCategories] = useState<any[]>([])
  const [tags, setTags] = useState<any[]>([])
  const [audioFile, setAudioFile] = useState<File | null>(null)
  const [coverFile, setCoverFile] = useState<File | null>(null)
  const [lyricsText, setLyricsText] = useState('')
  const [shareToPost, setShareToPost] = useState(true)
  const [loading, setLoading] = useState(false)

  useState(() => {
    if (!isLoggedIn) { navigate('/login'); return }
    commonApi.getCategories().then((data: any) => setCategories(data || []))
    commonApi.getTags().then((data: any) => setTags(data || []))
  })

  const onFinish = async (values: any) => {
    if (!audioFile) { message.error('请选择音频文件'); return }
    setLoading(true)
    try {
      const formData = new FormData()
      formData.append('file', audioFile)
      if (coverFile) formData.append('cover', coverFile)
      formData.append('title', values.title)
      formData.append('artist', values.artist)
      if (values.album) formData.append('album', values.album)
      if (values.categoryId) formData.append('categoryId', values.categoryId)
      if (values.language) formData.append('language', values.language)
      if (values.releaseDate) formData.append('releaseDate', values.releaseDate.format('YYYY-MM-DD'))
      if (values.description) formData.append('description', values.description)
      if (values.recommender) formData.append('recommender', values.recommender)
      if (values.tagIds) formData.append('tagIds', values.tagIds.join(','))
      if (lyricsText) formData.append('lyrics', lyricsText)
      formData.append('shareToPost', String(shareToPost))

      await musicApi.upload(formData)
      message.success('上传成功，等待审核')
      navigate('/')
    } catch {
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="page-container">
      <Card title="上传音乐" style={{ maxWidth: 700, margin: '0 auto' }}>
        <Form layout="vertical" onFinish={onFinish}>
          <Form.Item label="音频文件" required>
            <input type="file" accept="audio/*" onChange={(e) => setAudioFile(e.target.files?.[0] || null)} />
          </Form.Item>
          <Form.Item label="封面图片">
            <input type="file" accept="image/*" onChange={(e) => setCoverFile(e.target.files?.[0] || null)} />
          </Form.Item>
          <Form.Item name="title" label="歌曲名称" rules={[{ required: true }]}>
            <Input />
          </Form.Item>
          <Form.Item name="artist" label="演唱者/演奏者" rules={[{ required: true }]}>
            <Input />
          </Form.Item>
          <Form.Item name="album" label="专辑">
            <Input />
          </Form.Item>
          <Form.Item name="categoryId" label="音乐类型">
            <Select placeholder="选择类型" allowClear options={categories.map((c: any) => ({ label: c.name, value: c.id }))} />
          </Form.Item>
          <Form.Item name="language" label="语种">
            <Input placeholder="如：中文、英语、纯音乐" />
          </Form.Item>
          <Form.Item name="recommender" label="推荐者">
            <Input />
          </Form.Item>
          <Form.Item name="tagIds" label="标签">
            <Select mode="multiple" placeholder="选择标签" options={tags.map((t: any) => ({ label: t.name, value: t.id }))} />
          </Form.Item>
          <Form.Item name="description" label="简介">
            <Input.TextArea rows={3} />
          </Form.Item>
          <Form.Item label="歌词">
            <div style={{ marginBottom: 8 }}>
              <input type="file" accept=".lrc,.txt" onChange={(e) => {
                const file = e.target.files?.[0]
                if (file) {
                  const reader = new FileReader()
                  reader.onload = (ev) => setLyricsText(ev.target?.result as string || '')
                  reader.readAsText(file)
                }
              }} />
              <span style={{ color: '#999', fontSize: 12, marginLeft: 8 }}>支持 .lrc 或 .txt 文件</span>
            </div>
            <Input.TextArea rows={6} value={lyricsText} onChange={(e) => setLyricsText(e.target.value)} placeholder="可粘贴歌词内容或上传歌词文件..." />
          </Form.Item>
          <Form.Item label="分享到动态">
            <Switch checked={shareToPost} onChange={setShareToPost} checkedChildren="是" unCheckedChildren="否" />
            <span style={{ color: '#999', fontSize: 12, marginLeft: 8 }}>上传后自动发布一条动态</span>
          </Form.Item>
          <Form.Item>
            <Button type="primary" htmlType="submit" loading={loading} size="large">提交上传</Button>
          </Form.Item>
        </Form>
      </Card>
    </div>
  )
}
