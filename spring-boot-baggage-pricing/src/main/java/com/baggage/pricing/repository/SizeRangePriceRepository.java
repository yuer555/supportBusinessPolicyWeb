package com.baggage.pricing.repository;

import com.baggage.pricing.entity.SizeRangePrice;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface SizeRangePriceRepository extends BaseMapper<SizeRangePrice> {

    @Select("SELECT * FROM size_range_prices WHERE rule_id = #{ruleId}")
    List<SizeRangePrice> findByRuleId(@Param("ruleId") Long ruleId);

    @Select("SELECT * FROM size_range_prices WHERE rule_id = #{ruleId} AND #{size} BETWEEN min_size AND max_size")
    List<SizeRangePrice> findSizeRangeBySize(@Param("ruleId") Long ruleId, @Param("size") BigDecimal size);
}