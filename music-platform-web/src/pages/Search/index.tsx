import { useEffect, useState } from 'react'
import { useSearchParams, useNavigate } from 'react-router-dom'
import { Input, Select, Card, Pagination, Row, Col, Empty, Spin } from 'antd'
import { PlayCircleOutlined } from '@ant-design/icons'
import { musicApi, commonApi } from '../../api'
import { usePlayerStore } from '../../store'

export default function Search() {
  const [searchParams] = useSearchParams()
  const navigate = useNavigate()
  const { play } = usePlayerStore()

  const [keyword, setKeyword] = useState(searchParams.get('q') || '')
  const [categoryId, setCategoryId] = useState<number | undefined>(
    searchParams.get('categoryId') ? Number(searchParams.get('categoryId')) : undefined
  )
  const [sort, setSort] = useState(searchParams.get('sort') || 'new')
  const [categories, setCategories] = useState<any[]>([])
  const [results, setResults] = useState<any[]>([])
  const [total, setTotal] = useState(0)
  const [pageNum, setPageNum] = useState(1)
  const [loading, setLoading] = useState(false)

  useEffect(() => {
    commonApi.getCategories().then((data: any) => setCategories(data || []))
  }, [])

  useEffect(() => {
    doSearch()
  }, [keyword, categoryId, sort, pageNum])

  const doSearch = async () => {
    setLoading(true)
    try {
      const data: any = await musicApi.search({
        keyword: keyword || undefined,
        categoryId,
        sort,
        pageNum,
        pageSize: 20,
      })
      setResults(data?.list || [])
      setTotal(data?.total || 0)
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="page-container">
      <div style={{ marginBottom: 24, display: 'flex', gap: 12 }}>
        <Input.Search
          value={keyword}
          onChange={(e) => setKeyword(e.target.value)}
          onSearch={setKeyword}
          placeholder="搜索歌曲、歌手..."
          allowClear
          style={{ flex: 1 }}
          size="large"
        />
        <Select
          value={categoryId}
          onChange={setCategoryId}
          placeholder="音乐类型"
          allowClear
          style={{ width: 140 }}
          options={categories.map((c: any) => ({ label: c.name, value: c.id }))}
        />
        <Select
          value={sort}
          onChange={setSort}
          style={{ width: 120 }}
          options={[
            { label: '最新', value: 'new' },
            { label: '最热', value: 'hot' },
            { label: '评分最高', value: 'score' },
            { label: '收藏最多', value: 'collect' },
          ]}
        />
      </div>

      <Spin spinning={loading}>
        {results.length === 0 && !loading ? (
          <Empty description="暂无搜索结果" />
        ) : (
          <Row gutter={[16, 16]}>
            {results.map((m: any) => (
              <Col key={m.id} xs={12} sm={8} md={6} lg={4}>
                <div className="music-card" onClick={() => navigate(`/music/${m.id}`)}>
                  <div style={{ position: 'relative' }}>
                    <img className="cover" src={m.coverUrl || '/default-cover.png'} alt={m.title} />
                    <PlayCircleOutlined
                      style={{
                        position: 'absolute', right: 8, bottom: 8, fontSize: 28, color: '#fff',
                        background: 'rgba(0,0,0,0.5)', borderRadius: '50%', cursor: 'pointer'
                      }}
                      onClick={(e) => { e.stopPropagation(); play(m) }}
                    />
                  </div>
                  <div className="info">
                    <div className="title">{m.title}</div>
                    <div className="artist">{m.artist}</div>
                  </div>
                </div>
              </Col>
            ))}
          </Row>
        )}
      </Spin>

      {total > 20 && (
        <div style={{ textAlign: 'center', marginTop: 24 }}>
          <Pagination current={pageNum} total={total} pageSize={20} onChange={setPageNum} />
        </div>
      )}
    </div>
  )
}
