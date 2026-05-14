#!/bin/bash
# 明道云 Agent 构建脚本
set -e
PROJECT_ROOT="$(cd "$(dirname "$0")" && pwd)"

echo "=== 完整构建 ==="

# 构建前端
cd "$PROJECT_ROOT/mingdao-agent-frontend"
npm ci
npm run build

# 复制到后端静态资源
rm -rf "$PROJECT_ROOT/mingdao-agent-web/src/main/resources/static"
cp -r dist "$PROJECT_ROOT/mingdao-agent-web/src/main/resources/static"

# 构建后端
cd "$PROJECT_ROOT"
mvn clean package -DskipTests

echo "=== 构建完成 ==="
echo "JAR: mingdao-agent-web/target/mingdao-agent-web-1.0.0-SNAPSHOT.jar"
