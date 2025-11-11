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
@TableName("special_item_fees")
public class SpecialItemFee {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("item_type")
    private String itemType; // FRAGILE, OVERSIZE, LIQUID, ELECTRONIC

    @TableField("additional_fee")
    private BigDecimal additionalFee;

    @TableField("description")
    private String description;

    @TableField("is_active")
    private Integer isActive = 1; // 0-禁用，1-启用

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}