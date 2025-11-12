#!/bin/bash

# 行李计价系统重构 - 快速启动脚本
# Feature: 002-baggage-pricing-refactor
#
# 功能: 一键启动所有服务 (Spring Boot + Node.js + Vue)
# 使用: ./start-all.sh

set -e

echo "========================================="
echo "行李计价系统 - 启动所有服务"
echo "========================================="
echo ""

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 检查是否在项目根目录
if [ ! -d "spring-boot-baggage-pricing" ] || [ ! -d "server" ] || [ ! -d "client" ]; then
    echo -e "${RED}错误: 请在项目根目录运行此脚本${NC}"
    exit 1
fi

# 检查 MySQL 是否运行
echo -e "${YELLOW}检查 MySQL 服务...${NC}"
if ! mysql -u root -proot -e "SHOW DATABASES;" &> /dev/null; then
    echo -e "${RED}错误: MySQL 未运行或连接失败${NC}"
    echo "请确保 MySQL 服务已启动,用户名:root, 密码:root"
    echo "或者修改 spring-boot-baggage-pricing/src/main/resources/application.properties"
    exit 1
fi
echo -e "${GREEN}✓ MySQL 服务正常${NC}"

# 检查数据库是否存在
echo -e "${YELLOW}检查数据库 baggage_pricing...${NC}"
if ! mysql -u root -proot -e "USE baggage_pricing;" &> /dev/null; then
    echo -e "${YELLOW}数据库不存在,正在创建...${NC}"
    mysql -u root -proot -e "CREATE DATABASE baggage_pricing CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
    echo -e "${GREEN}✓ 数据库创建成功${NC}"
fi

# 检查表是否存在
echo -e "${YELLOW}检查数据库表...${NC}"
TABLE_COUNT=$(mysql -u root -proot baggage_pricing -se "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='baggage_pricing' AND table_name IN ('baggage_pricing_rule', 'baggage_limit');")

if [ "$TABLE_COUNT" != "2" ]; then
    echo -e "${YELLOW}表不存在,正在执行迁移...${NC}"
    mysql -u root -proot baggage_pricing < spring-boot-baggage-pricing/src/main/resources/db/migration/V1__create_baggage_pricing_tables.sql
    mysql -u root -proot baggage_pricing < spring-boot-baggage-pricing/src/main/resources/db/migration/V2__seed_sample_data.sql
    echo -e "${GREEN}✓ 数据库迁移成功${NC}"
else
    echo -e "${GREEN}✓ 数据库表已存在${NC}"
fi

echo ""
echo "========================================="
echo "准备启动服务..."
echo "========================================="
echo ""

# 创建日志目录
mkdir -p logs

# 启动 Spring Boot
echo -e "${YELLOW}[1/3] 启动 Spring Boot 后端...${NC}"
cd spring-boot-baggage-pricing
if [ ! -f "target/pricing-0.0.1-SNAPSHOT.jar" ]; then
    echo -e "${YELLOW}首次运行,需要编译...${NC}"
    mvn clean package -DskipTests > ../logs/spring-boot-build.log 2>&1
    echo -e "${GREEN}✓ 编译成功${NC}"
fi

nohup mvn spring-boot:run > ../logs/spring-boot.log 2>&1 &
SPRING_BOOT_PID=$!
echo "Spring Boot PID: $SPRING_BOOT_PID"
cd ..

# 等待 Spring Boot 启动
echo -e "${YELLOW}等待 Spring Boot 启动 (约 10-15 秒)...${NC}"
for i in {1..30}; do
    if curl -s http://localhost:8080/actuator/health > /dev/null 2>&1; then
        echo -e "${GREEN}✓ Spring Boot 已启动 (http://localhost:8080)${NC}"
        break
    fi
    sleep 1
    echo -n "."
done
echo ""

# 启动 Node.js 中间层
echo -e "${YELLOW}[2/3] 启动 Node.js 中间层...${NC}"
cd server

# 检查 .env 文件
if [ ! -f ".env" ]; then
    echo -e "${YELLOW}创建 .env 文件...${NC}"
    cp .env.example .env
fi

# 检查依赖
if [ ! -d "node_modules" ]; then
    echo -e "${YELLOW}安装依赖...${NC}"
    npm install > ../logs/server-install.log 2>&1
fi

nohup npm run dev > ../logs/server.log 2>&1 &
SERVER_PID=$!
echo "Node.js Server PID: $SERVER_PID"
cd ..

# 等待 Node.js 启动
echo -e "${YELLOW}等待 Node.js 中间层启动 (约 5 秒)...${NC}"
for i in {1..10}; do
    if curl -s http://localhost:3000/api/health > /dev/null 2>&1; then
        echo -e "${GREEN}✓ Node.js 中间层已启动 (http://localhost:3000)${NC}"
        break
    fi
    sleep 1
    echo -n "."
done
echo ""

# 启动 Vue 前端
echo -e "${YELLOW}[3/3] 启动 Vue 前端...${NC}"
cd client

# 检查依赖
if [ ! -d "node_modules" ]; then
    echo -e "${YELLOW}安装依赖...${NC}"
    npm install > ../logs/client-install.log 2>&1
fi

nohup npm run dev > ../logs/client.log 2>&1 &
CLIENT_PID=$!
echo "Vue Client PID: $CLIENT_PID"
cd ..

# 等待 Vue 启动
echo -e "${YELLOW}等待 Vue 前端启动 (约 5 秒)...${NC}"
for i in {1..10}; do
    if curl -s http://localhost:5173 > /dev/null 2>&1; then
        echo -e "${GREEN}✓ Vue 前端已启动 (http://localhost:5173)${NC}"
        break
    fi
    sleep 1
    echo -n "."
done
echo ""

# 保存 PID 到文件
echo "$SPRING_BOOT_PID" > .pids/spring-boot.pid
echo "$SERVER_PID" > .pids/server.pid
echo "$CLIENT_PID" > .pids/client.pid

echo ""
echo "========================================="
echo -e "${GREEN}所有服务已启动!${NC}"
echo "========================================="
echo ""
echo "服务地址:"
echo "  - Spring Boot 后端: http://localhost:8080"
echo "  - Node.js 中间层:   http://localhost:3000"
echo "  - Vue 前端:         http://localhost:5173"
echo ""
echo "访问新功能:"
echo "  - 行李计价列表: http://localhost:5173/luggage/baggage-pricing"
echo ""
echo "日志文件:"
echo "  - Spring Boot: logs/spring-boot.log"
echo "  - Node.js:     logs/server.log"
echo "  - Vue:         logs/client.log"
echo ""
echo "停止服务:"
echo "  ./stop-all.sh"
echo ""
echo -e "${GREEN}按 Ctrl+C 可以停止此脚本 (服务仍在后台运行)${NC}"
echo ""

# 实时显示日志 (可选)
read -p "是否查看实时日志? (y/n): " -n 1 -r
echo
if [[ $REPLY =~ ^[Yy]$ ]]; then
    tail -f logs/spring-boot.log logs/server.log logs/client.log
fi
