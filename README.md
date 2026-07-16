# ChatSphere — Real-Time Chat Application

A full-stack, real-time messaging app built with **Java 21 + Spring Boot** (backend) and **React + Vite** (frontend). Users register/login with JWT auth, create chat rooms, send messages instantly over WebSockets (STOMP), and see who's online in each room in real time.

## Why this project is resume-worthy

It touches almost every skill an entry-level Java/full-stack job description asks for:

- **Java & OOP**: layered architecture (controller → service → repository), DTOs, builders, enums
- **REST APIs**: auth, room, and message history endpoints
- **WebSockets / real-time systems**: STOMP over SockJS, pub-sub broadcast, presence tracking — the "distributed systems" flavor that plain CRUD apps don't show
- **Security**: stateless JWT authentication, BCrypt password hashing, Spring Security filter chain
- **Persistence**: Spring Data JPA, works against H2 locally and PostgreSQL in production
- **Frontend**: React hooks, context API, client-side routing, Axios, STOMP.js client
- **DevOps**: Dockerized backend, deployed to Render; frontend deployed to Netlify; environment-based config

## Architecture

```
┌─────────────┐        HTTPS (REST: auth, rooms, history)      ┌──────────────────┐
│             │ ─────────────────────────────────────────────► │                  │
│   React     │                                                 │   Spring Boot    │
│  (Netlify)  │        WSS (STOMP over SockJS: live chat)       │    (Render)      │
│             │ ◄────────────────────────────────────────────► │                  │
└─────────────┘                                                 └────────┬─────────┘
                                                                          │
                                                                          ▼
                                                                 ┌──────────────────┐
                                                                 │   PostgreSQL     │
                                                                 │  (users, rooms,  │
                                                                 │    messages)     │
                                                                 └──────────────────┘
```

## Project structure

```
chatapp/
├── backend/                # Spring Boot 3 / Java 21
│   ├── src/main/java/com/chatapp/
│   │   ├── config/         # Security + WebSocket config
│   │   ├── security/       # JWT filter, JwtUtil, UserDetailsService
│   │   ├── controller/     # REST + STOMP @MessageMapping controllers
│   │   ├── service/        # Business logic (auth, rooms, messages, presence)
│   │   ├── entity/         # JPA entities: User, Room, Message
│   │   ├── repository/     # Spring Data JPA repositories
│   │   ├── dto/             # Request/response payloads
│   │   ├── event/          # WebSocket disconnect listener (presence cleanup)
│   │   └── exception/      # Centralized error handling
│   ├── pom.xml
│   └── Dockerfile
├── frontend/                # React + Vite
│   ├── src/
│   │   ├── pages/           # Login, Register, Rooms, ChatRoom
│   │   ├── context/         # AuthContext (JWT session state)
│   │   ├── services/         # api.js (Axios), socket.js (STOMP client)
│   │   └── App.jsx
│   ├── netlify.toml
│   └── package.json
└── render.yaml               # Render Blueprint for one-click backend deploy
```

## Running locally

**Backend** (needs Java 21 + Maven):
```bash
cd backend
mvn spring-boot:run
```
Runs on `http://localhost:8080` with an in-memory H2 database — no setup needed.

**Frontend** (needs Node 18+):
```bash
cd frontend
npm install
cp .env.example .env      # VITE_API_BASE_URL=http://localhost:8080
npm run dev
```
Runs on `http://localhost:5173`.

Open two browser windows, register two different users, join the same room, and chat — you'll see messages and online status update instantly in both.

## Deploying it yourself

### 1. Push to GitHub
```bash
cd chatapp
git init
git add .
git commit -m "Initial commit: real-time chat app"
git branch -M main
git remote add origin https://github.com/<your-username>/chatsphere.git
git push -u origin main
```

### 2. Deploy the backend to Render (free tier)
1. Go to [render.com](https://render.com) → **New → Blueprint** → connect your GitHub repo. Render will read `render.yaml` and provision the web service + free Postgres DB automatically.
2. Alternatively, deploy manually: **New → Web Service**, root directory `backend`, environment **Docker**.
3. Once live, copy the backend URL (e.g. `https://chatapp-backend.onrender.com`).
4. Update the `ALLOWED_ORIGINS` env var on Render to your Netlify URL once you have it (step 3).

> Netlify only serves static sites, so the Java backend can't live there — Render (or Railway/Fly.io) is the right home for it. This split (static frontend + separately hosted API) is standard practice and worth explaining in interviews.

### 3. Deploy the frontend to Netlify
1. Go to [netlify.com](https://app.netlify.com) → **Add new site → Import from Git** → select your repo.
2. Set **Base directory**: `frontend`, **Build command**: `npm run build`, **Publish directory**: `frontend/dist`.
3. Add an environment variable: `VITE_API_BASE_URL` = your Render backend URL from step 2.
4. Deploy. Netlify gives you a live URL like `https://chatsphere.netlify.app`.
5. Go back to Render and set `ALLOWED_ORIGINS` to that Netlify URL (so CORS/WebSocket handshakes are accepted).

### 4. Verify
Open your Netlify URL, register a user, create a room, and chat. Check `https://your-backend.onrender.com/actuator/health` isn't required — just hitting the app is enough.

> Free-tier Render services spin down after inactivity, so the first request after idling can take ~30–60s to wake up. Mention this if you demo it live.

## Suggested resume bullets

- Built and deployed a full-stack real-time chat application using **Java 21, Spring Boot, Spring Security (JWT), Spring Data JPA, and WebSocket (STOMP)**, supporting multiple chat rooms with live presence tracking.
- Designed a stateless REST + WebSocket API architecture with **JWT-based authentication**, BCrypt password hashing, and role-based route protection.
- Built a responsive **React** frontend with client-side routing, context-based auth state, and a STOMP/SockJS client for sub-second message delivery.
- Containerized the backend with **Docker** and deployed it on Render with a managed PostgreSQL database; deployed the frontend on Netlify with CI-based builds from GitHub.

## Possible extensions (mention these in interviews as "next steps")
- Redis-backed presence/pub-sub for horizontal scaling across multiple backend instances
- Typing indicators and read receipts
- Direct (1:1) messages in addition to rooms
- Message pagination/infinite scroll instead of a fixed history window
- Refresh tokens instead of a single long-lived JWT
