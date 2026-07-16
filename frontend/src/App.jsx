import React from 'react'
import { Routes, Route, Navigate } from 'react-router-dom'
import { AuthProvider, useAuth } from './context/AuthContext'
import Login from './pages/Login'
import Register from './pages/Register'
import Rooms from './pages/Rooms'
import ChatRoom from './pages/ChatRoom'

function PrivateRoute({ children }) {
  const { user } = useAuth()
  return user ? children : <Navigate to="/login" replace />
}

function AppRoutes() {
  const { user } = useAuth()
  return (
    <Routes>
      <Route path="/login" element={user ? <Navigate to="/rooms" /> : <Login />} />
      <Route path="/register" element={user ? <Navigate to="/rooms" /> : <Register />} />
      <Route
        path="/rooms"
        element={
          <PrivateRoute>
            <Rooms />
          </PrivateRoute>
        }
      />
      <Route
        path="/rooms/:roomId"
        element={
          <PrivateRoute>
            <ChatRoom />
          </PrivateRoute>
        }
      />
      <Route path="*" element={<Navigate to={user ? '/rooms' : '/login'} />} />
    </Routes>
  )
}

export default function App() {
  return (
    <AuthProvider>
      <AppRoutes />
    </AuthProvider>
  )
}
