package com.baggage.pricing.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baggage.pricing.entity.BaggageLimit;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 行李限制 Mapper 接口
 * Feature: 002-baggage-pricing-refactor
 *
 * 继承 MyBatis-Plus BaseMapper,自动提供CRUD方法
 */
@Mapper
public interface BaggageLimitMapper extends BaseMapper<BaggageLimit> {

    /**
     * 根据规则ID查询所有限制
     *
     * @param ruleId 规则ID
     * @return 限制列表 (包含 PIECE 和 WEIGHT 类型)
     */
    @Select("SELECT * FROM baggage_limit WHERE rule_id = #{ruleId} " +
            "ORDER BY limit_type, limit_value")
    List<BaggageLimit> selectByRuleId(@Param("ruleId") Long ruleId);

    /**
     * 根据规则ID和限制类型查询限制
     *
     * @param ruleId 规则ID
     * @param limitType 限制类型 (PIECE 或 WEIGHT)
     * @return 指定类型的限制列表
     */
    @Select("SELECT * FROM baggage_limit " +
            "WHERE rule_id = #{ruleId} AND limit_type = #{limitType} " +
            "ORDER BY limit_value")
    List<BaggageLimit> selectByRuleIdAndType(
            @Param("ruleId") Long ruleId,
            @Param("limitType") String limitType
    );

    /**
     * 查询规则的件数限制
     *
     * @param ruleId 规则ID
     * @return 件数限制列表
     */
    default List<BaggageLimit> selectPieceLimitsByRuleId(Long ruleId) {
        return selectByRuleIdAndType(ruleId, BaggageLimit.TYPE_PIECE);
    }

    /**
     * 查询规则的重量限制
     *
     * @param ruleId 规则ID
     * @return 重量限制列表
     */
    default List<BaggageLimit> selectWeightLimitsByRuleId(Long ruleId) {
        return selectByRuleIdAndType(ruleId, BaggageLimit.TYPE_WEIGHT);
    }

    /**
     * 批量插入限制
     * 注意: MyBatis-Plus 提供的 insertBatch 方法需要在 Service 层调用
     *
     * @param limits 限制列表
     * @return 插入的记录数
     */
    default int batchInsert(List<BaggageLimit> limits) {
        int count = 0;
        for (BaggageLimit limit : limits) {
            count += insert(limit);
        }
        return count;
    }

    /**
     * 根据规则ID删除所有限制
     * 注意: 外键配置了 ON DELETE CASCADE,删除主规则时会自动删除关联限制
     * 此方法用于手动清理或更新场景
     *
     * @param ruleId 规则ID
     * @return 删除的记录数
     */
    @Delete("DELETE FROM baggage_limit WHERE rule_id = #{ruleId}")
    int deleteByRuleId(@Param("ruleId") Long ruleId);

    /**
     * 根据规则ID和限制类型删除限制
     *
     * @param ruleId 规则ID
     * @param limitType 限制类型
     * @return 删除的记录数
     */
    @Delete("DELETE FROM baggage_limit WHERE rule_id = #{ruleId} AND limit_type = #{limitType}")
    int deleteByRuleIdAndType(
            @Param("ruleId") Long ruleId,
            @Param("limitType") String limitType
    );
}
