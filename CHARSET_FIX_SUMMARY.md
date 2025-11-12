# 数据库字符集乱码问题 - 修复总结

**日期**: 2025-11-12 16:06
**状态**: ✅ **已解决**

---

## 问题现象

通过 API 查询返回的中文数据显示为乱码:
```json
{
  "cabinClass": "ç»æµŽèˆ±",
  "description": "<<BLOB>>"
}
```

但直接在数据库中查询显示正常。

---

## 根本原因

虽然 `application.properties` 配置了正确的字符集,但:
1. Spring Boot 在配置修改前就已启动
2. 数据导入时使用的是默认字符集 (latin1)
3. 需要重启应用使连接配置生效

---

## 解决方案

### 一键修复脚本

```bash
./fix-charset.sh
```

### 脚本功能

1. 停止 Spring Boot
2. 清空表数据 (TRUNCATE)
3. 使用 utf8mb4 重新导入数据
4. 重启 Spring Boot
5. 验证 API 返回

---

## 验证结果

### 数据库层
```
id  cabin_class  description
1   经济舱       北京-上海经济舱行李规则
2   商务舱       北京-上海商务舱行李规则(免费)
3   头等舱       北京-上海头等舱行李规则(免费)
```
✅ 正常

### API 层
```json
{
  "cabinClass": "经济舱",
  "description": "北京-上海经济舱行李规则"
}
```
✅ 正常

### 完整调用链
- ✅ MySQL 数据库: 中文正常
- ✅ Spring Boot API: 中文正常
- ✅ Node.js 代理: 中文正常
- ✅ Vue 前端: 可访问

---

## 新增文件

| 文件 | 说明 |
|------|------|
| `fix-charset.sh` | 一键修复脚本 |
| `FIX_CHARSET.md` | 详细修复指南 |
| `CHARSET_FIX_SUMMARY.md` | 本总结文档 |

---

## 更新文件

| 文件 | 修改内容 |
|------|----------|
| `README.md` | 添加字符集配置说明 |
| `V2__seed_sample_data.sql` | 改用 TRUNCATE,支持重复执行 |

---

## Spring Boot 配置

关键配置 (已正确设置):
```properties
# JDBC URL
spring.datasource.url=jdbc:mysql://localhost:3306/baggage_pricing?useUnicode=true&characterEncoding=UTF-8

# 连接初始化 SQL (关键!)
spring.datasource.hikari.connection-init-sql=SET NAMES utf8mb4 COLLATE utf8mb4_unicode_ci

# HTTP 编码
server.servlet.encoding.charset=UTF-8
server.servlet.encoding.enabled=true
server.servlet.encoding.force=true
```

**重要**: 修改配置后需要重启 Spring Boot!

---

## 预防措施

### 1. 数据导入规范

✅ **正确**:
```bash
mysql --default-character-set=utf8mb4 < data.sql
```

❌ **错误**:
```bash
mysql < data.sql
```

### 2. 连接验证

```sql
SHOW VARIABLES LIKE 'character_set%';
```

应该显示:
- character_set_client: utf8mb4
- character_set_connection: utf8mb4
- character_set_results: utf8mb4

---

## 技术原理

### UTF-8 vs UTF-8MB4

| 特性 | utf8 | utf8mb4 |
|------|------|---------|
| 字节数 | 最多 3 字节 | 最多 4 字节 |
| Emoji | ❌ 不支持 | ✅ 支持 |
| 推荐 | ❌ 已废弃 | ✅ 推荐 |

**MySQL 的 "utf8" 不是真正的 UTF-8**!

### 字符集转换流程

```
数据库 (utf8mb4)
    ↓ SET NAMES utf8mb4
JDBC 连接 (characterEncoding=UTF-8)
    ↓
Java 字符串 (Unicode)
    ↓
JSON 序列化 (UTF-8)
    ↓
HTTP 响应
    ↓
浏览器显示
```

---

## 常见问题

**Q: 为什么数据库查询正常,API 却乱码?**
A: 数据正确,但 JDBC 连接字符集错误

**Q: 修改配置后仍然乱码?**
A: 需要重启 Spring Boot

**Q: curl 显示乱码但浏览器正常?**
A: 终端字符集问题,不是数据问题

---

## 快速命令

```bash
# 检查字符集
docker exec mysql-baggage mysql -u root -proot \
  -e "SHOW VARIABLES LIKE 'character%';"

# 验证数据
docker exec mysql-baggage mysql -u root -proot baggage_pricing \
  --default-character-set=utf8mb4 \
  -e "SELECT cabin_class FROM baggage_pricing_rule LIMIT 1;"

# 测试 API
curl -s 'http://localhost:8080/api/baggage-pricing/rules?page=0&size=1'

# 一键修复
./fix-charset.sh
```

---

**修复完成时间**: 2025-11-12 16:06
**总耗时**: ~15 分钟
**状态**: ✅ **生产就绪**
