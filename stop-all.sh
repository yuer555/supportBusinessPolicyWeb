#!/bin/bash

# 行李计价系统重构 - 停止所有服务脚本
# Feature: 002-baggage-pricing-refactor

set -e

echo "========================================="
echo "停止所有服务..."
echo "========================================="
echo ""

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

# 创建 PID 目录
mkdir -p .pids

# 停止 Spring Boot
if [ -f ".pids/spring-boot.pid" ]; then
    SPRING_BOOT_PID=$(cat .pids/spring-boot.pid)
    if ps -p $SPRING_BOOT_PID > /dev/null 2>&1; then
        echo -e "${YELLOW}停止 Spring Boot (PID: $SPRING_BOOT_PID)...${NC}"
        kill $SPRING_BOOT_PID
        echo -e "${GREEN}✓ Spring Boot 已停止${NC}"
    else
        echo -e "${YELLOW}Spring Boot 进程不存在${NC}"
    fi
    rm .pids/spring-boot.pid
else
    # 尝试通过端口查找进程
    SPRING_PID=$(lsof -ti:8080 2>/dev/null || echo "")
    if [ -n "$SPRING_PID" ]; then
        echo -e "${YELLOW}停止 Spring Boot (PID: $SPRING_PID)...${NC}"
        kill $SPRING_PID
        echo -e "${GREEN}✓ Spring Boot 已停止${NC}"
    fi
fi

# 停止 Node.js 中间层
if [ -f ".pids/server.pid" ]; then
    SERVER_PID=$(cat .pids/server.pid)
    if ps -p $SERVER_PID > /dev/null 2>&1; then
        echo -e "${YELLOW}停止 Node.js 中间层 (PID: $SERVER_PID)...${NC}"
        kill $SERVER_PID
        echo -e "${GREEN}✓ Node.js 中间层已停止${NC}"
    else
        echo -e "${YELLOW}Node.js 进程不存在${NC}"
    fi
    rm .pids/server.pid
else
    # 尝试通过端口查找进程
    SERVER_PID=$(lsof -ti:3000 2>/dev/null || echo "")
    if [ -n "$SERVER_PID" ]; then
        echo -e "${YELLOW}停止 Node.js 中间层 (PID: $SERVER_PID)...${NC}"
        kill $SERVER_PID
        echo -e "${GREEN}✓ Node.js 中间层已停止${NC}"
    fi
fi

# 停止 Vue 前端
if [ -f ".pids/client.pid" ]; then
    CLIENT_PID=$(cat .pids/client.pid)
    if ps -p $CLIENT_PID > /dev/null 2>&1; then
        echo -e "${YELLOW}停止 Vue 前端 (PID: $CLIENT_PID)...${NC}"
        kill $CLIENT_PID
        echo -e "${GREEN}✓ Vue 前端已停止${NC}"
    else
        echo -e "${YELLOW}Vue 进程不存在${NC}"
    fi
    rm .pids/client.pid
else
    # 尝试通过端口查找进程
    CLIENT_PID=$(lsof -ti:5173 2>/dev/null || echo "")
    if [ -n "$CLIENT_PID" ]; then
        echo -e "${YELLOW}停止 Vue 前端 (PID: $CLIENT_PID)...${NC}"
        kill $CLIENT_PID
        echo -e "${GREEN}✓ Vue 前端已停止${NC}"
    fi
fi

echo ""
echo -e "${GREEN}所有服务已停止${NC}"
echo ""
