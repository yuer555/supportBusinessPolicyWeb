package com.baggage.pricing.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("baggage_pricing_rules")
public class BaggagePricingRule {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("rule_name")
    private String ruleName;

    @TableField("rule_type")
    private String ruleType; // WEIGHT, SIZE, PIECE

    @TableField("base_price")
    private BigDecimal basePrice = BigDecimal.ZERO;

    @TableField("unit_price")
    private BigDecimal unitPrice = BigDecimal.ZERO;

    @TableField("is_active")
    private Integer isActive = 1; // 0-禁用，1-启用

    @TableField("description")
    private String description;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}