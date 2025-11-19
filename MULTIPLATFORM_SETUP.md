# Linka Marketplace - Multi-Platform Setup Guide

## 🚀 Quick Start - Launch All Platforms

### One Command Launch

**Windows:**
```bash
launch-multiplatform.bat
```

**Linux/macOS:**
```bash
./launch-multiplatform.sh
```

This will start both the web application and Electron desktop app in development mode.

---

## 📱 Platform-Specific Instructions

### 1. Web Application (Browser)

**Development:**
```bash
cd Linka-Frontend/linka-marketplace-ui
npm install
npm run dev
```

Access at: `http://localhost:8080`

**Production Build:**
```bash
npm run build
```

---

### 2. Desktop Application (Electron)

**Prerequisites:**
- Node.js 18+ installed
- All frontend dependencies installed

**Development:**
```bash
cd Linka-Frontend/linka-marketplace-ui
npm install
npm run electron:dev
```

**Build for Your Platform:**
```bash
# Windows
npm run electron:build:win

# macOS
npm run electron:build:mac

# Linux
npm run electron:build:linux

# All platforms
npm run electron:build:all
```

**Output:** `Linka-Frontend/linka-marketplace-ui/electron-dist/`

---

### 3. Mobile Application (iOS & Android)

#### Initial Setup

**Install Capacitor:**
```bash
cd Linka-Frontend/linka-marketplace-ui
npm install
```

**Initialize Mobile Platforms:**
```bash
# Add Android
npm run mobile:add:android

# Add iOS (macOS only)
npm run mobile:add:ios
```

#### Android Development

**Prerequisites:**
- Android Studio installed
- Android SDK configured
- Java JDK 17+ installed

**Run on Android:**
```bash
npm run mobile:run:android
```

**Or manually:**
```bash
npm run mobile:sync:android
npm run mobile:open:android
# Then run from Android Studio
```

**Build APK:**
```bash
npm run mobile:build:android
```

**Output:** `android/app/build/outputs/apk/release/`

#### iOS Development

**Prerequisites:**
- macOS with Xcode installed
- iOS development certificates
- CocoaPods installed

**Run on iOS:**
```bash
npm run mobile:run:ios
```

**Or manually:**
```bash
npm run mobile:sync:ios
npm run mobile:open:ios
# Then run from Xcode
```

**Build IPA:**
```bash
npm run mobile:build:ios
```

---

## 🎯 Launch Modes

### Available Modes

| Mode | Description | Command (Windows) | Command (Unix) |
|------|-------------|-------------------|----------------|
| `dev` | Web + Electron | `launch-multiplatform.bat dev` | `./launch-multiplatform.sh dev` |
| `web` | Web only | `launch-multiplatform.bat web` | `./launch-multiplatform.sh web` |
| `electron` | Desktop only | `launch-multiplatform.bat electron` | `./launch-multiplatform.sh electron` |
| `mobile:android` | Android app | `launch-multiplatform.bat mobile:android` | `./launch-multiplatform.sh mobile:android` |
| `mobile:ios` | iOS app | N/A | `./launch-multiplatform.sh mobile:ios` |
| `build` | Build all | `launch-multiplatform.bat build` | `./launch-multiplatform.sh build` |
| `docker` | Docker stack | `launch-multiplatform.bat docker` | `./launch-multiplatform.sh docker` |
| `backend` | Backend only | `launch-multiplatform.bat backend` | `./launch-multiplatform.sh backend` |
| `full` | Backend + Frontend + Desktop | `launch-multiplatform.bat full` | `./launch-multiplatform.sh full` |

---

## 🔧 Full Stack Development

### Start Everything (Backend + Frontend + Desktop)

**Windows:**
```bash
launch-multiplatform.bat full
```

**Linux/macOS:**
```bash
./launch-multiplatform.sh full
```

This starts:
- Backend API (Spring Boot) on `http://localhost:8080/api`
- Frontend Web (Vite) on `http://localhost:8080`
- Desktop App (Electron)

### Using Docker

**Start all services:**
```bash
docker-compose up --build
```

**Or:**
```bash
launch-multiplatform.bat docker
# or
./launch-multiplatform.sh docker
```

Services:
- Frontend: `http://localhost:3000`
- Backend: `http://localhost:8080`
- PostgreSQL: `localhost:5432`
- Redis: `localhost:6379`

---

## 📦 Building for Production

### Build All Platforms at Once

