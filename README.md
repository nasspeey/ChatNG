# ChatNG — Connect. Chat. Share.

Full-stack real-time messaging platform featuring a native **Kotlin + Jetpack Compose** Android client (`android/`) and a **Bun + Express + MongoDB + Socket.IO** backend (`backend/`).

## Features (18 Screens)
- **Onboarding & Auth:** Splash, 3-step Onboarding, Sign In, Create Account, Forgot Password, Social Sign-In
- **Real-Time Messaging:** Chats list with online indicators, 1-on-1 Chat Conversation, Group Chats, typing indicators
- **Social & Communities:** Friends List (`All Friends` / `Recently Added`), Friend Requests (`Incoming` / `Outgoing`), Find Friends, Groups (`My Groups` / `Discover` / `Create Group`), 24h Stories feed
- **Profile & Settings:** Profile with stats & Edit Profile, Light/Dark Mode toggles, Privacy Settings, Blocked Users, Notifications, About ChatNG

## Running the Backend
```powershell
cd backend
bun install
bun run seed   # Seeds demo users (e.g. anass@chatng.app / password123)
bun run dev    # Starts API & Socket.IO on port 3000
```

## Building the Android App
Open `android/` in Android Studio or build via Gradle (`gradle assembleDebug` / `gradle assembleRelease`).
Default emulator API URL: `http://10.0.2.2:3000` (override with `CHATNG_API_URL`).
