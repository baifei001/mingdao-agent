#!/bin/bash
# 明道云 Agent 开发模式一键启动脚本
# 同时启动后端 (Spring Boot) 和前端 (Vite dev server)
set -e

PROJECT_ROOT="$(cd "$(dirname "$0")" && pwd)"
FRONTEND_DIR="$PROJECT_ROOT/mingdao-agent-frontend"
BACKEND_PORT=8080
FRONTEND_PORT=5173

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
CYAN='\033[0;36m'
NC='\033[0m' # No Color

# 清理函数
cleanup() {
    echo ""
    echo -e "${YELLOW}正在停止服务...${NC}"
    [ -n "$BACKEND_PID" ] && kill $BACKEND_PID 2>/dev/null && echo -e "${RED}后端已停止${NC}"
    [ -n "$FRONTEND_PID" ] && kill $FRONTEND_PID 2>/dev/null && echo -e "${RED}前端已停止${NC}"
    exit 0
}
trap cleanup SIGINT SIGTERM

echo -e "${CYAN}========================================${NC}"
echo -e "${CYAN}    明道云 Agent 开发环境启动${NC}"
echo -e "${CYAN}========================================${NC}"
echo ""

# 步骤1：检查并安装前端依赖
echo -e "${YELLOW}[1/4]${NC} 检查前端依赖..."
cd "$FRONTEND_DIR"
if [ ! -d "node_modules" ]; then
    echo "  首次运行，安装依赖..."
    npm install --silent
else
    echo "  依赖已安装"
fi

# 步骤2：启动后端
echo -e "${YELLOW}[2/4]${NC} 启动后端服务 (端口 $BACKEND_PORT)..."
cd "$PROJECT_ROOT"
mvn spring-boot:run -pl mingdao-agent-web -q &
BACKEND_PID=$!

# 等待后端启动
echo "  等待后端启动..."
for i in $(seq 1 30); do
    if curl -s "http://localhost:$BACKEND_PORT/api/v1/health" > /dev/null 2>&1; then
        echo -e "  ${GREEN}后端启动成功${NC}"
        break
    fi
    if [ $i -eq 30 ]; then
        echo -e "  ${RED}后端启动超时，请检查日志${NC}"
        cleanup
    fi
    sleep 1
done

# 步骤3：启动前端
echo -e "${YELLOW}[3/4]${NC} 启动前端开发服务器 (端口 $FRONTEND_PORT)..."
cd "$FRONTEND_DIR"
npm run dev &
FRONTEND_PID=$!

# 等待前端启动
sleep 3
echo -e "  ${GREEN}前端启动成功${NC}"

# 步骤4：显示访问信息
echo ""
echo -e "${YELLOW}[4/4]${NC} 服务已启动"
echo ""
echo -e "${CYAN}========================================${NC}"
echo -e "${GREEN}  后端 API:  http://localhost:$BACKEND_PORT${NC}"
echo -e "${GREEN}  API 文档:  http://localhost:$BACKEND_PORT/swagger-ui.html${NC}"
echo -e "${GREEN}  前端界面:  http://localhost:$FRONTEND_PORT${NC}"
echo -e "${CYAN}========================================${NC}"
echo ""
echo -e "${YELLOW}按 Ctrl+C 停止所有服务${NC}"
echo ""

# 保持前台运行
wait
