# Data Model: 行李计价系统重构

**Feature**: 002-baggage-pricing-refactor
**Date**: 2025-11-12
**Purpose**: 定义数据库表结构、JPA 实体映射和 TypeScript 类型定义

---

## 数据模型概览

### 实体关系图

```
┌─────────────────────────────────┐
│  baggage_pricing_rule (主表)    │
│─────────────────────────────────│
│  id (PK)                        │
│  route                          │
│  cabin_class                    │
│  base_price                     │
│  currency                       │
│  effective_date                 │
│  expiry_date                    │
│  description                    │
│  created_at                     │
│  updated_at                     │
└─────────────────────────────────┘
          │
          │ 1:N
          ├────────────────────────────────┐
          │                                │
          ▼                                ▼
┌─────────────────────────┐   ┌─────────────────────────┐
│  baggage_piece_limit    │   │  baggage_weight_limit   │
│─────────────────────────│   │─────────────────────────│
│  id (PK)                │   │  id (PK)                │
│  rule_id (FK)           │   │  rule_id (FK)           │
│  piece_count            │   │  weight_limit_kg        │
│  charge_amount          │   │  charge_amount          │
│  is_free                │   │  excess_charge_per_kg   │
│  created_at             │   │  created_at             │
│  updated_at             │   │  updated_at             │
└─────────────────────────┘   └─────────────────────────┘
```

### 关系说明
- **baggage_pricing_rule** (1) ←→ (N) **baggage_piece_limit**
- **baggage_pricing_rule** (1) ←→ (N) **baggage_weight_limit**
- 删除主规则时,级联删除所有关联的件数限制和重量限制 (CASCADE DELETE)

---

## 1. 主表: baggage_pricing_rule

### 表结构 (MySQL DDL)

```sql
CREATE TABLE baggage_pricing_rule (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '规则ID',
    route VARCHAR(50) NOT NULL COMMENT '航线 (如: PEK-SHA, BJS-NYC)',
    cabin_class VARCHAR(20) NOT NULL COMMENT '舱位 (如: 经济舱, 商务舱, 头等舱)',
    base_price DECIMAL(10,2) NOT NULL COMMENT '基础价格',
    currency VARCHAR(3) NOT NULL DEFAULT 'CNY' COMMENT '货币代码 (ISO 4217)',
    effective_date DATE NOT NULL COMMENT '生效日期',
    expiry_date DATE NULL COMMENT '失效日期 (NULL表示永久有效)',
    description TEXT NULL COMMENT '规则描述',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

    INDEX idx_route (route),
    INDEX idx_cabin_class (cabin_class),
    INDEX idx_effective_date (effective_date),
    INDEX idx_route_cabin_date (route, cabin_class, effective_date) COMMENT '组合查询索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='行李计价规则主表';
```

### JPA 实体 (Spring Boot)

```java
package com.example.baggagepricing.entity;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "baggage_pricing_rule")
public class BaggagePricingRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String route;

    @Column(name = "cabin_class", nullable = false, length = 20)
    private String cabinClass;

    @Column(name = "base_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal basePrice;

    @Column(nullable = false, length = 3)
    private String currency = "CNY";

    @Column(name = "effective_date", nullable = false)
    private LocalDate effectiveDate;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "rule", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<BaggagePieceLimit> pieceLimits = new ArrayList<>();

    @OneToMany(mappedBy = "rule", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<BaggageWeightLimit> weightLimits = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getRoute() { return route; }
    public void setRoute(String route) { this.route = route; }

    public String getCabinClass() { return cabinClass; }
    public void setCabinClass(String cabinClass) { this.cabinClass = cabinClass; }

    public BigDecimal getBasePrice() { return basePrice; }
    public void setBasePrice(BigDecimal basePrice) { this.basePrice = basePrice; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public LocalDate getEffectiveDate() { return effectiveDate; }
    public void setEffectiveDate(LocalDate effectiveDate) { this.effectiveDate = effectiveDate; }

    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public List<BaggagePieceLimit> getPieceLimits() { return pieceLimits; }
    public void setPieceLimits(List<BaggagePieceLimit> pieceLimits) {
        this.pieceLimits.clear();
        if (pieceLimits != null) {
            this.pieceLimits.addAll(pieceLimits);
        }
    }

    public List<BaggageWeightLimit> getWeightLimits() { return weightLimits; }
    public void setWeightLimits(List<BaggageWeightLimit> weightLimits) {
        this.weightLimits.clear();
        if (weightLimits != null) {
            this.weightLimits.addAll(weightLimits);
        }
    }

    // 辅助方法: 添加件数限制
    public void addPieceLimit(BaggagePieceLimit pieceLimit) {
        pieceLimits.add(pieceLimit);
        pieceLimit.setRule(this);
    }

    // 辅助方法: 添加重量限制
    public void addWeightLimit(BaggageWeightLimit weightLimit) {
        weightLimits.add(weightLimit);
        weightLimit.setRule(this);
    }
}
```

