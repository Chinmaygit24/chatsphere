import React, { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { roomApi } from '../services/api'
import { useAuth } from '../context/AuthContext'

export default function Rooms() {
  const [rooms, setRooms] = useState([])
  const [newRoomName, setNewRoomName] = useState('')
  const [newRoomDesc, setNewRoomDesc] = useState('')
  const [error, setError] = useState('')
  const { user, logout } = useAuth()
  const navigate = useNavigate()

  const loadRooms = async () => {
    try {
      const { data } = await roomApi.getAll()
      setRooms(data)
    } catch (err) {
      setError('Could not load rooms.')
    }
  }

  useEffect(() => {
    loadRooms()
  }, [])

  const handleCreate = async (e) => {
    e.preventDefault()
    if (!newRoomName.trim()) return
    try {
      await roomApi.create(newRoomName.trim(), newRoomDesc.trim())
      setNewRoomName('')
      setNewRoomDesc('')
      loadRooms()
    } catch (err) {
      setError(err.response?.data?.message || 'Could not create room.')
    }
  }

  return (
    <div className="rooms-page">
      <header className="rooms-header">
        <h1>ChatSphere</h1>
        <div className="user-badge">
          <span>{user.username}</span>
          <button onClick={logout}>Log out</button>
        </div>
      </header>

      {error && <div className="error-banner">{error}</div>}

      <form className="create-room-form" onSubmit={handleCreate}>
        <input
          placeholder="New room name"
          value={newRoomName}
          onChange={(e) => setNewRoomName(e.target.value)}
        />
        <input
          placeholder="Description (optional)"
          value={newRoomDesc}
          onChange={(e) => setNewRoomDesc(e.target.value)}
        />
        <button type="submit">Create Room</button>
      </form>

      <div className="room-list">
        {rooms.length === 0 && <p className="empty-state">No rooms yet — create the first one!</p>}
        {rooms.map((room) => (
          <div key={room.id} className="room-card" onClick={() => navigate(`/rooms/${room.id}`)}>
            <h3># {room.name}</h3>
            <p>{room.description || 'No description'}</p>
            <span className="room-meta">created by {room.createdBy}</span>
          </div>
        ))}
      </div>
    </div>
  )
}
