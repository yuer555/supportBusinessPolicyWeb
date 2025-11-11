package com.baggage.pricing.repository;

import com.baggage.pricing.entity.WeightRangePrice;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface WeightRangePriceRepository extends BaseMapper<WeightRangePrice> {

    @Select("SELECT * FROM weight_range_prices WHERE rule_id = #{ruleId}")
    List<WeightRangePrice> findByRuleId(@Param("ruleId") Long ruleId);

    @Select("SELECT * FROM weight_range_prices WHERE rule_id = #{ruleId} AND #{weight} BETWEEN min_weight AND max_weight")
    List<WeightRangePrice> findWeightRangeByWeight(@Param("ruleId") Long ruleId, @Param("weight") BigDecimal weight);
}