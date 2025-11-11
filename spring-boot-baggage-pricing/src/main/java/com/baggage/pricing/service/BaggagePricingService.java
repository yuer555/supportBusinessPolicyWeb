package com.baggage.pricing.service;

import com.baggage.pricing.entity.*;
import java.math.BigDecimal;
import java.util.List;

public interface BaggagePricingService {

    /**
     * 计算行李价格
     * @param weight 重量(kg)
     * @param length 长度(cm)
     * @param width 宽度(cm)
     * @param height 高度(cm)
     * @param specialItemType 特殊物品类型
     * @param origin 起始地
     * @param destination 目的地
     * @return 计算后的价格
     */
    BigDecimal calculatePrice(BigDecimal weight, BigDecimal length, BigDecimal width, BigDecimal height,
                             String specialItemType, String origin, String destination);

    /**
     * 获取所有有效的价格规则
     * @return 价格规则列表
     */
    List<BaggagePricingRule> getAllActiveRules();

    /**
     * 根据ID获取价格规则
     * @param id 规则ID
     * @return 价格规则
     */
    BaggagePricingRule getRuleById(Long id);

    /**
     * 创建新的价格规则
     * @param rule 价格规则
     * @return 创建后的价格规则
     */
    BaggagePricingRule createRule(BaggagePricingRule rule);

    /**
     * 更新价格规则
     * @param id 规则ID
     * @param rule 更新的价格规则
     * @return 更新后的价格规则
     */
    BaggagePricingRule updateRule(Long id, BaggagePricingRule rule);

    /**
     * 删除价格规则
     * @param id 规则ID
     */
    void deleteRule(Long id);

    /**
     * 获取特殊物品附加费
     * @param itemType 物品类型
     * @return 附加费
     */
    SpecialItemFee getSpecialItemFee(String itemType);

    /**
     * 获取路线价格倍数
     * @param origin 起始地
     * @param destination 目的地
     * @return 路线定价信息
     */
    RoutePricing getRoutePricing(String origin, String destination);
}