### TypeScript 类型 (前端和中间层)

```typescript
// client/src/types/baggagePricing.ts 和 server/src/types/baggagePricing.ts

export interface BaggagePricingRule {
  id?: number;
  route: string;                    // 航线 (如: "PEK-SHA")
  cabinClass: string;               // 舱位 (如: "经济舱")
  basePrice: number;                // 基础价格
  currency: string;                 // 货币代码 (如: "CNY")
  effectiveDate: string;            // 生效日期 (ISO 8601: "2025-01-01")
  expiryDate?: string | null;       // 失效日期 (可选)
  description?: string | null;      // 规则描述
  pieceLimits: BaggagePieceLimit[]; // 件数限制列表
  weightLimits: BaggageWeightLimit[]; // 重量限制列表
  createdAt?: string;               // 创建时间 (只读)
  updatedAt?: string;               // 更新时间 (只读)
}
```

### 验证规则

**前端验证 (Element Plus)**:
```typescript
const ruleFormRules = {
  route: [
    { required: true, message: '请输入航线', trigger: 'blur' },
    { min: 3, max: 50, message: '航线长度应在 3 到 50 个字符', trigger: 'blur' }
  ],
  cabinClass: [
    { required: true, message: '请选择舱位', trigger: 'change' }
  ],
  basePrice: [
    { required: true, message: '请输入基础价格', trigger: 'blur' },
    { type: 'number', min: 0, message: '价格必须大于等于 0', trigger: 'blur' }
  ],
  effectiveDate: [
    { required: true, message: '请选择生效日期', trigger: 'change' }
  ]
};
```

**后端验证 (Spring Validation)**:
```java
import javax.validation.constraints.*;

@NotBlank(message = "航线不能为空")
@Size(min = 3, max = 50, message = "航线长度应在 3 到 50 个字符")
private String route;

@NotBlank(message = "舱位不能为空")
private String cabinClass;

@NotNull(message = "基础价格不能为空")
@DecimalMin(value = "0.00", message = "价格必须大于等于 0")
private BigDecimal basePrice;

@NotNull(message = "生效日期不能为空")
private LocalDate effectiveDate;
```

---

## 2. 关联表: baggage_piece_limit (件数限制)

### 表结构 (MySQL DDL)

```sql
CREATE TABLE baggage_piece_limit (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '限制ID',
    rule_id BIGINT NOT NULL COMMENT '规则ID (外键)',
    piece_count INT NOT NULL COMMENT '件数 (如: 1, 2, 3)',
    charge_amount DECIMAL(10,2) NOT NULL COMMENT '收费金额',
    is_free BOOLEAN DEFAULT FALSE COMMENT '是否免费',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

    CONSTRAINT fk_piece_limit_rule
        FOREIGN KEY (rule_id) REFERENCES baggage_pricing_rule(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,

    INDEX idx_rule_id (rule_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='行李件数限制表';
```

### JPA 实体

