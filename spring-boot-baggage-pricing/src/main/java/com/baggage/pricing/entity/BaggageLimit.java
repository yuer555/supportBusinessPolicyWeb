package com.baggage.pricing.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 行李限制实体 (统一限制表)
 * Feature: 002-baggage-pricing-refactor
 *
 * 数据库表: baggage_limit
 *
 * 设计说明:
 * - 通过 limit_type 字段区分件数限制(PIECE)和重量限制(WEIGHT)
 * - 简化设计,避免拆分为两张表
 * - 支持级联删除 (当主规则删除时,所有关联限制自动删除)
 */
@Data
@TableName("baggage_limit")
public class BaggageLimit {

    /**
     * 限制ID (主键,自增)
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 规则ID (外键)
     * 关联到 baggage_pricing_rule.id
     */
    @TableField("rule_id")
    private Long ruleId;

    /**
     * 限制类型
     * - PIECE: 件数限制 (limit_value 表示件数)
     * - WEIGHT: 重量限制 (limit_value 表示重量kg)
     */
    @TableField("limit_type")
    private String limitType;

    /**
     * 限制值
     * - 当 limitType = PIECE: 表示件数 (如: 1, 2, 3)
     * - 当 limitType = WEIGHT: 表示重量上限(kg) (如: 23.00, 32.00)
     */
    @TableField("limit_value")
    private BigDecimal limitValue;

    /**
     * 收费金额
     * 该限制对应的收费金额
     */
    @TableField("charge_amount")
    private BigDecimal chargeAmount;

    /**
     * 是否免费
     * true: 该限制范围内免费
     * false: 需要收费
     */
    @TableField("is_free")
    private Boolean isFree;

    /**
     * 超重单价 (每kg)
     * 仅当 limitType = WEIGHT 时使用
     * 表示超出 limitValue 后每增加 1kg 的收费金额
     */
    @TableField("excess_charge_per_kg")
    private BigDecimal excessChargePerKg;

    /**
     * 创建时间 (自动填充)
     */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 更新时间 (自动填充)
     */
    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    /**
     * 限制类型常量
     */
    public static final String TYPE_PIECE = "PIECE";
    public static final String TYPE_WEIGHT = "WEIGHT";

    /**
     * 业务方法: 判断是否为件数限制
     */
    public boolean isPieceLimit() {
        return TYPE_PIECE.equals(limitType);
    }

    /**
     * 业务方法: 判断是否为重量限制
     */
    public boolean isWeightLimit() {
        return TYPE_WEIGHT.equals(limitType);
    }

    /**
     * 业务方法: 获取限制值的整数部分 (用于件数)
     */
    public Integer getPieceCount() {
        if (isPieceLimit() && limitValue != null) {
            return limitValue.intValue();
        }
        return null;
    }

    /**
     * 业务方法: 获取限制值 (用于重量,保留小数)
     */
    public BigDecimal getWeightLimitKg() {
        if (isWeightLimit()) {
            return limitValue;
        }
        return null;
    }

    /**
     * 业务方法: 计算超重费用
     *
     * @param actualWeight 实际重量(kg)
     * @return 超重费用,如果未超重返回 0
     */
    public BigDecimal calculateExcessWeightCharge(BigDecimal actualWeight) {
        if (!isWeightLimit() || actualWeight == null || limitValue == null) {
            return BigDecimal.ZERO;
        }

        // 计算超重部分
        BigDecimal excess = actualWeight.subtract(limitValue);
        if (excess.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        // 如果有超重单价,计算超重费用
        if (excessChargePerKg != null && excessChargePerKg.compareTo(BigDecimal.ZERO) > 0) {
            return excess.multiply(excessChargePerKg);
        }

        return BigDecimal.ZERO;
    }
}
