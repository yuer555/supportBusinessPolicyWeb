package com.baggage.pricing.controller;

import com.baggage.pricing.entity.BaggagePricingRule;
import com.baggage.pricing.entity.RoutePricing;
import com.baggage.pricing.entity.SpecialItemFee;
import com.baggage.pricing.service.BaggagePricingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/baggage-pricing-old")
@CrossOrigin(origins = "*")
public class BaggagePricingController {

    @Autowired
    private BaggagePricingService baggagePricingService;

    /**
     * 计算行李价格
     */
    @GetMapping("/calculate")
    public ResponseEntity<BigDecimal> calculatePrice(
            @RequestParam(required = false) BigDecimal weight,
            @RequestParam(required = false) BigDecimal length,
            @RequestParam(required = false) BigDecimal width,
            @RequestParam(required = false) BigDecimal height,
            @RequestParam(required = false) String specialItemType,
            @RequestParam(required = false) String origin,
            @RequestParam(required = false) String destination) {

        BigDecimal price = baggagePricingService.calculatePrice(
                weight, length, width, height, specialItemType, origin, destination);
        return ResponseEntity.ok(price);
    }

    /**
     * 获取所有有效的价格规则
     */
    @GetMapping("/rules")
    public ResponseEntity<List<BaggagePricingRule>> getAllActiveRules() {
        List<BaggagePricingRule> rules = baggagePricingService.getAllActiveRules();
        return ResponseEntity.ok(rules);
    }

    /**
     * 根据ID获取价格规则
     */
    @GetMapping("/rules/{id}")
    public ResponseEntity<BaggagePricingRule> getRuleById(@PathVariable Long id) {
        BaggagePricingRule rule = baggagePricingService.getRuleById(id);
        if (rule != null) {
            return ResponseEntity.ok(rule);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 创建新的价格规则
     */
    @PostMapping("/rules")
    public ResponseEntity<BaggagePricingRule> createRule(@RequestBody BaggagePricingRule rule) {
        BaggagePricingRule createdRule = baggagePricingService.createRule(rule);
        return ResponseEntity.ok(createdRule);
    }

    /**
     * 更新价格规则
     */
    @PutMapping("/rules/{id}")
    public ResponseEntity<BaggagePricingRule> updateRule(@PathVariable Long id, @RequestBody BaggagePricingRule rule) {
        BaggagePricingRule updatedRule = baggagePricingService.updateRule(id, rule);
        if (updatedRule != null) {
            return ResponseEntity.ok(updatedRule);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 删除价格规则
     */
    @DeleteMapping("/rules/{id}")
    public ResponseEntity<Void> deleteRule(@PathVariable Long id) {
        baggagePricingService.deleteRule(id);
        return ResponseEntity.ok().build();
    }

    /**
     * 获取特殊物品附加费
     */
    @GetMapping("/special-fees/{itemType}")
    public ResponseEntity<SpecialItemFee> getSpecialItemFee(@PathVariable String itemType) {
        SpecialItemFee fee = baggagePricingService.getSpecialItemFee(itemType);
        if (fee != null) {
            return ResponseEntity.ok(fee);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 获取路线价格倍数
     */
    @GetMapping("/routes")
    public ResponseEntity<RoutePricing> getRoutePricing(
            @RequestParam String origin,
            @RequestParam String destination) {
        RoutePricing routePricing = baggagePricingService.getRoutePricing(origin, destination);
        if (routePricing != null) {
            return ResponseEntity.ok(routePricing);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}