```java
package com.example.baggagepricing.entity;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "baggage_piece_limit")
public class BaggagePieceLimit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rule_id", nullable = false)
    private BaggagePricingRule rule;

    @Column(name = "piece_count", nullable = false)
    private Integer pieceCount;

    @Column(name = "charge_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal chargeAmount;

    @Column(name = "is_free", nullable = false)
    private Boolean isFree = false;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public BaggagePricingRule getRule() { return rule; }
    public void setRule(BaggagePricingRule rule) { this.rule = rule; }

    public Integer getPieceCount() { return pieceCount; }
    public void setPieceCount(Integer pieceCount) { this.pieceCount = pieceCount; }

    public BigDecimal getChargeAmount() { return chargeAmount; }
    public void setChargeAmount(BigDecimal chargeAmount) { this.chargeAmount = chargeAmount; }

    public Boolean getIsFree() { return isFree; }
    public void setIsFree(Boolean isFree) { this.isFree = isFree; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
```

### TypeScript 类型

```typescript
export interface BaggagePieceLimit {
  id?: number;
  pieceCount: number;       // 件数 (如: 1, 2, 3)
  chargeAmount: number;     // 收费金额
  isFree: boolean;          // 是否免费
  createdAt?: string;       // 创建时间 (只读)
  updatedAt?: string;       // 更新时间 (只读)
}
```

### 验证规则

**前端验证**:
```typescript
const pieceLimitRules = {
  pieceCount: [
    { required: true, message: '请输入件数', trigger: 'blur' },
    { type: 'number', min: 1, max: 10, message: '件数应在 1 到 10 之间', trigger: 'blur' }
  ],
  chargeAmount: [
    { required: true, message: '请输入收费金额', trigger: 'blur' },
    { type: 'number', min: 0, message: '金额必须大于等于 0', trigger: 'blur' }
  ]
};
```

**后端验证**:
```java
@NotNull(message = "件数不能为空")
@Min(value = 1, message = "件数必须大于等于 1")
@Max(value = 10, message = "件数不能超过 10")
private Integer pieceCount;

@NotNull(message = "收费金额不能为空")
@DecimalMin(value = "0.00", message = "金额必须大于等于 0")
private BigDecimal chargeAmount;
```

---

## 3. 关联表: baggage_weight_limit (重量限制)

### 表结构 (MySQL DDL)

```sql
CREATE TABLE baggage_weight_limit (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '限制ID',
    rule_id BIGINT NOT NULL COMMENT '规则ID (外键)',
    weight_limit_kg DECIMAL(5,2) NOT NULL COMMENT '重量上限 (kg)',
    charge_amount DECIMAL(10,2) NOT NULL COMMENT '收费金额',
    excess_charge_per_kg DECIMAL(10,2) NULL COMMENT '超重单价 (每kg)',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

    CONSTRAINT fk_weight_limit_rule
        FOREIGN KEY (rule_id) REFERENCES baggage_pricing_rule(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,

    INDEX idx_rule_id (rule_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='行李重量限制表';
```

### JPA 实体

```java
package com.example.baggagepricing.entity;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "baggage_weight_limit")
public class BaggageWeightLimit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rule_id", nullable = false)
    private BaggagePricingRule rule;

    @Column(name = "weight_limit_kg", nullable = false, precision = 5, scale = 2)
    private BigDecimal weightLimitKg;

    @Column(name = "charge_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal chargeAmount;

    @Column(name = "excess_charge_per_kg", precision = 10, scale = 2)
    private BigDecimal excessChargePerKg;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public BaggagePricingRule getRule() { return rule; }
    public void setRule(BaggagePricingRule rule) { this.rule = rule; }

    public BigDecimal getWeightLimitKg() { return weightLimitKg; }
    public void setWeightLimitKg(BigDecimal weightLimitKg) { this.weightLimitKg = weightLimitKg; }

    public BigDecimal getChargeAmount() { return chargeAmount; }
    public void setChargeAmount(BigDecimal chargeAmount) { this.chargeAmount = chargeAmount; }

    public BigDecimal getExcessChargePerKg() { return excessChargePerKg; }
    public void setExcessChargePerKg(BigDecimal excessChargePerKg) { this.excessChargePerKg = excessChargePerKg; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
```

### TypeScript 类型

