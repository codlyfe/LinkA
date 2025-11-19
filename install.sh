#!/bin/bash

# Colors
GREEN='\033[0;32m'
BLUE='\033[0;34m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo ""
echo -e "${BLUE}============================================================${NC}"
echo -e "${BLUE}  LINKA MARKETPLACE - INSTALLATION SCRIPT${NC}"
echo -e "${BLUE}============================================================${NC}"
echo ""

# Check prerequisites
echo -e "${YELLOW}Checking prerequisites...${NC}"

if ! command -v node &> /dev/null; then
    echo -e "${RED}ERROR: Node.js is not installed${NC}"
    echo "Please install Node.js 18+ from https://nodejs.org/"
    exit 1
fi

if ! command -v npm &> /dev/null; then
    echo -e "${RED}ERROR: npm is not installed${NC}"
    exit 1
fi

if ! command -v java &> /dev/null; then
    echo -e "${RED}ERROR: Java is not installed${NC}"
    echo "Please install Java JDK 17+ from https://adoptium.net/"
    exit 1
fi

echo -e "${GREEN}✓ All prerequisites found${NC}"
echo ""

# Install frontend dependencies
echo -e "${BLUE}[1/4] Installing Frontend Dependencies...${NC}"
cd Linka-Frontend/linka-marketplace-ui
npm install
if [ $? -ne 0 ]; then
    echo -e "${RED}ERROR: Frontend installation failed!${NC}"
    exit 1
fi
echo -e "${GREEN}✓ Frontend dependencies installed${NC}"

# Install backend dependencies
echo ""
echo -e "${BLUE}[2/4] Installing Backend Dependencies...${NC}"
cd ../../Linka-Backend
./mvnw clean install -DskipTests
if [ $? -ne 0 ]; then
    echo -e "${RED}ERROR: Backend installation failed!${NC}"
    exit 1
fi
echo -e "${GREEN}✓ Backend dependencies installed${NC}"

# Setup environment files
echo ""
echo -e "${BLUE}[3/4] Setting up Environment Files...${NC}"
cd ../Linka-Frontend/linka-marketplace-ui
if [ ! -f .env.local ]; then
    cp .env.example .env.local
    echo -e "${GREEN}✓ Created .env.local from .env.example${NC}"
    echo -e "${YELLOW}⚠ Please update .env.local with your configuration${NC}"
else
    echo -e "${GREEN}✓ .env.local already exists${NC}"
fi

# Verify installation
echo ""
echo -e "${BLUE}[4/4] Verifying Installation...${NC}"
echo ""
echo -e "${YELLOW}Node.js version:${NC}"
node --version
echo ""
echo -e "${YELLOW}npm version:${NC}"
npm --version
echo ""
echo -e "${YELLOW}Java version:${NC}"
java -version
echo ""

# Make scripts executable
cd ../..
chmod +x launch-multiplatform.sh
chmod +x deploy.sh

echo ""
echo -e "${GREEN}============================================================${NC}"
echo -e "${GREEN}  INSTALLATION COMPLETE!${NC}"
echo -e "${GREEN}============================================================${NC}"
echo ""
echo -e "${YELLOW}Next steps:${NC}"
echo "  1. Update .env.local with your configuration"
echo "  2. Start the application:"
echo -e "     ${BLUE}- Full stack:${NC} ./launch-multiplatform.sh full"
echo -e "     ${BLUE}- Web only:${NC}   ./launch-multiplatform.sh web"
echo -e "     ${BLUE}- Desktop:${NC}    ./launch-multiplatform.sh electron"
echo -e "     ${BLUE}- Docker:${NC}     ./launch-multiplatform.sh docker"
echo ""
echo -e "${YELLOW}For mobile development:${NC}"
echo -e "  ${BLUE}- Android:${NC} ./launch-multiplatform.sh mobile:android"
if [[ "$OSTYPE" == "darwin"* ]]; then
    echo -e "  ${BLUE}- iOS:${NC}     ./launch-multiplatform.sh mobile:ios"
else
    echo -e "  ${BLUE}- iOS:${NC}     Requires macOS"
fi
echo ""
echo "See MULTIPLATFORM_SETUP.md for detailed instructions"
echo ""
