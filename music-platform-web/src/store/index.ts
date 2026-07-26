import { create } from 'zustand'

interface UserInfo {
  id: number
  username: string
  nickname: string
  avatar: string | null
  role: number
}

interface AuthState {
  userInfo: UserInfo | null
  accessToken: string | null
  isLoggedIn: boolean
  setAuth: (userInfo: UserInfo, accessToken: string, refreshToken: string) => void
  logout: () => void
  initFromStorage: () => void
}

export const useAuthStore = create<AuthState>((set) => ({
  userInfo: null,
  accessToken: null,
  isLoggedIn: false,

  setAuth: (userInfo, accessToken, refreshToken) => {
    localStorage.setItem('accessToken', accessToken)
    localStorage.setItem('refreshToken', refreshToken)
    localStorage.setItem('userInfo', JSON.stringify(userInfo))
    set({ userInfo, accessToken, isLoggedIn: true })
  },

  logout: () => {
    localStorage.removeItem('accessToken')
    localStorage.removeItem('refreshToken')
    localStorage.removeItem('userInfo')
    set({ userInfo: null, accessToken: null, isLoggedIn: false })
  },

  initFromStorage: () => {
    const token = localStorage.getItem('accessToken')
    const userInfoStr = localStorage.getItem('userInfo')
    if (token && userInfoStr) {
      try {
        const userInfo = JSON.parse(userInfoStr)
        set({ userInfo, accessToken: token, isLoggedIn: true })
      } catch {
        set({ userInfo: null, accessToken: null, isLoggedIn: false })
      }
    }
  },
}))

interface PlayerState {
  currentMusic: any | null
  isPlaying: boolean
  playlist: any[]
  play: (music: any) => void
  pause: () => void
  resume: () => void
  addToPlaylist: (music: any) => void
  removeFromPlaylist: (musicId: number) => void
  clearPlaylist: () => void
  playNext: () => void
  playPrev: () => void
}

export const usePlayerStore = create<PlayerState>((set, get) => ({
  currentMusic: null,
  isPlaying: false,
  playlist: [],

  play: (music) => {
    const { playlist } = get()
    if (!playlist.find((m) => m.id === music.id)) {
      set({ playlist: [...playlist, music] })
    }
    set({ currentMusic: music, isPlaying: true })
  },

  pause: () => set({ isPlaying: false }),
  resume: () => set({ isPlaying: true }),

  addToPlaylist: (music) => {
    const { playlist } = get()
    if (!playlist.find((m) => m.id === music.id)) {
      set({ playlist: [...playlist, music] })
    }
  },

  removeFromPlaylist: (musicId) => {
    const { playlist, currentMusic } = get()
    set({ playlist: playlist.filter((m) => m.id !== musicId) })
    if (currentMusic?.id === musicId) {
      set({ currentMusic: null, isPlaying: false })
    }
  },

  clearPlaylist: () => set({ playlist: [], currentMusic: null, isPlaying: false }),

  playNext: () => {
    const { playlist, currentMusic } = get()
    if (!currentMusic || playlist.length === 0) return
    const idx = playlist.findIndex((m) => m.id === currentMusic.id)
    const nextIdx = (idx + 1) % playlist.length
    set({ currentMusic: playlist[nextIdx], isPlaying: true })
  },

  playPrev: () => {
    const { playlist, currentMusic } = get()
    if (!currentMusic || playlist.length === 0) return
    const idx = playlist.findIndex((m) => m.id === currentMusic.id)
    const prevIdx = (idx - 1 + playlist.length) % playlist.length
    set({ currentMusic: playlist[prevIdx], isPlaying: true })
  },
}))