```typescript
export interface BaggageWeightLimit {
  id?: number;
  weightLimitKg: number;        // 重量上限 (kg)
  chargeAmount: number;         // 收费金额
  excessChargePerKg?: number;   // 超重单价 (每kg, 可选)
  createdAt?: string;           // 创建时间 (只读)
  updatedAt?: string;           // 更新时间 (只读)
}
```

### 验证规则

**前端验证**:
```typescript
const weightLimitRules = {
  weightLimitKg: [
    { required: true, message: '请输入重量上限', trigger: 'blur' },
    { type: 'number', min: 0, max: 999.99, message: '重量应在 0 到 999.99 kg 之间', trigger: 'blur' }
  ],
  chargeAmount: [
    { required: true, message: '请输入收费金额', trigger: 'blur' },
    { type: 'number', min: 0, message: '金额必须大于等于 0', trigger: 'blur' }
  ],
  excessChargePerKg: [
    { type: 'number', min: 0, message: '超重单价必须大于等于 0', trigger: 'blur' }
  ]
};
```

**后端验证**:
```java
@NotNull(message = "重量上限不能为空")
@DecimalMin(value = "0.00", message = "重量必须大于等于 0")
@DecimalMax(value = "999.99", message = "重量不能超过 999.99 kg")
private BigDecimal weightLimitKg;

@NotNull(message = "收费金额不能为空")
@DecimalMin(value = "0.00", message = "金额必须大于等于 0")
private BigDecimal chargeAmount;

@DecimalMin(value = "0.00", message = "超重单价必须大于等于 0")
private BigDecimal excessChargePerKg;
```

---

## 数据模型使用示例

### 创建完整的规则 (包含关联数据)

#### Spring Boot Service 层
```java
@Service
@Transactional
public class BaggagePricingService {

    @Autowired
    private BaggagePricingRuleRepository ruleRepository;

    public BaggagePricingRule createRule(BaggagePricingRule rule) {
        // 建立双向关联
        rule.getPieceLimits().forEach(limit -> limit.setRule(rule));
        rule.getWeightLimits().forEach(limit -> limit.setRule(rule));

        // 保存主表和关联表 (CascadeType.ALL 自动保存关联数据)
        return ruleRepository.save(rule);
    }

    public BaggagePricingRule updateRule(Long id, BaggagePricingRule updatedRule) {
        BaggagePricingRule existingRule = ruleRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("规则不存在: " + id));

        // 更新主表字段
        existingRule.setRoute(updatedRule.getRoute());
        existingRule.setCabinClass(updatedRule.getCabinClass());
        existingRule.setBasePrice(updatedRule.getBasePrice());
        // ... 其他字段

        // 更新关联数据 (先清空,再添加)
        existingRule.getPieceLimits().clear();
        updatedRule.getPieceLimits().forEach(existingRule::addPieceLimit);

        existingRule.getWeightLimits().clear();
        updatedRule.getWeightLimits().forEach(existingRule::addWeightLimit);

        return ruleRepository.save(existingRule);
    }

    public void deleteRule(Long id) {
        // 级联删除会自动删除关联的件数和重量限制
        ruleRepository.deleteById(id);
    }
}
```

#### Vue 前端组件
```vue
<script setup lang="ts">
import { ref } from 'vue';
import { ElMessage } from 'element-plus';
import type { BaggagePricingRule } from '@/types/baggagePricing';

const ruleForm = ref<BaggagePricingRule>({
  route: '',
  cabinClass: '',
  basePrice: 0,
  currency: 'CNY',
  effectiveDate: '',
  expiryDate: null,
  description: '',
  pieceLimits: [],
  weightLimits: []
});

// 添加件数限制
const addPieceLimit = () => {
  ruleForm.value.pieceLimits.push({
    pieceCount: 1,
    chargeAmount: 0,
    isFree: false
  });
};

// 添加重量限制
const addWeightLimit = () => {
  ruleForm.value.weightLimits.push({
    weightLimitKg: 23,
    chargeAmount: 0,
    excessChargePerKg: 0
  });
};

// 提交表单
const submitForm = async () => {
  try {
    const response = await axios.post('/api/baggage-pricing/rules', ruleForm.value);
    ElMessage.success('创建规则成功');
  } catch (error) {
    ElMessage.error('创建规则失败: ' + error.message);
  }
};
</script>
```

