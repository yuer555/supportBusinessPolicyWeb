# 数据库字符集问题修复指南

## 问题诊断

如果通过 API 返回的中文数据出现乱码,但数据库中查询正常,通常是字符集配置问题。

## 诊断步骤

### 1. 检查数据库中的数据是否正常

```bash
# 使用 utf8mb4 字符集连接
docker exec mysql-baggage mysql -u root -proot baggage_pricing --default-character-set=utf8mb4 -e "SELECT id, route, cabin_class, description FROM baggage_pricing_rule LIMIT 3;"
```

**如果显示正常** → 说明数据库存储正确,问题在客户端连接

**如果显示乱码** → 数据本身已损坏,需要重新导入

### 2. 检查 Spring Boot 连接字符集

```bash
# 查看 Spring Boot 日志中的连接信息
tail -100 logs/spring-boot.log | grep -i "character\|charset"
```

## 修复方案

### 方案 A: 重启 Spring Boot (推荐)

配置文件已经正确,只需重启应用:

```bash
# 停止 Spring Boot
kill $(cat .pids/spring-boot.pid)

# 重新启动
cd spring-boot-baggage-pricing
nohup mvn spring-boot:run > ../logs/spring-boot.log 2>&1 &
echo $! > ../.pids/spring-boot.pid

# 等待启动完成 (约 20 秒)
sleep 20

# 测试 API
curl -s 'http://localhost:8080/api/baggage-pricing/rules?page=0&size=1' | python3 -m json.tool
```

### 方案 B: 数据已损坏,重新导入

如果数据在数据库中也是乱码,需要清空并重新导入:

```bash
# 1. 停止 Spring Boot
kill $(cat .pids/spring-boot.pid)

# 2. 清空数据库
docker exec mysql-baggage mysql -u root -proot baggage_pricing --default-character-set=utf8mb4 << EOF
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE baggage_limit;
TRUNCATE TABLE baggage_pricing_rule;
SET FOREIGN_KEY_CHECKS = 1;
EOF

# 3. 重新导入数据 (使用 utf8mb4)
docker exec -i mysql-baggage mysql -u root -proot baggage_pricing --default-character-set=utf8mb4 < spring-boot-baggage-pricing/src/main/resources/db/migration/V2__seed_sample_data.sql

# 4. 验证数据
docker exec mysql-baggage mysql -u root -proot baggage_pricing --default-character-set=utf8mb4 -e "SELECT id, cabin_class, description FROM baggage_pricing_rule LIMIT 3;"

# 5. 重启 Spring Boot
cd spring-boot-baggage-pricing
nohup mvn spring-boot:run > ../logs/spring-boot.log 2>&1 &
echo $! > ../.pids/spring-boot.pid
```

### 方案 C: 一键修复脚本

创建并运行修复脚本:

```bash
# 创建修复脚本
cat > fix-charset.sh << 'SCRIPT'
#!/bin/bash
set -e

echo "=== 数据库字符集修复脚本 ==="
echo ""

# 1. 停止 Spring Boot
echo "1. 停止 Spring Boot..."
if [ -f ".pids/spring-boot.pid" ]; then
    kill $(cat .pids/spring-boot.pid) 2>/dev/null || true
    sleep 3
fi

# 2. 清空表数据
echo "2. 清空表数据..."
docker exec mysql-baggage mysql -u root -proot baggage_pricing --default-character-set=utf8mb4 << EOF
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE baggage_limit;
TRUNCATE TABLE baggage_pricing_rule;
SET FOREIGN_KEY_CHECKS = 1;
EOF

# 3. 重新导入数据
echo "3. 重新导入数据 (使用 utf8mb4)..."
cat spring-boot-baggage-pricing/src/main/resources/db/migration/V2__seed_sample_data.sql | \
    docker exec -i mysql-baggage mysql -u root -proot baggage_pricing --default-character-set=utf8mb4

# 4. 验证数据
echo "4. 验证数据..."
docker exec mysql-baggage mysql -u root -proot baggage_pricing --default-character-set=utf8mb4 -e "SELECT id, cabin_class FROM baggage_pricing_rule LIMIT 3;"

# 5. 重启 Spring Boot
echo "5. 重启 Spring Boot..."
cd spring-boot-baggage-pricing
nohup mvn spring-boot:run > ../logs/spring-boot.log 2>&1 &
echo $! > ../.pids/spring-boot.pid
cd ..

echo ""
echo "✅ 修复完成!"
echo "等待 20 秒后测试 API..."
sleep 20

# 6. 测试 API
echo "6. 测试 API 返回..."
curl -s 'http://localhost:8080/api/baggage-pricing/rules?page=0&size=1' | \
    python3 -c "import sys, json; d=json.load(sys.stdin); print('舱位:', d['content'][0]['cabin_class'])" || \
    echo "API 测试失败,请检查日志"
SCRIPT

# 赋予执行权限
chmod +x fix-charset.sh

# 运行修复
./fix-charset.sh
```

