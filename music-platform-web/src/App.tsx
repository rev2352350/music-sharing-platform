import { Routes, Route, Navigate } from 'react-router-dom'
import MainLayout from './layouts/MainLayout'
import AdminLayout from './layouts/AdminLayout'
import Home from './pages/Home'
import Login from './pages/Login'
import Register from './pages/Register'
import Search from './pages/Search'
import MusicDetail from './pages/MusicDetail'
import Upload from './pages/Upload'
import PlaylistDetail from './pages/Playlist/PlaylistDetail'
import PlaylistEdit from './pages/Playlist/PlaylistEdit'
import Profile from './pages/Profile'
import MyMusic from './pages/Profile/MyMusic'
import Community from './pages/Community'
import Messages from './pages/Messages'
import AdminDashboard from './pages/Admin/Dashboard'
import AdminUsers from './pages/Admin/Users'
import AdminMusic from './pages/Admin/Music'
import AdminReports from './pages/Admin/Reports'
import AdminCategories from './pages/Admin/Categories'
import AdminTags from './pages/Admin/Tags'

function App() {
  return (
    <Routes>
      <Route element={<MainLayout />}>
        <Route path="/" element={<Home />} />
        <Route path="/search" element={<Search />} />
        <Route path="/music/:id" element={<MusicDetail />} />
        <Route path="/upload" element={<Upload />} />
        <Route path="/playlist/:id" element={<PlaylistDetail />} />
        <Route path="/playlist/edit/:id?" element={<PlaylistEdit />} />
        <Route path="/user/:id" element={<Profile />} />
        <Route path="/my" element={<MyMusic />} />
        <Route path="/community" element={<Community />} />
        <Route path="/messages" element={<Messages />} />
      </Route>
      <Route path="/login" element={<Login />} />
      <Route path="/register" element={<Register />} />
      <Route path="/admin" element={<AdminLayout />}>
        <Route index element={<Navigate to="dashboard" replace />} />
        <Route path="dashboard" element={<AdminDashboard />} />
        <Route path="users" element={<AdminUsers />} />
        <Route path="music" element={<AdminMusic />} />
        <Route path="reports" element={<AdminReports />} />
        <Route path="categories" element={<AdminCategories />} />
        <Route path="tags" element={<AdminTags />} />
      </Route>
    </Routes>
  )
}

export default App
