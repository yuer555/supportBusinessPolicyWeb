#!/bin/bash
set -e

echo "========================================="
echo "数据库字符集修复脚本"
echo "========================================="
echo ""

# 1. 停止 Spring Boot
echo "1. 停止 Spring Boot..."
if [ -f ".pids/spring-boot.pid" ]; then
    kill $(cat .pids/spring-boot.pid) 2>/dev/null || true
    sleep 3
    echo "   ✅ Spring Boot 已停止"
else
    echo "   ⚠️  未找到 PID 文件"
fi

# 2. 清空表数据
echo ""
echo "2. 清空表数据..."
docker exec mysql-baggage mysql -u root -proot baggage_pricing --default-character-set=utf8mb4 << 'EOF'
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE baggage_limit;
TRUNCATE TABLE baggage_pricing_rule;
SET FOREIGN_KEY_CHECKS = 1;
EOF
echo "   ✅ 表数据已清空"

# 3. 重新导入数据
echo ""
echo "3. 重新导入数据 (使用 utf8mb4)..."
cat spring-boot-baggage-pricing/src/main/resources/db/migration/V2__seed_sample_data.sql | \
    docker exec -i mysql-baggage mysql -u root -proot baggage_pricing --default-character-set=utf8mb4
echo "   ✅ 数据已重新导入"

# 4. 验证数据
echo ""
echo "4. 验证数据库中的数据..."
docker exec mysql-baggage mysql -u root -proot baggage_pricing --default-character-set=utf8mb4 -e "SELECT id, route, cabin_class, description FROM baggage_pricing_rule LIMIT 3;"
echo ""

# 5. 重启 Spring Boot
echo "5. 重启 Spring Boot..."
cd spring-boot-baggage-pricing
nohup mvn spring-boot:run > ../logs/spring-boot.log 2>&1 &
NEW_PID=$!
echo $NEW_PID > ../.pids/spring-boot.pid
cd ..
echo "   ✅ Spring Boot 已启动 (PID: $NEW_PID)"

echo ""
echo "========================================="
echo "修复完成! 等待 25 秒让服务启动..."
echo "========================================="
sleep 25

# 6. 测试 API
echo ""
echo "6. 测试 API 返回..."
curl -s 'http://localhost:8080/api/baggage-pricing/rules?page=0&size=1' | \
    python3 -c "import sys, json; d=json.load(sys.stdin); print('✅ 舱位:', d['content'][0]['cabin_class']); print('✅ 航线:', d['content'][0]['route']); print('✅ 描述:', d['content'][0]['description'])" 2>/dev/null || \
    echo "⏳ API 还在启动,请稍后手动测试"

echo ""
echo "========================================="
echo "✅ 字符集修复脚本执行完成!"
echo "========================================="