```bash
cd Linka-Frontend/linka-marketplace-ui
npm run build:all
```

This will:
1. Build web application → `dist/`
2. Build desktop apps → `electron-dist/`
3. Sync mobile platforms → `android/` and `ios/`

### Individual Platform Builds

**Web:**
```bash
npm run build
```

**Desktop (Windows):**
```bash
npm run electron:build:win
```
Output: `.exe` installer and portable version

**Desktop (macOS):**
```bash
npm run electron:build:mac
```
Output: `.dmg` and `.zip` for both Intel and Apple Silicon

**Desktop (Linux):**
```bash
npm run electron:build:linux
```
Output: `.AppImage`, `.deb`, `.rpm`, `.snap`

**Android:**
```bash
npm run mobile:build:android
```
Output: `android/app/build/outputs/apk/release/app-release.apk`

**iOS:**
```bash
npm run mobile:build:ios
```
Output: Archive in Xcode

---

## 🛠️ Development Workflow

### Recommended Setup

1. **First Time Setup:**
   ```bash
   # Install frontend dependencies
   cd Linka-Frontend/linka-marketplace-ui
   npm install
   
   # Install backend dependencies
   cd ../../Linka-Backend
   ./mvnw clean install
   ```

2. **Daily Development:**
   ```bash
   # Start everything
   launch-multiplatform.bat full  # Windows
   ./launch-multiplatform.sh full # Unix
   ```

3. **Mobile Development:**
   ```bash
   # First time only
   npm run mobile:add:android
   npm run mobile:add:ios
   
   # Daily development
   npm run mobile:run:android
   npm run mobile:run:ios
   ```

### Hot Reload

- **Web:** Automatic hot reload with Vite
- **Desktop:** Restart Electron to see changes
- **Mobile:** Sync and rebuild with `npm run mobile:sync`

---

## 📱 Platform-Specific Features

### Desktop (Electron)
- Native menus and keyboard shortcuts
- System tray integration
- Auto-updates support
- Native notifications
- File system access

### Mobile (Capacitor)
- Native splash screen
- Status bar customization
- Push notifications
- Camera and photo access
- Geolocation
- Haptic feedback
- Network status

---

## 🔍 Troubleshooting

### Common Issues

**Port Already in Use:**
```bash
# Kill process on port 8080 (Windows)
netstat -ano | findstr :8080
taskkill /PID <PID> /F

# Kill process on port 8080 (Unix)
lsof -ti:8080 | xargs kill -9
```

**Electron Won't Start:**
```bash
# Clear cache and reinstall
rm -rf node_modules package-lock.json
npm install
```

**Mobile Build Fails:**
```bash
# Android: Clean and rebuild
cd android
./gradlew clean
cd ..
npm run mobile:sync:android

# iOS: Clean build folder
cd ios/App
xcodebuild clean
cd ../..
npm run mobile:sync:ios
```

**Backend Connection Issues:**
- Check `.env.local` has correct `VITE_API_URL`
- Ensure backend is running on `http://localhost:8080`
- Check CORS settings in backend

---

## 📚 Additional Resources

### Configuration Files

- **Capacitor:** `capacitor.config.ts`
- **Electron:** `electron/main.js`, `electron/preload.js`
- **Electron Builder:** `electron-builder.json`
- **Vite:** `vite.config.ts`
- **Docker:** `docker-compose.yml`

### Environment Variables

Create `.env.local` in `Linka-Frontend/linka-marketplace-ui/`:

```env
VITE_API_URL=http://localhost:8080
VITE_APP_NAME=Linka Marketplace
VITE_APP_VERSION=1.0.0
VITE_ENABLE_CHAT=true
VITE_ENABLE_VERIFICATION=true
VITE_ENABLE_PAYMENTS=true
```

---

## 🎉 Quick Reference

### Most Common Commands

```bash
# Start development (web + desktop)
npm run start:all

# Start web only
npm run dev

# Start desktop only
npm run electron:dev

# Build everything
npm run build:all

# Run on Android
npm run mobile:run:android

# Run on iOS (macOS only)
npm run mobile:run:ios

# Start with Docker
docker-compose up
```

---

## 📞 Support

For issues or questions:
- GitHub Issues: [github.com/linka-ug/issues](https://github.com/linka-ug/issues)
- Documentation: [docs.linka.ug](https://docs.linka.ug)
- Email: support@linka.ug
