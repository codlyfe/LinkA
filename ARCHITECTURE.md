# Linka Marketplace - Multi-Platform Architecture

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                         LINKA MARKETPLACE                                    │
│                    Multi-Platform Application                                │
└─────────────────────────────────────────────────────────────────────────────┘

                                    │
                    ┌───────────────┼───────────────┐
                    │               │               │
                    ▼               ▼               ▼
        
    ┌───────────────────┐  ┌───────────────────┐  ┌───────────────────┐
    │   WEB PLATFORM    │  │ DESKTOP PLATFORM  │  │ MOBILE PLATFORM   │
    │   (Browser)       │  │   (Electron)      │  │   (Capacitor)     │
    └───────────────────┘  └───────────────────┘  └───────────────────┘
            │                       │                       │
            │                       │                       │
    ┌───────┴────────┐     ┌───────┴────────┐     ┌───────┴────────┐
    │                │     │                │     │                │
    ▼                ▼     ▼                ▼     ▼                ▼
┌────────┐      ┌────────┐ ┌────────┐  ┌────────┐ ┌────────┐  ┌────────┐
│Chrome  │      │Firefox │ │Windows │  │ macOS  │ │Android │  │  iOS   │
│Safari  │      │ Edge   │ │ Linux  │  │        │ │        │  │        │
└────────┘      └────────┘ └────────┘  └────────┘ └────────┘  └────────┘


═══════════════════════════════════════════════════════════════════════════════
                            SHARED CODEBASE
═══════════════════════════════════════════════════════════════════════════════

