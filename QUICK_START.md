# 快速启动指南

**Feature**: 002-baggage-pricing-refactor

本文档提供最快速的方式启动和测试行李计价系统重构功能。

---

## 方法 1: 一键启动 (推荐)

如果你已经有本地 MySQL 服务:

```bash
# 1. 运行启动脚本
./start-all.sh

# 2. 等待所有服务启动 (约 20-30 秒)

# 3. 访问前端
open http://localhost:5173/luggage/baggage-pricing
```

**启动脚本会自动**:
- ✅ 检查 MySQL 连接
- ✅ 创建数据库 (如果不存在)
- ✅ 执行表结构迁移
- ✅ 插入测试数据
- ✅ 启动 Spring Boot 后端
- ✅ 启动 Node.js 中间层
- ✅ 启动 Vue 前端

**停止所有服务**:
```bash
./stop-all.sh
```

---

## 方法 2: 使用 Docker (无需本地 MySQL)

如果你没有本地 MySQL,可以使用 Docker:

```bash
# 1. 启动 MySQL 容器
docker-compose up -d

# 2. 等待 MySQL 就绪 (约 10 秒)
docker-compose logs -f mysql
# 看到 "ready for connections" 后按 Ctrl+C

# 3. 验证数据库
mysql -h 127.0.0.1 -u root -proot baggage_pricing -e "SHOW TABLES;"

# 4. 启动应用服务
./start-all.sh

# 5. 访问前端
open http://localhost:5173/luggage/baggage-pricing
```

**包含的服务**:
- MySQL 8.0 (端口 3306)
- phpMyAdmin (端口 8081) - 可视化数据库管理

**访问 phpMyAdmin**:
```
URL: http://localhost:8081
用户: root
密码: root
```

**停止 Docker 服务**:
```bash
docker-compose down
# 保留数据
# 或
docker-compose down -v
# 删除数据
```

---

## 方法 3: 手动启动 (逐步控制)

### 步骤 1: 准备数据库

```bash
# 创建数据库
mysql -u root -proot -e "CREATE DATABASE IF NOT EXISTS baggage_pricing CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"

# 执行迁移
mysql -u root -proot baggage_pricing < spring-boot-baggage-pricing/src/main/resources/db/migration/V1__create_baggage_pricing_tables.sql
mysql -u root -proot baggage_pricing < spring-boot-baggage-pricing/src/main/resources/db/migration/V2__seed_sample_data.sql

# 验证
mysql -u root -proot baggage_pricing -e "SELECT COUNT(*) FROM baggage_pricing_rule;"
# 应该返回 6
```

### 步骤 2: 启动 Spring Boot

```bash
# 终端 1
cd spring-boot-baggage-pricing
mvn spring-boot:run

# 验证 (另一个终端)
curl http://localhost:8080/api/baggage-pricing/rules?page=0&size=20
```

### 步骤 3: 启动 Node.js 中间层

```bash
# 终端 2
cd server

# 首次运行需要安装依赖
npm install

# 创建 .env 文件
cp .env.example .env

# 启动服务
npm run dev

# 验证 (另一个终端)
curl http://localhost:3000/api/baggage-pricing/health
```

### 步骤 4: 启动 Vue 前端

```bash
# 终端 3
cd client

# 首次运行需要安装依赖
npm install

# 启动开发服务器
npm run dev

# 浏览器访问
# http://localhost:5173/luggage/baggage-pricing
```

---

## 验证功能

### 1. 访问列表页面

```
URL: http://localhost:5173/luggage/baggage-pricing
```

**预期结果**:
- 看到 6 条测试规则
- 每条规则显示航线、舱位、价格、件数限制、重量限制
- 分页功能正常

### 2. 测试搜索功能

1. 在"航线"输入框输入: `PEK-SHA`
2. 点击"查询"
3. 应该只显示北京-上海的规则

### 3. 测试查看详情

1. 点击任意规则的"查看"按钮
2. 应该看到完整的规则信息
3. 件数限制和重量限制分别显示

### 4. 测试创建规则

1. 点击"新建规则"
2. 填写表单:
   - 航线: `SHA-CAN`
   - 舱位: 经济舱
   - 基础价格: 80
   - 货币: CNY
   - 生效日期: 今天
3. 添加件数限制: 1件免费
4. 添加重量限制: 20kg免费
5. 点击"创建"
6. 返回列表,应该看到新规则

