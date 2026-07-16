import axios from 'axios'

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080'

const api = axios.create({
  baseURL: `${API_BASE_URL}/api`,
})

// Attach the JWT to every request once the user is logged in
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

export const authApi = {
  login: (username, password) => api.post('/auth/login', { username, password }),
  register: (username, email, password) => api.post('/auth/register', { username, email, password }),
}

export const roomApi = {
  getAll: () => api.get('/rooms'),
  create: (name, description) => api.post('/rooms', { name, description }),
  getHistory: (roomId) => api.get(`/rooms/${roomId}/messages`),
  getOnline: (roomId) => api.get(`/rooms/${roomId}/online`),
}

export { API_BASE_URL }
export default api
