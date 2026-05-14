#!/bin/bash
# 明道云 Agent 开发模式启动脚本
set -e

PROJECT_ROOT="$(cd "$(dirname "$0")" && pwd)"

echo "=== 开发模式启动 ==="

# 启动后端（后台运行）
cd "$PROJECT_ROOT"
mvn spring-boot:run -pl mingdao-agent-web \
    -Dspring-boot.run.arguments="--mingdao.agent.base-url=${MINGDAO_BASE_URL:-https://your-instance.mingdaoyun.cn}" &
BACKEND_PID=$!

# 启动前端开发服务器
cd "$PROJECT_ROOT/mingdao-agent-frontend"
npm run dev &
FRONTEND_PID=$!

echo "后端 PID: $BACKEND_PID (端口 8080)"
echo "前端 PID: $FRONTEND_PID (端口 5173)"
echo "按 Ctrl+C 停止"

trap "kill $BACKEND_PID $FRONTEND_PID 2>/dev/null" EXIT
wait