## 验证修复

### 1. 数据库层验证

```bash
docker exec mysql-baggage mysql -u root -proot baggage_pricing --default-character-set=utf8mb4 \
    -e "SELECT id, route, cabin_class, description FROM baggage_pricing_rule LIMIT 3;"
```

**期望结果**: 应该看到正确的中文显示,如 "经济舱"、"商务舱"

### 2. API 层验证

```bash
curl -s 'http://localhost:8080/api/baggage-pricing/rules?page=0&size=1' | \
    python3 -m json.tool | grep -A 2 "cabin_class"
```

**期望结果**: JSON 中的中文应该正确显示

### 3. 前端验证

访问: http://localhost:5174/luggage/baggage-pricing

**期望结果**: 列表中的中文数据显示正常

## 预防措施

### 1. 确保连接配置正确

`application.properties` 必须包含:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/baggage_pricing?useUnicode=true&characterEncoding=UTF-8
spring.datasource.hikari.connection-init-sql=SET NAMES utf8mb4 COLLATE utf8mb4_unicode_ci
```

### 2. Docker 容器字符集配置

`docker-compose.yml` 中已配置:
```yaml
command: --character-set-server=utf8mb4 --collation-server=utf8mb4_unicode_ci
```

### 3. 数据库创建时指定字符集

```sql
CREATE DATABASE baggage_pricing
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;
```

## 常见错误

### 错误 1: `latin1_swedish_ci` 字符集

```
character_set_client: latin1
character_set_connection: latin1
character_set_results: latin1
```

**解决**: 重启 Spring Boot,确保 `connection-init-sql` 执行

### 错误 2: 数据二次编码

如果数据已经是乱码存储,需要重新导入,不能简单地修改字符集

### 错误 3: curl 显示乱码

这是终端显示问题,不是数据问题。使用 `python3 -m json.tool` 可以正确显示

## 技术原理

### UTF-8 vs UTF-8MB4

- **utf8**: MySQL 的"伪" UTF-8,最多3字节,不支持 emoji
- **utf8mb4**: 真正的 UTF-8,最多4字节,支持所有 Unicode 字符

**推荐使用**: `utf8mb4`

### 字符集转换过程

```
数据库存储 (utf8mb4)
    ↓ character_set_database
Spring Boot 读取
    ↓ character_set_client (设置为 utf8mb4)
JDBC 驱动转换
    ↓ characterEncoding=UTF-8
Java 字符串 (Unicode)
    ↓ @RestController (JSON 序列化)
HTTP 响应 (Content-Type: application/json;charset=UTF-8)
    ↓
浏览器/客户端显示
```

任何一个环节字符集不匹配都会导致乱码。

## 参考资料

- [MySQL 8.0 Character Set Support](https://dev.mysql.com/doc/refman/8.0/en/charset.html)
- [Spring Boot Database Initialization](https://docs.spring.io/spring-boot/docs/current/reference/html/howto.html#howto.data-initialization)
- [HikariCP Connection Initialization](https://github.com/brettwooldridge/HikariCP#initialization)