┌─────────────────────────────────────────────────────────────────────────────┐
│                         React 18 + TypeScript                                │
│                                                                              │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐   │
│  │   UI Layer   │  │  Components  │  │    Hooks     │  │    Utils     │   │
│  │  (Shadcn/UI) │  │   (React)    │  │   (Custom)   │  │  (Platform)  │   │
│  └──────────────┘  └──────────────┘  └──────────────┘  └──────────────┘   │
│                                                                              │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐   │
│  │   Routing    │  │     State    │  │     API      │  │     Auth     │   │
│  │ (React Router│  │  Management  │  │   (Axios)    │  │    (JWT)     │   │
│  └──────────────┘  └──────────────┘  └──────────────┘  └──────────────┘   │
│                                                                              │
│  ┌──────────────────────────────────────────────────────────────────────┐  │
│  │                    Platform Detection Layer                           │  │
│  │  - Detects: Web | Electron | iOS | Android                          │  │
│  │  - Provides: Platform-specific APIs and features                     │  │
│  └──────────────────────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────────────────────┘


═══════════════════════════════════════════════════════════════════════════════
                        PLATFORM-SPECIFIC LAYERS
═══════════════════════════════════════════════════════════════════════════════

┌─────────────────────┐  ┌─────────────────────┐  ┌─────────────────────┐
│   WEB PLATFORM      │  │  DESKTOP PLATFORM   │  │  MOBILE PLATFORM    │
├─────────────────────┤  ├─────────────────────┤  ├─────────────────────┤
│                     │  │                     │  │                     │
│ • Vite Build        │  │ • Electron Main     │  │ • Capacitor Core    │
│ • Service Worker    │  │ • Electron Preload  │  │ • Native Plugins    │
│ • PWA Manifest      │  │ • Native Menus      │  │ • Splash Screen     │
│ • Browser APIs      │  │ • System Tray       │  │ • Status Bar        │
│ • Responsive Design │  │ • Auto Updates      │  │ • Camera Access     │
│ • Offline Support   │  │ • File System       │  │ • Push Notifications│
│                     │  │ • Window Management │  │ • Haptic Feedback   │
│                     │  │ • Keyboard Shortcuts│  │ • Geolocation       │
└─────────────────────┘  └─────────────────────┘  └─────────────────────┘


═══════════════════════════════════════════════════════════════════════════════
                              BACKEND API
═══════════════════════════════════════════════════════════════════════════════

┌─────────────────────────────────────────────────────────────────────────────┐
│                      Spring Boot 3 REST API                                  │
│                                                                              │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐   │
│  │ Controllers  │  │   Services   │  │ Repositories │  │   Entities   │   │
│  │   (REST)     │  │  (Business)  │  │    (JPA)     │  │   (Models)   │   │
│  └──────────────┘  └──────────────┘  └──────────────┘  └──────────────┘   │
│                                                                              │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐   │
│  │   Security   │  │     JWT      │  │    CORS      │  │   Validation │   │
│  │   (Spring)   │  │    (Auth)    │  │   (Config)   │  │   (Hibernate)│   │
│  └──────────────┘  └──────────────┘  └──────────────┘  └──────────────┘   │
└─────────────────────────────────────────────────────────────────────────────┘
                                    │
                                    ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                         PostgreSQL Database                                  │
│  • Users  • Listings  • Messages  • Conversations  • Verification           │
└─────────────────────────────────────────────────────────────────────────────┘
                                    │
                                    ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                            Redis Cache                                       │
│  • Session Storage  • API Caching  • Rate Limiting                          │
└─────────────────────────────────────────────────────────────────────────────┘


═══════════════════════════════════════════════════════════════════════════════
                          BUILD & DEPLOYMENT
═══════════════════════════════════════════════════════════════════════════════

┌─────────────────────────────────────────────────────────────────────────────┐
│                         BUILD PROCESS                                        │
│                                                                              │
│  Source Code (TypeScript + React)                                           │
│         │                                                                    │
│         ├──► Vite Build ──────────────────────► dist/ (Web)                │
│         │                                                                    │
│         ├──► Electron Builder ─────────────────► electron-dist/             │
│         │    ├─► Windows (NSIS, Portable)                                   │
│         │    ├─► macOS (DMG, ZIP)                                           │
│         │    └─► Linux (AppImage, DEB, RPM, Snap)                           │
│         │                                                                    │
│         └──► Capacitor Sync ───────────────────► android/ & ios/            │
│              ├─► Android Studio ──────────────► APK                         │
│              └─► Xcode ────────────────────────► IPA                        │
└─────────────────────────────────────────────────────────────────────────────┘


═══════════════════════════════════════════════════════════════════════════════
                        LAUNCH COMMANDS
═══════════════════════════════════════════════════════════════════════════════

┌─────────────────────────────────────────────────────────────────────────────┐
│  ONE COMMAND TO LAUNCH ALL PLATFORMS                                        │
│                                                                              │
│  Windows:        launch-multiplatform.bat [mode]                            │
│  Unix/Mac:       ./launch-multiplatform.sh [mode]                           │
│                                                                              │
│  Modes:                                                                      │
│    • dev              → Web + Desktop                                       │
│    • web              → Web only                                            │
│    • electron         → Desktop only                                        │
│    • mobile:android   → Android app                                         │
│    • mobile:ios       → iOS app (macOS only)                                │
│    • build            → Build all platforms                                 │
│    • docker           → Docker containers                                   │
│    • full             → Backend + Frontend + Desktop                        │
└─────────────────────────────────────────────────────────────────────────────┘


═══════════════════════════════════════════════════════════════════════════════
                        PLATFORM FEATURES MATRIX
═══════════════════════════════════════════════════════════════════════════════

Feature                 │ Web │ Desktop │ Android │ iOS │
────────────────────────┼─────┼─────────┼─────────┼─────┤
Responsive UI           │  ✓  │    ✓    │    ✓    │  ✓  │
Authentication          │  ✓  │    ✓    │    ✓    │  ✓  │
Real-time Updates       │  ✓  │    ✓    │    ✓    │  ✓  │
Offline Support         │  ✓  │    ✓    │    ✓    │  ✓  │
Push Notifications      │  ✗  │    ✓    │    ✓    │  ✓  │
Native Menus            │  ✗  │    ✓    │    ✗    │  ✗  │
System Tray             │  ✗  │    ✓    │    ✗    │  ✗  │
Auto Updates            │  ✗  │    ✓    │    ✗    │  ✗  │
File System Access      │  ✗  │    ✓    │    ✗    │  ✗  │
Camera Access           │  ✓  │    ✗    │    ✓    │  ✓  │
Geolocation             │  ✓  │    ✓    │    ✓    │  ✓  │
Haptic Feedback         │  ✗  │    ✗    │    ✓    │  ✓  │
PWA Install             │  ✓  │    ✗    │    ✗    │  ✗  │


═══════════════════════════════════════════════════════════════════════════════
                        TECHNOLOGY STACK
═══════════════════════════════════════════════════════════════════════════════

Frontend:
  • React 18.3.1
  • TypeScript 5.8.3
  • Vite 5.4.19
  • Tailwind CSS 3.4.17
  • Shadcn/UI Components
  • React Router 6.30.1

Desktop:
  • Electron 32.0.0
  • Electron Builder 25.0.0

Mobile:
  • Capacitor 6.0.0
  • Native iOS/Android SDKs

Backend:
  • Spring Boot 3
  • PostgreSQL 15
  • Redis 7
  • JWT Authentication

DevOps:
  • Docker & Docker Compose
  • Nginx Reverse Proxy
  • CI/CD with GitHub Actions
