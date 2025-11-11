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
@TableName("baggage_price_records")
public class BaggagePriceRecord {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("baggage_weight")
    private BigDecimal baggageWeight;

    @TableField("baggage_length")
    private BigDecimal baggageLength;

    @TableField("baggage_width")
    private BigDecimal baggageWidth;

    @TableField("baggage_height")
    private BigDecimal baggageHeight;

    @TableField("calculated_price")
    private BigDecimal calculatedPrice;

    @TableField("applied_rule_id")
    private Long appliedRuleId;

    @TableField("special_item_type")
    private String specialItemType;

    @TableField("route_id")
    private Long routeId;

    @TableField("calculation_details")
    private String calculationDetails;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    // MyBatis-Plus不直接支持关联关系，如需要关联数据请在Service层手动查询或使用自定义SQL
    @TableField(exist = false)
    private BaggagePricingRule appliedRule;

    @TableField(exist = false)
    private RoutePricing route;
}