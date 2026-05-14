#!/bin/bash
# 明道云 Agent 启动脚本（Windows Git Bash / WSL 兼容）
set -e

PROJECT_ROOT="$(cd "$(dirname "$0")" && pwd)"
JAR_NAME="mingdao-agent-web-1.0.0-SNAPSHOT.jar"
JAR_PATH="$PROJECT_ROOT/mingdao-agent-web/target/$JAR_NAME"
FRONTEND_DIR="$PROJECT_ROOT/mingdao-agent-frontend"
FRONTEND_DIST="$FRONTEND_DIR/dist"
FRONTEND_TARGET="$PROJECT_ROOT/mingdao-agent-web/src/main/resources/static"

echo "=== 明道云 Agent 启动 ==="

# 步骤1：构建前端（如果 dist/ 不存在或 package.json 有更新）
if [ ! -d "$FRONTEND_DIST" ] || [ "$FRONTEND_DIR/package.json" -nt "$FRONTEND_DIST" ]; then
    echo "[1/4] 构建前端..."
    cd "$FRONTEND_DIR"
    npm install
    npm run build
    cd "$PROJECT_ROOT"
else
    echo "[1/4] 前端 dist/ 已是最新，跳过构建"
fi

# 步骤2：复制前端到后端静态资源目录
echo "[2/4] 复制前端到后端静态资源..."
rm -rf "$FRONTEND_TARGET"
cp -r "$FRONTEND_DIST" "$FRONTEND_TARGET"

# 步骤3：Maven 构建
echo "[3/4] 构建后端..."
cd "$PROJECT_ROOT"
mvn clean package -DskipTests -q

# 步骤4：启动应用
echo "[4/4] 启动应用..."
java -jar "$JAR_PATH" \
    --server.port=8080 \
    --mingdao.agent.base-url="${MINGDAO_BASE_URL:-https://your-instance.mingdaoyun.cn}" \
    "$@"
