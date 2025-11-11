package com.baggage.pricing.repository;

import com.baggage.pricing.entity.BaggagePriceRecord;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface BaggagePriceRecordRepository extends BaseMapper<BaggagePriceRecord> {

    @Select("SELECT * FROM baggage_price_records WHERE created_at BETWEEN #{start} AND #{end}")
    List<BaggagePriceRecord> findByCreatedAtBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Select("SELECT * FROM baggage_price_records ORDER BY created_at DESC LIMIT 10")
    List<BaggagePriceRecord> findLatestRecords();
}