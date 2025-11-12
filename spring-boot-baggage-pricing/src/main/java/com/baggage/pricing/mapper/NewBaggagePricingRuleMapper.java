package com.baggage.pricing.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baggage.pricing.entity.NewBaggagePricingRule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

/**
 * 行李计价规则 Mapper 接口
 * Feature: 002-baggage-pricing-refactor
 *
 * 继承 MyBatis-Plus BaseMapper,自动提供CRUD方法:
 * - insert(entity): 插入记录
 * - deleteById(id): 根据ID删除
 * - updateById(entity): 根据ID更新
 * - selectById(id): 根据ID查询
 * - selectList(queryWrapper): 条件查询列表
 * - selectPage(page, queryWrapper): 分页查询
 */
@Mapper
public interface NewBaggagePricingRuleMapper extends BaseMapper<NewBaggagePricingRule> {

    /**
     * 查询规则及其关联的所有限制信息
     * 自定义SQL,实现一对多关联查询
     *
     * @param ruleId 规则ID
     * @return 包含关联限制信息的规则对象
     */
    @Select("SELECT * FROM baggage_pricing_rule WHERE id = #{ruleId}")
    NewBaggagePricingRule selectWithLimits(@Param("ruleId") Long ruleId);

    /**
     * 根据航线和舱位查询规则
     *
     * @param route 航线 (如: PEK-SHA)
     * @param cabinClass 舱位 (如: 经济舱)
     * @return 匹配的规则列表
     */
    @Select("SELECT * FROM baggage_pricing_rule " +
            "WHERE route = #{route} AND cabin_class = #{cabinClass} " +
            "ORDER BY effective_date DESC")
    List<NewBaggagePricingRule> selectByRouteAndCabin(
            @Param("route") String route,
            @Param("cabinClass") String cabinClass
    );

    /**
     * 查询指定日期有效的规则
     *
     * @param date 查询日期
     * @return 有效规则列表
     */
    @Select("SELECT * FROM baggage_pricing_rule " +
            "WHERE effective_date <= #{date} " +
            "AND (expiry_date IS NULL OR expiry_date >= #{date}) " +
            "ORDER BY route, cabin_class")
    List<NewBaggagePricingRule> selectEffectiveRules(@Param("date") LocalDate date);

    /**
     * 分页查询规则(支持筛选条件)
     * 注意: 具体筛选逻辑在 Service 层使用 QueryWrapper 实现
     *
     * @param page 分页参数
     * @return 分页结果
     */
    IPage<NewBaggagePricingRule> selectPageWithFilters(Page<NewBaggagePricingRule> page);
}
