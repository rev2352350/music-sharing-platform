import request from '../utils/request'

export const authApi = {
  register: (data: { username: string; password: string; nickname: string }) =>
    request.post('/auth/register', data),
  login: (data: { username: string; password: string }) =>
    request.post('/auth/login', data),
  logout: () => request.post('/auth/logout'),
  refresh: (refreshToken: string) =>
    request.post('/auth/refresh', JSON.stringify(refreshToken), {
      headers: { 'Content-Type': 'application/json' }
    }),
}

export const userApi = {
  getUser: (id: number) => request.get(`/users/${id}`),
  updateProfile: (data: { nickname?: string; bio?: string }) =>
    request.put('/users/profile', data),
  uploadAvatar: (file: File) => {
    const formData = new FormData()
    formData.append('file', file)
    return request.post('/users/avatar', formData)
  },
  getUserPlaylists: (id: number, pageNum = 1, pageSize = 20) =>
    request.get(`/users/${id}/playlists`, { params: { pageNum, pageSize } }),
  getUserCollections: (id: number, pageNum = 1, pageSize = 20) =>
    request.get(`/users/${id}/collections`, { params: { pageNum, pageSize } }),
  getUserComments: (id: number, pageNum = 1, pageSize = 20) =>
    request.get(`/users/${id}/comments`, { params: { pageNum, pageSize } }),
  getUserPosts: (id: number, pageNum = 1, pageSize = 20) =>
    request.get(`/users/${id}/posts`, { params: { pageNum, pageSize } }),
  getUserUploadedMusic: (id: number, pageNum = 1, pageSize = 20) =>
    request.get(`/users/${id}/uploaded`, { params: { pageNum, pageSize } }),
  getUserRatings: (id: number, pageNum = 1, pageSize = 20) =>
    request.get(`/users/${id}/ratings`, { params: { pageNum, pageSize } }),
  getMyDownloads: (pageNum = 1, pageSize = 20) =>
    request.get('/users/me/downloads', { params: { pageNum, pageSize } }),
}

export const musicApi = {
  upload: (formData: FormData) =>
    request.post('/music', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    }),
  getDetail: (id: number) => request.get(`/music/${id}`),
  search: (params: {
    keyword?: string; categoryId?: number; tag?: string;
    recommender?: string; sort?: string; pageNum?: number; pageSize?: number
  }) => request.get('/music', { params }),
  update: (id: number, data: any) => request.put(`/music/${id}`, data),
  delete: (id: number) => request.delete(`/music/${id}`),
  play: (id: number) => request.post(`/music/${id}/play`),
  getRelated: (id: number, limit = 10) =>
    request.get(`/music/${id}/related`, { params: { limit } }),
}

export const collectionApi = {
  collect: (musicId: number) => request.post('/collections', null, { params: { musicId } }),
  uncollect: (musicId: number) => request.delete(`/collections/${musicId}`),
  check: (musicId: number) => request.get(`/collections/check/${musicId}`),
}

export const ratingApi = {
  rate: (musicId: number, score: number) =>
    request.post(`/ratings/${musicId}`, { score }),
  update: (musicId: number, score: number) =>
    request.put(`/ratings/${musicId}`, { score }),
  getMyRating: (musicId: number) => request.get(`/ratings/${musicId}`),
}

export const commentApi = {
  add: (data: { musicId: number; content: string; parentId?: number }) =>
    request.post('/comments', data),
  delete: (id: number) => request.delete(`/comments/${id}`),
  getMusicComments: (musicId: number, pageNum = 1, pageSize = 20) =>
    request.get(`/comments/music/${musicId}`, { params: { pageNum, pageSize } }),
  like: (id: number) => request.post(`/comments/${id}/like`),
}

export const playlistApi = {
  create: (data: { name: string; description?: string; isPublic?: number }) =>
    request.post('/playlists', data),
  getDetail: (id: number) => request.get(`/playlists/${id}`),
  update: (id: number, data: any) => request.put(`/playlists/${id}`, data),
  delete: (id: number) => request.delete(`/playlists/${id}`),
  addMusic: (playlistId: number, musicId: number) =>
    request.post(`/playlists/${playlistId}/music`, null, { params: { musicId } }),
  removeMusic: (playlistId: number, musicId: number) =>
    request.delete(`/playlists/${playlistId}/music/${musicId}`),
}

