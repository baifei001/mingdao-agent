#!/bin/bash
# 明道云 Agent 生产模式启动脚本
# 自动构建并启动应用
set -e

PROJECT_ROOT="$(cd "$(dirname "$0")" && pwd)"
JAR_NAME="mingdao-agent-web-1.0.0-SNAPSHOT.jar"
JAR_PATH="$PROJECT_ROOT/mingdao-agent-web/target/$JAR_NAME"
FRONTEND_DIR="$PROJECT_ROOT/mingdao-agent-frontend"
FRONTEND_DIST="$FRONTEND_DIR/dist"
FRONTEND_TARGET="$PROJECT_ROOT/mingdao-agent-web/src/main/resources/static"

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
CYAN='\033[0;36m'
NC='\033[0m'

echo -e "${CYAN}========================================${NC}"
echo -e "${CYAN}    明道云 Agent 生产模式启动${NC}"
echo -e "${CYAN}========================================${NC}"
echo ""

# 步骤1：构建前端
if [ ! -d "$FRONTEND_DIST" ] || [ "$FRONTEND_DIR/package.json" -nt "$FRONTEND_DIST" ]; then
    echo -e "${YELLOW}[1/3]${NC} 构建前端..."
    cd "$FRONTEND_DIR"
    npm install --silent
    npm run build
    cd "$PROJECT_ROOT"
else
    echo -e "${YELLOW}[1/3]${NC} 前端 dist/ 已是最新"
fi

# 步骤2：复制前端到后端静态资源目录
echo -e "${YELLOW}[2/3]${NC} 复制前端到后端静态资源..."
rm -rf "$FRONTEND_TARGET"
cp -r "$FRONTEND_DIST" "$FRONTEND_TARGET"

# 步骤3：Maven 构建并启动
echo -e "${YELLOW}[3/3]${NC} 构建并启动应用..."
cd "$PROJECT_ROOT"

# 如果 JAR 不存在或 pom.xml 有更新，重新构建
if [ ! -f "$JAR_PATH" ] || [ "pom.xml" -nt "$JAR_PATH" ]; then
    echo "  重新构建后端..."
    mvn clean package -DskipTests -q
fi

echo ""
echo -e "${GREEN}启动应用...${NC}"
java -jar "$JAR_PATH" \
    --server.port=8080 \
    --mingdao.agent.base-url="${MINGDAO_BASE_URL:-https://your-instance.mingdaoyun.cn}" \
    "$@"
