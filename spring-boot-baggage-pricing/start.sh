#!/bin/bash

# Spring Boot 行李价格管理系统启动脚本

set -e

APP_NAME="baggage-pricing-service"
APP_VERSION="0.0.1-SNAPSHOT"
JAR_NAME="pricing-$APP_VERSION.jar"
PID_FILE="./$APP_NAME.pid"

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo "========================================"
echo "行李定价服务启动前检查"
echo "========================================"

# ========================================
# 1. 检查JDK版本
# ========================================
echo ""
echo "1. 检查JDK版本..."
echo "----------------------------------------"

# 获取Java版本
if [ -n "$JAVA_HOME" ]; then
    JAVA_CMD="$JAVA_HOME/bin/java"
else
    JAVA_CMD="java"
fi

if ! command -v $JAVA_CMD &> /dev/null; then
    echo -e "${RED}✗ 未找到Java命令${NC}"
    echo "请安装JDK 17或更高版本"
    exit 1
fi

# 获取Java版本号
JAVA_VERSION=$($JAVA_CMD -version 2>&1 | head -n 1 | awk -F '"' '{print $2}')
JAVA_MAJOR_VERSION=$(echo $JAVA_VERSION | awk -F '.' '{print $1}')

echo "当前Java版本: $JAVA_VERSION"
echo "JAVA_HOME: ${JAVA_HOME:-未设置}"

# 检查版本是否满足要求（需要JDK 17+）
if [ "$JAVA_MAJOR_VERSION" -lt 17 ]; then
    echo -e "${RED}✗ JDK版本不满足要求${NC}"
    echo "需要: JDK 17 或更高版本"
    echo "当前: JDK $JAVA_MAJOR_VERSION"
    echo ""
    echo "请使用以下命令设置正确的JDK版本："
    echo "  export JAVA_HOME=/Users/marty-mac-book/.jenv/versions/17"
    echo "  或使用jenv: jenv local 17"
    exit 1
else
    echo -e "${GREEN}✓ JDK版本检查通过 (JDK $JAVA_MAJOR_VERSION)${NC}"
fi

# ========================================
# 2. 检查MySQL服务
# ========================================
echo ""
echo "2. 检查MySQL服务..."
echo "----------------------------------------"

MYSQL_CHECK=false

# 检查Docker中的MySQL容器
if command -v docker &> /dev/null; then
    # 检查mysql-baggage容器是否运行
    if docker ps --format '{{.Names}}' | grep -q "^mysql-baggage$"; then
        echo -e "${GREEN}✓ MySQL容器 (mysql-baggage) 正在运行${NC}"
        MYSQL_PORT=$(docker port mysql-baggage 3306 2>/dev/null | awk -F ':' '{print $2}')
        if [ -n "$MYSQL_PORT" ]; then
            echo "MySQL端口: $MYSQL_PORT"
        fi
        MYSQL_CHECK=true
    elif docker ps -a --format '{{.Names}}' | grep -q "^mysql-baggage$"; then
        echo -e "${YELLOW}⚠ MySQL容器存在但未运行${NC}"
        echo "尝试启动MySQL容器..."
        if docker start mysql-baggage; then
            echo -e "${GREEN}✓ MySQL容器启动成功${NC}"
            echo "等待MySQL初始化..."
            sleep 5
            MYSQL_CHECK=true
        else
            echo -e "${RED}✗ MySQL容器启动失败${NC}"
        fi
    else
        echo -e "${YELLOW}⚠ 未找到mysql-baggage容器${NC}"
    fi
else
    echo -e "${YELLOW}⚠ Docker未安装，跳过Docker MySQL检查${NC}"
fi

# 如果Docker MySQL检查失败，检查本地MySQL
if [ "$MYSQL_CHECK" = false ]; then
    if lsof -Pi :3306 -sTCP:LISTEN -t >/dev/null 2>&1; then
        echo -e "${GREEN}✓ 本地MySQL服务正在运行 (端口3306)${NC}"
        MYSQL_CHECK=true
    fi
fi

if [ "$MYSQL_CHECK" = false ]; then
    echo -e "${RED}✗ MySQL服务检查失败${NC}"
    echo ""
    echo "请确保MySQL服务正在运行："
    echo "  Docker方式: docker start mysql-baggage"
    echo "  Homebrew方式: brew services start mysql"
    exit 1
fi

# ========================================
# 3. 检查端口占用
# ========================================
echo ""
echo "3. 检查端口8080占用..."
echo "----------------------------------------"

if lsof -Pi :8080 -sTCP:LISTEN -t >/dev/null 2>&1; then
    echo -e "${YELLOW}⚠ 端口8080已被占用${NC}"
    PID_8080=$(lsof -Pi :8080 -sTCP:LISTEN -t)
    echo "占用进程PID: $PID_8080"

    # 如果是之前启动的服务，停止它
    if [ -f "$PID_FILE" ] && [ "$(cat $PID_FILE)" = "$PID_8080" ]; then
        echo "这是之前启动的服务，正在停止..."
        kill $PID_8080
        sleep 2
        rm "$PID_FILE"
        echo -e "${GREEN}✓ 已停止旧服务${NC}"
    else
        echo -e "${RED}✗ 端口被其他进程占用，请手动停止${NC}"
        exit 1
    fi
else
    echo -e "${GREEN}✓ 端口8080可用${NC}"
fi

# ========================================
# 4. 检查是否已经运行
# ========================================
if [ -f "$PID_FILE" ]; then
    PID=$(cat "$PID_FILE")
    if ps -p "$PID" > /dev/null; then
        echo ""
        echo -e "${YELLOW}$APP_NAME is already running (PID: $PID)${NC}"
        exit 1
    else
        # PID文件存在但进程不存在，删除PID文件
        rm "$PID_FILE"
    fi
fi

echo ""
echo "========================================"
echo "所有检查通过，开始构建和启动服务"
echo "========================================"

# 构建项目
echo ""
echo "Building $APP_NAME..."
mvn clean package -DskipTests

if [ $? -ne 0 ]; then
    echo -e "${RED}✗ Build failed!${NC}"
    exit 1
fi

echo -e "${GREEN}✓ Build successful${NC}"

# 启动应用
echo ""
echo "Starting $APP_NAME..."

# 如果使用jenv，确保JAVA_HOME正确设置
if command -v jenv &> /dev/null && [ "$JAVA_MAJOR_VERSION" -ge 17 ]; then
    export JAVA_HOME=$(jenv prefix 17 2>/dev/null || echo $JAVA_HOME)
fi

nohup java -jar target/$JAR_NAME > app.log 2>&1 &
PID=$!
echo $PID > "$PID_FILE"

echo ""
echo "========================================"
echo -e "${GREEN}✓ $APP_NAME started successfully${NC}"
echo "========================================"
echo "PID: $PID"
echo "日志文件: app.log"
echo "PID文件: $PID_FILE"
echo ""
echo "使用以下命令查看日志:"
echo "  tail -f app.log"
echo ""
echo "使用以下命令停止服务:"
echo "  ./stop.sh"
echo "  或: kill $PID"
echo "========================================"