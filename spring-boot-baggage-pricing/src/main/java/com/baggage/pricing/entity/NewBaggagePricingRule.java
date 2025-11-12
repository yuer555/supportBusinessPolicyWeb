package com.baggage.pricing.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 行李计价规则实体 (主表)
 * Feature: 002-baggage-pricing-refactor
 *
 * 数据库表: baggage_pricing_rule
 *
 * 业务说明:
 * - 存储行李价格规则的核心信息
 * - 通过关联表 baggage_limit 存储件数和重量限制
 * - 支持多航线、多舱位的差异化定价
 */
@Data
@TableName("baggage_pricing_rule")
public class NewBaggagePricingRule {

    /**
     * 规则ID (主键,自增)
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 航线 (如: PEK-SHA, BJS-NYC)
     * 格式: 起始地-目的地 (使用IATA三字代码)
     */
    @TableField("route")
    private String route;

    /**
     * 舱位 (如: 经济舱, 商务舱, 头等舱)
     */
    @TableField("cabin_class")
    private String cabinClass;

    /**
     * 基础价格
     * 注意: 实际收费可能根据件数和重量限制有所不同
     */
    @TableField("base_price")
    private BigDecimal basePrice;

    /**
     * 货币代码 (ISO 4217)
     * 如: CNY(人民币), USD(美元), EUR(欧元)
     */
    @TableField("currency")
    private String currency;

    /**
     * 生效日期
     * 规则从此日期开始生效
     */
    @TableField("effective_date")
    private LocalDate effectiveDate;

    /**
     * 失效日期
     * NULL 表示永久有效
     */
    @TableField("expiry_date")
    private LocalDate expiryDate;

    /**
     * 规则描述
     * 可选字段,用于记录规则的详细说明
     */
    @TableField("description")
    private String description;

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
     * 行李限制列表 (关联查询)
     * 不存储在数据库中,通过关联查询填充
     * 包含 PIECE(件数限制) 和 WEIGHT(重量限制)
     */
    @TableField(exist = false)
    private List<BaggageLimit> limits;

    /**
     * 业务方法: 判断规则是否当前有效
     *
     * @return true 如果规则在当前日期内有效
     */
    public boolean isEffective() {
        LocalDate now = LocalDate.now();

        // 检查是否已生效
        if (effectiveDate != null && now.isBefore(effectiveDate)) {
            return false;
        }

        // 检查是否已失效
        if (expiryDate != null && now.isAfter(expiryDate)) {
            return false;
        }

        return true;
    }

    /**
     * 业务方法: 判断规则是否适用于指定日期
     *
     * @param date 查询日期
     * @return true 如果规则在指定日期内有效
     */
    public boolean isEffectiveOn(LocalDate date) {
        if (date == null) {
            return false;
        }

        // 检查是否已生效
        if (effectiveDate != null && date.isBefore(effectiveDate)) {
            return false;
        }

        // 检查是否已失效
        if (expiryDate != null && date.isAfter(expiryDate)) {
            return false;
        }

        return true;
    }
}
