package com.baggage.pricing.repository;

import com.baggage.pricing.entity.BaggagePricingRule;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface BaggagePricingRuleRepository extends BaseMapper<BaggagePricingRule> {

    @Select("SELECT * FROM baggage_pricing_rules WHERE is_active = #{isActive} ORDER BY created_at DESC")
    List<BaggagePricingRule> findByIsActiveOrderByCreatedAtDesc(@Param("isActive") Integer isActive);

    @Select("SELECT * FROM baggage_pricing_rules WHERE rule_type = #{ruleType} AND is_active = #{isActive}")
    List<BaggagePricingRule> findByRuleTypeAndIsActive(@Param("ruleType") String ruleType, @Param("isActive") Integer isActive);

    @Select("SELECT * FROM baggage_pricing_rules WHERE is_active = 1 AND rule_type = #{ruleType} ORDER BY base_price ASC")
    List<BaggagePricingRule> findActiveRulesByTypeOrderedByBasePriceAsc(@Param("ruleType") String ruleType);
}