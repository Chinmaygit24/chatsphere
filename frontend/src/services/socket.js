import { Client } from '@stomp/stompjs'
import SockJS from 'sockjs-client'
import { API_BASE_URL } from './api'

/**
 * Thin wrapper around a STOMP client over SockJS.
 * One instance is created per chat room session.
 */
export function createChatSocket({ onConnect }) {
  const client = new Client({
    webSocketFactory: () => new SockJS(`${API_BASE_URL}/ws`),
    reconnectDelay: 4000,
    onConnect: () => onConnect(client),
    debug: () => {}, // silence verbose STOMP logs
  })

  client.activate()
  return client
}

export function subscribeToRoom(client, roomId, onMessage, onPresence) {
  client.subscribe(`/topic/room/${roomId}`, (frame) => {
    onMessage(JSON.parse(frame.body))
  })
  client.subscribe(`/topic/room/${roomId}/presence`, (frame) => {
    onPresence(JSON.parse(frame.body))
  })
}

export function sendJoin(client, roomId, sender) {
  client.publish({
    destination: `/app/chat.join/${roomId}`,
    body: JSON.stringify({ sender, content: '', roomId }),
  })
}

export function sendChatMessage(client, roomId, sender, content) {
  client.publish({
    destination: `/app/chat.sendMessage/${roomId}`,
    body: JSON.stringify({ sender, content, roomId }),
  })
}
