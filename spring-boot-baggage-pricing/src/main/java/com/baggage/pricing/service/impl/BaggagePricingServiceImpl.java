package com.baggage.pricing.service.impl;

import com.baggage.pricing.entity.*;
import com.baggage.pricing.repository.*;
import com.baggage.pricing.service.BaggagePricingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

@Service
@Transactional
public class BaggagePricingServiceImpl implements BaggagePricingService {

    @Autowired
    private BaggagePricingRuleRepository ruleRepository;

    @Autowired
    private WeightRangePriceRepository weightRangeRepository;

    @Autowired
    private SizeRangePriceRepository sizeRangeRepository;

    @Autowired
    private SpecialItemFeeRepository specialItemFeeRepository;

    @Autowired
    private RoutePricingRepository routePricingRepository;

    @Autowired
    private BaggagePriceRecordRepository priceRecordRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public BigDecimal calculatePrice(BigDecimal weight, BigDecimal length, BigDecimal width, BigDecimal height,
                                   String specialItemType, String origin, String destination) {

        Map<String, Object> calculationDetails = new HashMap<>();
        Map<String, Object> inputMap = new HashMap<>();
        inputMap.put("weight", weight);
        inputMap.put("length", length);
        inputMap.put("width", width);
        inputMap.put("height", height);
        inputMap.put("specialItemType", specialItemType);
        inputMap.put("origin", origin);
        inputMap.put("destination", destination);
        calculationDetails.put("input", inputMap);

        BigDecimal totalPrice = BigDecimal.ZERO;
        BaggagePricingRule appliedRule = null;
        Long appliedRuleId = null;
        Long routeId = null;

        // 1. 计算基础价格（优先按重量计算，其次按尺寸）
        if (weight != null && weight.compareTo(BigDecimal.ZERO) > 0) {
            // 按重量计算
            appliedRule = findBestWeightRule(weight);
            if (appliedRule != null) {
                appliedRuleId = appliedRule.getId();
                totalPrice = calculateWeightBasedPrice(appliedRule, weight);
                Map<String, Object> weightCalcMap = new HashMap<>();
                weightCalcMap.put("ruleId", appliedRule.getId());
                weightCalcMap.put("ruleName", appliedRule.getRuleName());
                weightCalcMap.put("basePrice", appliedRule.getBasePrice());
                weightCalcMap.put("unitPrice", appliedRule.getUnitPrice());
                weightCalcMap.put("weight", weight);
                weightCalcMap.put("calculatedPrice", totalPrice);
                calculationDetails.put("weightCalculation", weightCalcMap);
            }
        } else if (length != null && width != null && height != null &&
                   length.compareTo(BigDecimal.ZERO) > 0 &&
                   width.compareTo(BigDecimal.ZERO) > 0 &&
                   height.compareTo(BigDecimal.ZERO) > 0) {
            // 按尺寸计算
            BigDecimal volume = length.multiply(width).multiply(height)
                .divide(new BigDecimal("1000"), 2, RoundingMode.HALF_UP); // 转换为立方分米
            appliedRule = findBestSizeRule(volume);
            if (appliedRule != null) {
                appliedRuleId = appliedRule.getId();
                totalPrice = calculateSizeBasedPrice(appliedRule, volume);
                Map<String, Object> sizeCalcMap = new HashMap<>();
                sizeCalcMap.put("ruleId", appliedRule.getId());
                sizeCalcMap.put("ruleName", appliedRule.getRuleName());
                sizeCalcMap.put("basePrice", appliedRule.getBasePrice());
                sizeCalcMap.put("unitPrice", appliedRule.getUnitPrice());
                sizeCalcMap.put("volume", volume);
                sizeCalcMap.put("calculatedPrice", totalPrice);
                calculationDetails.put("sizeCalculation", sizeCalcMap);
            }
        }

        // 2. 添加特殊物品附加费
        BigDecimal specialItemFee = BigDecimal.ZERO;
        if (specialItemType != null && !specialItemType.isEmpty()) {
            SpecialItemFee specialFee = specialItemFeeRepository
                .findByItemTypeAndIsActive(specialItemType, 1);
            if (specialFee != null) {
                specialItemFee = specialFee.getAdditionalFee();
                totalPrice = totalPrice.add(specialItemFee);
                Map<String, Object> specialFeeMap = new HashMap<>();
                specialFeeMap.put("itemType", specialItemType);
                specialFeeMap.put("fee", specialItemFee);
                calculationDetails.put("specialItemFee", specialFeeMap);
            }
        }

        // 3. 应用路线倍数
        BigDecimal routeMultiplier = BigDecimal.ONE;
        RoutePricing routePricing = null;
        if (origin != null && destination != null) {
            routePricing = routePricingRepository
                .findByOriginAndDestinationAndIsActive(origin, destination, 1);
            if (routePricing != null) {
                routeId = routePricing.getId();
                routeMultiplier = routePricing.getPriceMultiplier();
                totalPrice = totalPrice.multiply(routeMultiplier)
                    .setScale(2, RoundingMode.HALF_UP);
                Map<String, Object> routeMap = new HashMap<>();
                routeMap.put("origin", origin);
                routeMap.put("destination", destination);
                routeMap.put("multiplier", routeMultiplier);
                routeMap.put("multipliedPrice", totalPrice);
                calculationDetails.put("routeMultiplier", routeMap);
            }
        }

        calculationDetails.put("totalPrice", totalPrice);

        // 4. 保存计算记录
        BaggagePriceRecord record = new BaggagePriceRecord();
        record.setBaggageWeight(weight);
        record.setBaggageLength(length);
        record.setBaggageWidth(width);
        record.setBaggageHeight(height);
        record.setCalculatedPrice(totalPrice);
        record.setAppliedRuleId(appliedRuleId);
        record.setSpecialItemType(specialItemType);
        record.setRouteId(routeId);

        try {
            record.setCalculationDetails(objectMapper.writeValueAsString(calculationDetails));
        } catch (Exception e) {
            // 如果序列化失败，存储简化版本
            record.setCalculationDetails("计算详情");
        }

        priceRecordRepository.insert(record);

        return totalPrice;
    }