---

## 数据迁移脚本

### Flyway 迁移脚本

#### V1__create_baggage_pricing_tables.sql
```sql
-- 创建主表
CREATE TABLE baggage_pricing_rule (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    route VARCHAR(50) NOT NULL,
    cabin_class VARCHAR(20) NOT NULL,
    base_price DECIMAL(10,2) NOT NULL,
    currency VARCHAR(3) NOT NULL DEFAULT 'CNY',
    effective_date DATE NOT NULL,
    expiry_date DATE NULL,
    description TEXT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_route (route),
    INDEX idx_cabin_class (cabin_class),
    INDEX idx_effective_date (effective_date),
    INDEX idx_route_cabin_date (route, cabin_class, effective_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 创建件数限制表
CREATE TABLE baggage_piece_limit (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    rule_id BIGINT NOT NULL,
    piece_count INT NOT NULL,
    charge_amount DECIMAL(10,2) NOT NULL,
    is_free BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_piece_limit_rule
        FOREIGN KEY (rule_id) REFERENCES baggage_pricing_rule(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    INDEX idx_rule_id (rule_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 创建重量限制表
CREATE TABLE baggage_weight_limit (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    rule_id BIGINT NOT NULL,
    weight_limit_kg DECIMAL(5,2) NOT NULL,
    charge_amount DECIMAL(10,2) NOT NULL,
    excess_charge_per_kg DECIMAL(10,2) NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_weight_limit_rule
        FOREIGN KEY (rule_id) REFERENCES baggage_pricing_rule(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    INDEX idx_rule_id (rule_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

#### V2__seed_sample_data.sql (可选 - 测试数据)
```sql
-- 插入示例规则
INSERT INTO baggage_pricing_rule (route, cabin_class, base_price, currency, effective_date, description)
VALUES
('PEK-SHA', '经济舱', 100.00, 'CNY', '2025-01-01', '北京-上海经济舱行李规则'),
('PEK-SHA', '商务舱', 0.00, 'CNY', '2025-01-01', '北京-上海商务舱行李规则(免费)'),
('BJS-NYC', '经济舱', 50.00, 'USD', '2025-01-01', '北京-纽约经济舱行李规则');

-- 插入示例件数限制
INSERT INTO baggage_piece_limit (rule_id, piece_count, charge_amount, is_free)
VALUES
(1, 1, 0.00, TRUE),   -- PEK-SHA经济舱: 1件免费
(1, 2, 100.00, FALSE), -- PEK-SHA经济舱: 2件收费100元
(2, 2, 0.00, TRUE),   -- PEK-SHA商务舱: 2件免费
(3, 1, 0.00, TRUE),   -- BJS-NYC经济舱: 1件免费
(3, 2, 50.00, FALSE); -- BJS-NYC经济舱: 2件收费50美元

-- 插入示例重量限制
INSERT INTO baggage_weight_limit (rule_id, weight_limit_kg, charge_amount, excess_charge_per_kg)
VALUES
(1, 23.00, 0.00, 10.00),  -- PEK-SHA经济舱: 23kg免费,超重每kg 10元
(2, 32.00, 0.00, 0.00),   -- PEK-SHA商务舱: 32kg免费
(3, 23.00, 0.00, 5.00);   -- BJS-NYC经济舱: 23kg免费,超重每kg 5美元
```

---

## 总结

### 数据模型特点

1. **关系完整性**: 使用外键约束和级联删除保证数据一致性
2. **类型安全**: JPA 实体和 TypeScript 类型定义严格对应
3. **验证双重保障**: 前端和后端验证规则保持一致
4. **索引优化**: 为常用查询字段创建索引,满足性能要求
5. **扩展性**: 支持多币种、多航线、多舱位的灵活配置

### 下一步

- 生成 API contracts (OpenAPI 规范)
- 生成 quickstart.md (开发环境设置)
- 开始实施 (运行 `/speckit.tasks` 生成任务清单)
