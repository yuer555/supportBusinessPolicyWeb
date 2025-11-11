package com.baggage.pricing.repository;

import com.baggage.pricing.entity.RoutePricing;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface RoutePricingRepository extends BaseMapper<RoutePricing> {

    @Select("SELECT * FROM route_pricing WHERE is_active = #{isActive}")
    List<RoutePricing> findByIsActive(@Param("isActive") Integer isActive);

    @Select("SELECT * FROM route_pricing WHERE origin = #{origin} AND destination = #{destination} AND is_active = #{isActive} LIMIT 1")
    RoutePricing findByOriginAndDestinationAndIsActive(@Param("origin") String origin, @Param("destination") String destination, @Param("isActive") Integer isActive);
}