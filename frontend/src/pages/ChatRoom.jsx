import React, { useEffect, useRef, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { roomApi } from '../services/api'
import { createChatSocket, sendChatMessage, sendJoin, subscribeToRoom } from '../services/socket'
import { useAuth } from '../context/AuthContext'

export default function ChatRoom() {
  const { roomId } = useParams()
  const { user } = useAuth()
  const navigate = useNavigate()

  const [messages, setMessages] = useState([])
  const [onlineUsers, setOnlineUsers] = useState([])
  const [input, setInput] = useState('')
  const [connected, setConnected] = useState(false)

  const clientRef = useRef(null)
  const bottomRef = useRef(null)

  useEffect(() => {
    let isMounted = true

    // Load message history first
    roomApi.getHistory(roomId).then(({ data }) => {
      if (isMounted) setMessages(data)
    })

    // Then open the WebSocket connection
    const client = createChatSocket({
      onConnect: (c) => {
        setConnected(true)
        subscribeToRoom(
          c,
          roomId,
          (msg) => setMessages((prev) => [...prev, msg]),
          (users) => setOnlineUsers(users)
        )
        sendJoin(c, roomId, user.username)
      },
    })

    clientRef.current = client

    return () => {
      isMounted = false
      client.deactivate()
    }
  }, [roomId, user.username])

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: 'smooth' })
  }, [messages])

  const handleSend = (e) => {
    e.preventDefault()
    if (!input.trim() || !clientRef.current) return
    sendChatMessage(clientRef.current, roomId, user.username, input.trim())
    setInput('')
  }

  return (
    <div className="chat-page">
      <aside className="sidebar">
        <button className="back-btn" onClick={() => navigate('/rooms')}>← Rooms</button>
        <h3>Online ({onlineUsers.length})</h3>
        <ul className="online-list">
          {onlineUsers.map((u) => (
            <li key={u}><span className="dot" /> {u}</li>
          ))}
        </ul>
        <div className={`conn-status ${connected ? 'ok' : 'pending'}`}>
          {connected ? 'Connected' : 'Connecting…'}
        </div>
      </aside>

      <main className="chat-main">
        <div className="messages">
          {messages.map((m, i) => (
            <div key={m.id || i} className={`message ${m.type !== 'CHAT' ? 'system' : ''} ${m.sender === user.username ? 'own' : ''}`}>
              {m.type === 'CHAT' ? (
                <>
                  <span className="sender">{m.sender}</span>
                  <p>{m.content}</p>
                </>
              ) : (
                <p className="system-text">{m.content}</p>
              )}
            </div>
          ))}
          <div ref={bottomRef} />
        </div>

        <form className="message-form" onSubmit={handleSend}>
          <input
            placeholder="Type a message…"
            value={input}
            onChange={(e) => setInput(e.target.value)}
            disabled={!connected}
          />
          <button type="submit" disabled={!connected}>Send</button>
        </form>
      </main>
    </div>
  )
}
