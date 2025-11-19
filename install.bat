@echo off
echo.
echo ============================================================
echo   LINKA MARKETPLACE - INSTALLATION SCRIPT
echo ============================================================
echo.

echo [1/4] Installing Frontend Dependencies...
cd Linka-Frontend\linka-marketplace-ui
call npm install
if errorlevel 1 (
    echo ERROR: Frontend installation failed!
    pause
    exit /b 1
)

echo.
echo [2/4] Installing Backend Dependencies...
cd ..\..\Linka-Backend
call mvnw.cmd clean install -DskipTests
if errorlevel 1 (
    echo ERROR: Backend installation failed!
    pause
    exit /b 1
)

echo.
echo [3/4] Setting up Environment Files...
cd ..\Linka-Frontend\linka-marketplace-ui
if not exist .env.local (
    copy .env.example .env.local
    echo Created .env.local from .env.example
    echo Please update .env.local with your configuration
)

echo.
echo [4/4] Verifying Installation...
echo.
echo Checking Node.js version...
node --version
echo.
echo Checking npm version...
npm --version
echo.
echo Checking Java version...
java -version
echo.

echo ============================================================
echo   INSTALLATION COMPLETE!
echo ============================================================
echo.
echo Next steps:
echo   1. Update .env.local with your configuration
echo   2. Start the application:
echo      - Full stack: launch-multiplatform.bat full
echo      - Web only:   launch-multiplatform.bat web
echo      - Desktop:    launch-multiplatform.bat electron
echo      - Docker:     launch-multiplatform.bat docker
echo.
echo For mobile development:
echo   - Android: launch-multiplatform.bat mobile:android
echo   - iOS:     Requires macOS
echo.
echo See MULTIPLATFORM_SETUP.md for detailed instructions
echo.
pause