    private BaggagePricingRule findBestWeightRule(BigDecimal weight) {
        // 查找按重量计费的有效规则
        List<BaggagePricingRule> weightRules = ruleRepository
            .findByRuleTypeAndIsActive("WEIGHT", 1);

        if (!weightRules.isEmpty()) {
            return weightRules.get(0); // 返回第一个找到的规则
        }

        // 如果没有专门的重量规则，查找通用规则
        List<BaggagePricingRule> allRules = ruleRepository
            .findByIsActiveOrderByCreatedAtDesc(1);

        return allRules.stream()
            .filter(rule -> "WEIGHT".equals(rule.getRuleType()))
            .findFirst()
            .orElse(null);
    }

    private BigDecimal calculateWeightBasedPrice(BaggagePricingRule rule, BigDecimal weight) {
        // 先检查是否有重量区间价格
        List<WeightRangePrice> rangePrices = weightRangeRepository
            .findWeightRangeByWeight(rule.getId(), weight);

        if (!rangePrices.isEmpty()) {
            return rangePrices.get(0).getPrice(); // 返回匹配的第一个区间价格
        }

        // 使用基础价格+单价*重量计算
        return rule.getBasePrice()
            .add(rule.getUnitPrice().multiply(weight))
            .setScale(2, RoundingMode.HALF_UP);
    }

    private BaggagePricingRule findBestSizeRule(BigDecimal volume) {
        // 查找按尺寸计费的有效规则
        List<BaggagePricingRule> sizeRules = ruleRepository
            .findByRuleTypeAndIsActive("SIZE", 1);

        if (!sizeRules.isEmpty()) {
            return sizeRules.get(0); // 返回第一个找到的规则
        }

        return null;
    }

    private BigDecimal calculateSizeBasedPrice(BaggagePricingRule rule, BigDecimal volume) {
        // 先检查是否有尺寸区间价格
        List<SizeRangePrice> rangePrices = sizeRangeRepository
            .findSizeRangeBySize(rule.getId(), volume);

        if (!rangePrices.isEmpty()) {
            return rangePrices.get(0).getPrice(); // 返回匹配的第一个区间价格
        }

        // 使用基础价格+单价*体积计算
        return rule.getBasePrice()
            .add(rule.getUnitPrice().multiply(volume))
            .setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public List<BaggagePricingRule> getAllActiveRules() {
        return ruleRepository.findByIsActiveOrderByCreatedAtDesc(1);
    }

    @Override
    public BaggagePricingRule getRuleById(Long id) {
        return ruleRepository.selectById(id);
    }

    @Override
    public BaggagePricingRule createRule(BaggagePricingRule rule) {
        ruleRepository.insert(rule);
        return rule;
    }

    @Override
    public BaggagePricingRule updateRule(Long id, BaggagePricingRule rule) {
        rule.setId(id);
        ruleRepository.updateById(rule);
        return rule;
    }

    @Override
    public void deleteRule(Long id) {
        ruleRepository.deleteById(id);
    }

    @Override
    public SpecialItemFee getSpecialItemFee(String itemType) {
        return specialItemFeeRepository
            .findByItemTypeAndIsActive(itemType, 1);
    }

    @Override
    public RoutePricing getRoutePricing(String origin, String destination) {
        return routePricingRepository
            .findByOriginAndDestinationAndIsActive(origin, destination, 1);
    }
}