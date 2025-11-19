@echo off
setlocal enabledelayedexpansion

echo.
echo ============================================================
echo   LINKA MARKETPLACE - MULTI-PLATFORM LAUNCHER
echo ============================================================
echo.

set MODE=%1
if "%MODE%"=="" set MODE=dev

echo Platform: Windows
echo Mode: %MODE%
echo.

if "%MODE%"=="dev" goto :dev
if "%MODE%"=="web" goto :web
if "%MODE%"=="electron" goto :electron
if "%MODE%"=="mobile:android" goto :android
if "%MODE%"=="mobile:ios" goto :ios
if "%MODE%"=="build" goto :build
if "%MODE%"=="docker" goto :docker
if "%MODE%"=="backend" goto :backend
if "%MODE%"=="full" goto :full
goto :help

:dev
echo Starting development mode (Web + Electron)...
echo.
cd Linka-Frontend\linka-marketplace-ui
call npm run start:all dev
goto :end

:web
echo Starting web development server...
echo.
cd Linka-Frontend\linka-marketplace-ui
call npm run dev
goto :end

:electron
echo Starting Electron desktop app...
echo.
cd Linka-Frontend\linka-marketplace-ui
call npm run electron:dev
goto :end

:android
echo Starting Android mobile app...
echo.
cd Linka-Frontend\linka-marketplace-ui
call npm run mobile:run:android
goto :end

:ios
echo iOS development requires macOS
echo Please use a Mac to build iOS apps
goto :end

:build
echo Building all platforms...
echo.
cd Linka-Frontend\linka-marketplace-ui
call npm run build:all
goto :end

:docker
echo Starting full stack with Docker...
echo.
docker-compose up --build
goto :end

:backend
echo Starting backend server...
echo.
cd Linka-Backend
call mvnw spring-boot:run
goto :end

:full
echo Starting full stack (Backend + Frontend + Electron)...
echo.
echo Starting backend in background...
start "Linka Backend" cmd /c "cd Linka-Backend && mvnw spring-boot:run"
timeout /t 10 /nobreak > nul
echo Starting frontend and electron...
cd Linka-Frontend\linka-marketplace-ui
call npm run start:all dev
goto :end

:help
echo.
echo Available commands:
echo.
echo   launch-multiplatform.bat [mode]
echo.
echo Modes:
echo   dev              - Start web + electron (default)
echo   web              - Start web only
echo   electron         - Start electron only
echo   mobile:android   - Run Android app
echo   mobile:ios       - Run iOS app (macOS only)
echo   build            - Build all platforms
echo   docker           - Start with Docker
echo   backend          - Start backend only
echo   full             - Start backend + frontend + electron
echo   help             - Show this help
echo.
echo Examples:
echo   launch-multiplatform.bat
echo   launch-multiplatform.bat web
echo   launch-multiplatform.bat docker
echo   launch-multiplatform.bat full
echo.
goto :end

:end
endlocal
