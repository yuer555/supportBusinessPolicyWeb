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
@TableName("route_pricing")
public class RoutePricing {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("origin")
    private String origin;

    @TableField("destination")
    private String destination;

    @TableField("base_rule_id")
    private Long baseRuleId;

    @TableField("price_multiplier")
    private BigDecimal priceMultiplier = BigDecimal.ONE;

    @TableField("is_active")
    private Integer isActive = 1; // 0-禁用，1-启用

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    // MyBatis-Plus不直接支持关联关系，如需要关联数据请在Service层手动查询或使用自定义SQL
    @TableField(exist = false)
    private BaggagePricingRule baseRule;
}