export const postApi = {
  create: (data: { content: string; musicId?: number; playlistId?: number }) =>
    request.post('/posts', data),
  getList: (pageNum = 1, pageSize = 20) =>
    request.get('/posts', { params: { pageNum, pageSize } }),
  getDetail: (id: number) => request.get(`/posts/${id}`),
  delete: (id: number) => request.delete(`/posts/${id}`),
  like: (id: number) => request.post(`/posts/${id}/like`),
  getComments: (postId: number, pageNum = 1, pageSize = 20) =>
    request.get(`/posts/${postId}/comments`, { params: { pageNum, pageSize } }),
  addComment: (postId: number, data: { content: string; parentId?: number }) =>
    request.post(`/posts/${postId}/comments`, data),
}

export const reportApi = {
  submit: (data: { targetId: number; targetType: number; reason: number; description?: string }) =>
    request.post('/reports', data),
}

export const recommendApi = {
  hot: (limit = 10) => request.get('/recommend/hot', { params: { limit } }),
  new: (limit = 10) => request.get('/recommend/new', { params: { limit } }),
  byCategory: (categoryId: number, limit = 10) =>
    request.get(`/recommend/by-category/${categoryId}`, { params: { limit } }),
  personal: (limit = 10) => request.get('/recommend/personal', { params: { limit } }),
}

export const adminApi = {
  getStats: () => request.get('/admin/stats'),
  getUsers: (pageNum = 1, pageSize = 20, keyword?: string) =>
    request.get('/admin/users', { params: { pageNum, pageSize, keyword } }),
  updateUserStatus: (id: number, status: number) =>
    request.put(`/admin/users/${id}/status`, null, { params: { status } }),
  getPendingMusic: (pageNum = 1, pageSize = 20) =>
    request.get('/admin/music/pending', { params: { pageNum, pageSize } }),
  auditMusic: (id: number, status: number) =>
    request.put(`/admin/music/${id}/audit`, null, { params: { status } }),
  getReports: (status?: number, pageNum = 1, pageSize = 20) =>
    request.get('/admin/reports', { params: { status, pageNum, pageSize } }),
  handleReport: (id: number, status: number, remark?: string) =>
    request.put(`/admin/reports/${id}`, null, { params: { status, remark } }),
  getCategories: (pageNum = 1, pageSize = 50) =>
    request.get('/admin/categories', { params: { pageNum, pageSize } }),
  createCategory: (data: { name: string; sortOrder?: number }) =>
    request.post('/admin/categories', data),
  updateCategory: (id: number, data: any) =>
    request.put(`/admin/categories/${id}`, data),
  deleteCategory: (id: number) => request.delete(`/admin/categories/${id}`),
  getTags: (pageNum = 1, pageSize = 50) =>
    request.get('/admin/tags', { params: { pageNum, pageSize } }),
  createTag: (data: { name: string }) => request.post('/admin/tags', data),
  deleteTag: (id: number) => request.delete(`/admin/tags/${id}`),
}

export const commonApi = {
  getCategories: () => request.get('/categories'),
  getTags: () => request.get('/tags'),
}

export const friendApi = {
  sendRequest: (friendId: number) => request.post('/friends/request', null, { params: { friendId } }),
  acceptRequest: (requestId: number) => request.post(`/friends/accept/${requestId}`),
  rejectRequest: (requestId: number) => request.post(`/friends/reject/${requestId}`),
  getFriendList: () => request.get('/friends/list'),
  getPendingRequests: () => request.get('/friends/pending'),
  getFriendStatus: (targetId: number) => request.get('/friends/status', { params: { targetId } }),
}

export const messageApi = {
  send: (receiverId: number, content: string) =>
    request.post('/messages/send', null, { params: { receiverId, content } }),
  getChatList: () => request.get('/messages/chats'),
  getChatMessages: (friendId: number, pageNum = 1, pageSize = 50) =>
    request.get(`/messages/chat/${friendId}`, { params: { pageNum, pageSize } }),
  getUnreadCount: () => request.get('/messages/unread-count'),
}

export const notificationApi = {
  getList: (pageNum = 1, pageSize = 20) =>
    request.get('/notifications', { params: { pageNum, pageSize } }),
  getUnreadCount: () => request.get('/notifications/unread-count'),
  markAllRead: () => request.post('/notifications/read-all'),
}