### 5. 测试更新规则

1. 选择一条规则,点击"修改"
2. 修改基础价格
3. 添加一条新的限制
4. 点击"更新"
5. 验证更改生效

### 6. 测试删除规则

1. 选择一条规则,点击"删除"
2. 确认删除
3. 验证规则从列表中消失

---

## 常见问题

### Q1: 端口被占用

**错误**: `Address already in use: 3306` 或 `8080` 或 `3000` 或 `5173`

**解决**:
```bash
# 查找占用端口的进程
lsof -ti:3306 # MySQL
lsof -ti:8080 # Spring Boot
lsof -ti:3000 # Node.js
lsof -ti:5173 # Vue

# 停止进程
kill -9 $(lsof -ti:3306)
```

### Q2: MySQL 连接失败

**错误**: `Access denied for user 'root'@'localhost'`

**解决**:
1. 检查 MySQL 是否运行: `mysql.server status`
2. 修改 `spring-boot-baggage-pricing/src/main/resources/application.properties` 中的用户名和密码
3. 或使用 Docker: `docker-compose up -d`

### Q3: 前端无法访问后端 API

**错误**: 浏览器控制台显示 CORS 错误

**解决**:
1. 确认 Node.js 中间层正在运行: `curl http://localhost:3000/api/health`
2. 确认 Spring Boot 正在运行: `curl http://localhost:8080/api/baggage-pricing/rules`
3. 检查浏览器控制台的网络请求,确认请求到 `localhost:3000`

### Q4: 数据库表不存在

**错误**: `Table 'baggage_pricing.baggage_pricing_rule' doesn't exist`

**解决**:
```bash
# 重新执行迁移
mysql -u root -proot baggage_pricing < spring-boot-baggage-pricing/src/main/resources/db/migration/V1__create_baggage_pricing_tables.sql

# 验证
mysql -u root -proot baggage_pricing -e "SHOW TABLES;"
```

### Q5: Spring Boot 启动失败

**错误**: 编译错误或启动异常

**解决**:
```bash
cd spring-boot-baggage-pricing

# 清理重新编译
mvn clean package -DskipTests

# 检查日志
tail -f logs/spring-boot.log
```

---

## 性能测试

### 使用 curl 测试 API

```bash
# 查询所有规则
curl http://localhost:3000/api/baggage-pricing/rules?page=0&size=20

# 查询单条规则
curl http://localhost:3000/api/baggage-pricing/rules/1

# 创建规则 (POST)
curl -X POST http://localhost:3000/api/baggage-pricing/rules \
  -H "Content-Type: application/json" \
  -d '{
    "route": "TEST-ROUTE",
    "cabinClass": "经济舱",
    "basePrice": 100,
    "currency": "CNY",
    "effectiveDate": "2025-01-01",
    "limits": [
      {
        "limitType": "PIECE",
        "limitValue": 1,
        "chargeAmount": 0,
        "isFree": true
      }
    ]
  }'

# 更新规则 (PUT)
curl -X PUT http://localhost:3000/api/baggage-pricing/rules/1 \
  -H "Content-Type: application/json" \
  -d '{
    "route": "PEK-SHA",
    "cabinClass": "经济舱",
    "basePrice": 120,
    "currency": "CNY",
    "effectiveDate": "2025-01-01",
    "limits": []
  }'

# 删除规则 (DELETE)
curl -X DELETE http://localhost:3000/api/baggage-pricing/rules/1
```

---

## 日志查看

### 实时查看所有日志

```bash
tail -f logs/spring-boot.log logs/server.log logs/client.log
```

### 分别查看

```bash
# Spring Boot
tail -f logs/spring-boot.log

# Node.js
tail -f logs/server.log

# Vue
tail -f logs/client.log
```

---

## 下一步

启动成功后:

1. **阅读文档**: `FINAL_IMPLEMENTATION_SUMMARY.md`
2. **测试功能**: 按照上面的验证步骤
3. **查看代码**: 理解实现细节
4. **部署生产**: 配置生产环境

---

**遇到问题?**

查看详细文档:
- 数据库设置: `DATABASE_SETUP.md`
- 实施总结: `FINAL_IMPLEMENTATION_SUMMARY.md`
- 任务清单: `specs/002-baggage-pricing-refactor/tasks.md`
