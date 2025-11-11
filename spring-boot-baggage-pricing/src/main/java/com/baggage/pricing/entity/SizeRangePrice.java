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
@TableName("size_range_prices")
public class SizeRangePrice {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("rule_id")
    private Long ruleId;

    @TableField("min_size")
    private BigDecimal minSize;

    @TableField("max_size")
    private BigDecimal maxSize;

    @TableField("price")
    private BigDecimal price;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    // MyBatis-Plus不直接支持关联关系，如需要关联数据请在Service层手动查询或使用自定义SQL
    @TableField(exist = false)
    private BaggagePricingRule rule;
}