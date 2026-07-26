import { useRef, useEffect, useState, useCallback } from 'react'
import { useNavigate } from 'react-router-dom'
import { Slider, Space, Button, Tooltip } from 'antd'
import {
  PlayCircleOutlined,
  PauseCircleOutlined,
  StepForwardOutlined,
  StepBackwardOutlined,
  SoundOutlined,
  RetweetOutlined,
} from '@ant-design/icons'
import { usePlayerStore } from '../../store'

function formatTime(sec: number) {
  if (!sec || !isFinite(sec)) return '0:00'
  const m = Math.floor(sec / 60)
  const s = Math.floor(sec % 60)
  return `${m}:${s.toString().padStart(2, '0')}`
}

export default function PlayerBar() {
  const navigate = useNavigate()
  const audioRef = useRef<HTMLAudioElement>(null)
  const { currentMusic, isPlaying, pause, resume, playNext, playPrev } = usePlayerStore()
  const [currentTime, setCurrentTime] = useState(0)
  const [duration, setDuration] = useState(0)
  const [volume, setVolume] = useState(0.8)
  const [loop, setLoop] = useState(false)

  const handleTimeUpdate = useCallback(() => {
    if (audioRef.current) {
      setCurrentTime(audioRef.current.currentTime)
    }
  }, [])

  const handleLoadedMetadata = useCallback(() => {
    if (audioRef.current) {
      setDuration(audioRef.current.duration)
    }
  }, [])

  const handleSeek = useCallback((value: number) => {
    if (audioRef.current) {
      audioRef.current.currentTime = value
      setCurrentTime(value)
    }
  }, [])

  const handleVolumeChange = useCallback((value: number) => {
    if (audioRef.current) {
      audioRef.current.volume = value / 100
      setVolume(value / 100)
    }
  }, [])

  const handleEnded = useCallback(() => {
    if (loop && audioRef.current) {
      audioRef.current.currentTime = 0
      audioRef.current.play().catch(() => {})
    } else {
      playNext()
    }
  }, [loop, playNext])

  useEffect(() => {
    if (audioRef.current && currentMusic) {
      if (isPlaying) {
        audioRef.current.play().catch(() => {})
      } else {
        audioRef.current.pause()
      }
    }
  }, [currentMusic, isPlaying])

  useEffect(() => {
    if (audioRef.current && currentMusic) {
      audioRef.current.src = currentMusic.fileUrl
      audioRef.current.volume = volume
      if (isPlaying) {
        audioRef.current.play().catch(() => {})
      }
    }
  }, [currentMusic?.id])

  if (!currentMusic) return null

  return (
    <div style={{
      position: 'fixed',
      bottom: 0,
      left: 0,
      right: 0,
      height: 72,
      background: '#1a1a2e',
      display: 'flex',
      alignItems: 'center',
      padding: '0 24px',
      zIndex: 1000,
      borderTop: '1px solid #333',
    }}>
      <audio
        ref={audioRef}
        onTimeUpdate={handleTimeUpdate}
        onLoadedMetadata={handleLoadedMetadata}
        onEnded={handleEnded}
      />

      <div style={{ display: 'flex', alignItems: 'center', gap: 12, width: 240, flexShrink: 0, cursor: 'pointer' }} onClick={() => currentMusic?.id && navigate(`/music/${currentMusic.id}`)}>
        <img
          src={currentMusic.coverUrl || '/default-cover.png'}
          alt="cover"
          style={{ width: 48, height: 48, borderRadius: 4, objectFit: 'cover', background: '#333' }}
        />
        <div style={{ overflow: 'hidden' }}>
          <div style={{ color: '#fff', fontSize: 14, fontWeight: 500, whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis' }}>{currentMusic.title}</div>
          <div style={{ color: '#999', fontSize: 12, whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis' }}>{currentMusic.artist}</div>
        </div>
      </div>

      <div style={{ flex: 1, display: 'flex', flexDirection: 'column', alignItems: 'center', gap: 2, maxWidth: 600, margin: '0 auto' }}>
        <Space size={16}>
          <Button type="text" icon={<StepBackwardOutlined />} style={{ color: '#fff' }} onClick={playPrev} />
          <Button
            type="text"
            icon={isPlaying ? <PauseCircleOutlined /> : <PlayCircleOutlined />}
            style={{ color: '#fff', fontSize: 28 }}
            onClick={isPlaying ? pause : resume}
          />
          <Button type="text" icon={<StepForwardOutlined />} style={{ color: '#fff' }} onClick={playNext} />
          <Tooltip title={loop ? '单曲循环' : '顺序播放'}>
            <Button type="text" icon={<RetweetOutlined />} style={{ color: loop ? '#ff4d4f' : '#999' }} onClick={() => setLoop(!loop)} />
          </Tooltip>
        </Space>
        <div style={{ display: 'flex', alignItems: 'center', gap: 8, width: '100%' }}>
          <span style={{ color: '#999', fontSize: 12, minWidth: 36, textAlign: 'right' }}>{formatTime(currentTime)}</span>
          <Slider
            min={0}
            max={duration || 100}
            value={currentTime}
            onChange={handleSeek}
            style={{ flex: 1 }}
            tooltip={{ formatter: (v) => formatTime(v || 0) }}
          />
          <span style={{ color: '#999', fontSize: 12, minWidth: 36 }}>{formatTime(duration)}</span>
        </div>
      </div>

      <div style={{ width: 160, display: 'flex', alignItems: 'center', gap: 8, flexShrink: 0 }}>
        <SoundOutlined style={{ color: '#999' }} />
        <Slider min={0} max={100} value={volume * 100} onChange={handleVolumeChange} style={{ flex: 1 }} />
      </div>
    </div>
  )
}
