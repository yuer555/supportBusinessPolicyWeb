package com.baggage.pricing.repository;

import com.baggage.pricing.entity.SpecialItemFee;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface SpecialItemFeeRepository extends BaseMapper<SpecialItemFee> {

    @Select("SELECT * FROM special_item_fees WHERE is_active = #{isActive}")
    List<SpecialItemFee> findByIsActive(@Param("isActive") Integer isActive);

    @Select("SELECT * FROM special_item_fees WHERE item_type = #{itemType} AND is_active = #{isActive} LIMIT 1")
    SpecialItemFee findByItemTypeAndIsActive(@Param("itemType") String itemType, @Param("isActive") Integer isActive);
}