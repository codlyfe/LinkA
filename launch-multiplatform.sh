#!/bin/bash

# Colors for terminal output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
CYAN='\033[0;36m'
BOLD='\033[1m'
NC='\033[0m' # No Color

echo ""
echo -e "${CYAN}============================================================${NC}"
echo -e "${BOLD}  LINKA MARKETPLACE - MULTI-PLATFORM LAUNCHER${NC}"
echo -e "${CYAN}============================================================${NC}"
echo ""

MODE=${1:-dev}

echo -e "${BLUE}Platform: $(uname)${NC}"
echo -e "${BLUE}Mode: $MODE${NC}"
echo ""

case $MODE in
  dev)
    echo -e "${GREEN}Starting development mode (Web + Electron)...${NC}"
    echo ""
    cd Linka-Frontend/linka-marketplace-ui
    npm run start:all dev
    ;;

  web)
    echo -e "${GREEN}Starting web development server...${NC}"
    echo ""
    cd Linka-Frontend/linka-marketplace-ui
    npm run dev
    ;;

  electron)
    echo -e "${BLUE}Starting Electron desktop app...${NC}"
    echo ""
    cd Linka-Frontend/linka-marketplace-ui
    npm run electron:dev
    ;;

  mobile:android)
    echo -e "${YELLOW}Starting Android mobile app...${NC}"
    echo ""
    cd Linka-Frontend/linka-marketplace-ui
    npm run mobile:run:android
    ;;

  mobile:ios)
    if [[ "$OSTYPE" == "darwin"* ]]; then
      echo -e "${YELLOW}Starting iOS mobile app...${NC}"
      echo ""
      cd Linka-Frontend/linka-marketplace-ui
      npm run mobile:run:ios
    else
      echo -e "${RED}iOS development requires macOS${NC}"
      echo "Please use a Mac to build iOS apps"
    fi
    ;;

  build)
    echo -e "${CYAN}Building all platforms...${NC}"
    echo ""
    cd Linka-Frontend/linka-marketplace-ui
    npm run build:all
    ;;

  docker)
    echo -e "${CYAN}Starting full stack with Docker...${NC}"
    echo ""
    docker-compose up --build
    ;;

  backend)
    echo -e "${GREEN}Starting backend server...${NC}"
    echo ""
    cd Linka-Backend
    ./mvnw spring-boot:run
    ;;

  full)
    echo -e "${CYAN}Starting full stack (Backend + Frontend + Electron)...${NC}"
    echo ""
    echo -e "${GREEN}Starting backend in background...${NC}"
    cd Linka-Backend
    ./mvnw spring-boot:run &
    BACKEND_PID=$!
    cd ..
    
    echo -e "${GREEN}Waiting for backend to start...${NC}"
    sleep 10
    
    echo -e "${GREEN}Starting frontend and electron...${NC}"
    cd Linka-Frontend/linka-marketplace-ui
    npm run start:all dev
    
    # Cleanup on exit
    trap "kill $BACKEND_PID 2>/dev/null" EXIT
    ;;

  help|*)
    echo ""
    echo -e "${BOLD}Available commands:${NC}"
    echo ""
    echo -e "  ${CYAN}./launch-multiplatform.sh [mode]${NC}"
    echo ""
    echo -e "${BOLD}Modes:${NC}"
    echo -e "  ${GREEN}dev${NC}              - Start web + electron (default)"
    echo -e "  ${GREEN}web${NC}              - Start web only"
    echo -e "  ${BLUE}electron${NC}         - Start electron only"
    echo -e "  ${YELLOW}mobile:android${NC}   - Run Android app"
    echo -e "  ${YELLOW}mobile:ios${NC}       - Run iOS app (macOS only)"
    echo -e "  ${CYAN}build${NC}            - Build all platforms"
    echo -e "  ${CYAN}docker${NC}           - Start with Docker"
    echo -e "  ${GREEN}backend${NC}          - Start backend only"
    echo -e "  ${CYAN}full${NC}             - Start backend + frontend + electron"
    echo -e "  ${CYAN}help${NC}             - Show this help"
    echo ""
    echo -e "${BOLD}Examples:${NC}"
    echo -e "  ${GREEN}./launch-multiplatform.sh${NC}"
    echo -e "  ${GREEN}./launch-multiplatform.sh web${NC}"
    echo -e "  ${GREEN}./launch-multiplatform.sh docker${NC}"
    echo -e "  ${GREEN}./launch-multiplatform.sh full${NC}"
    echo ""
    ;;
esac
