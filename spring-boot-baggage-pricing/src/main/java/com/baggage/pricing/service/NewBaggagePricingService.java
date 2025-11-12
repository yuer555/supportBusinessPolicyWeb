package com.baggage.pricing.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baggage.pricing.entity.BaggageLimit;
import com.baggage.pricing.entity.NewBaggagePricingRule;
import com.baggage.pricing.mapper.BaggageLimitMapper;
import com.baggage.pricing.mapper.NewBaggagePricingRuleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * 行李计价规则服务层
 * Feature: 002-baggage-pricing-refactor
 *
 * 职责:
 * 1. 实现业务逻辑
 * 2. 处理事务
 * 3. 调用 Mapper 进行数据库操作
 * 4. 处理主表和关联表的级联操作
 */
@Service
public class NewBaggagePricingService {

    @Autowired
    private NewBaggagePricingRuleMapper ruleMapper;

    @Autowired
    private BaggageLimitMapper limitMapper;

    /**
     * 分页查询规则 (支持筛选条件)
     *
     * @param page 页码 (从 0 开始)
     * @param size 每页大小
     * @param route 航线筛选 (可选)
     * @param cabinClass 舱位筛选 (可选)
     * @param currency 货币筛选 (可选)
     * @return 分页结果
     */
    public IPage<NewBaggagePricingRule> getAllRules(
            int page,
            int size,
            String route,
            String cabinClass,
            String currency
    ) {
        Page<NewBaggagePricingRule> pageParam = new Page<>(page + 1, size); // MyBatis-Plus 页码从 1 开始

        QueryWrapper<NewBaggagePricingRule> queryWrapper = new QueryWrapper<>();

        // 添加筛选条件
        if (route != null && !route.trim().isEmpty()) {
            queryWrapper.eq("route", route);
        }

        if (cabinClass != null && !cabinClass.trim().isEmpty()) {
            queryWrapper.eq("cabin_class", cabinClass);
        }

        if (currency != null && !currency.trim().isEmpty()) {
            queryWrapper.eq("currency", currency);
        }

        // 排序: 按创建时间降序
        queryWrapper.orderByDesc("created_at");

        // 执行分页查询
        IPage<NewBaggagePricingRule> result = ruleMapper.selectPage(pageParam, queryWrapper);

        // 为每条规则加载关联的限制信息
        result.getRecords().forEach(rule -> {
            List<BaggageLimit> limits = limitMapper.selectByRuleId(rule.getId());
            rule.setLimits(limits);
        });

        return result;
    }

    /**
     * 根据 ID 查询规则 (包含关联的限制信息)
     *
     * @param id 规则 ID
     * @return 规则对象,如果不存在返回 null
     */
    public NewBaggagePricingRule getRuleById(Long id) {
        NewBaggagePricingRule rule = ruleMapper.selectById(id);

        if (rule != null) {
            // 加载关联的限制信息
            List<BaggageLimit> limits = limitMapper.selectByRuleId(id);
            rule.setLimits(limits);
        }

        return rule;
    }

    /**
     * 创建新规则 (事务性保存主表和关联表)
     *
     * @param rule 规则对象 (包含 limits)
     * @return 保存后的规则对象 (包含自增 ID)
     */
    @Transactional(rollbackFor = Exception.class)
    public NewBaggagePricingRule createRule(NewBaggagePricingRule rule) {
        // 1. 保存主表
        ruleMapper.insert(rule);

        // 2. 保存关联的限制信息
        if (rule.getLimits() != null && !rule.getLimits().isEmpty()) {
            for (BaggageLimit limit : rule.getLimits()) {
                limit.setRuleId(rule.getId()); // 设置外键
                limitMapper.insert(limit);
            }
        }

        // 3. 重新查询完整数据并返回
        return getRuleById(rule.getId());
    }

    /**
     * 更新规则 (事务性更新主表和关联表)
     * 策略: 先删除所有旧限制,再插入新限制
     *
     * @param id 规则 ID
     * @param updatedRule 更新后的规则对象
     * @return 更新后的规则对象
     * @throws IllegalArgumentException 如果规则不存在
     */
    @Transactional(rollbackFor = Exception.class)
    public NewBaggagePricingRule updateRule(Long id, NewBaggagePricingRule updatedRule) {
        // 1. 检查规则是否存在
        NewBaggagePricingRule existingRule = ruleMapper.selectById(id);
        if (existingRule == null) {
            throw new IllegalArgumentException("规则不存在: " + id);
        }

        // 2. 更新主表字段
        updatedRule.setId(id);
        ruleMapper.updateById(updatedRule);

        // 3. 删除旧的限制信息
        limitMapper.deleteByRuleId(id);

        // 4. 插入新的限制信息
        if (updatedRule.getLimits() != null && !updatedRule.getLimits().isEmpty()) {
            for (BaggageLimit limit : updatedRule.getLimits()) {
                limit.setRuleId(id); // 设置外键
                limit.setId(null);   // 清除 ID,让数据库自动生成
                limitMapper.insert(limit);
            }
        }

        // 5. 重新查询完整数据并返回
        return getRuleById(id);
    }

    /**
     * 删除规则 (级联删除关联的限制信息)
     *
     * @param id 规则 ID
     * @return 是否删除成功
     * @throws IllegalArgumentException 如果规则不存在
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteRule(Long id) {
        // 检查规则是否存在
        NewBaggagePricingRule rule = ruleMapper.selectById(id);
        if (rule == null) {
            throw new IllegalArgumentException("规则不存在: " + id);
        }

        // 删除主表 (外键配置了 ON DELETE CASCADE,会自动删除关联的限制)
        int rows = ruleMapper.deleteById(id);

        return rows > 0;
    }

    /**
     * 根据航线和舱位查询规则
     *
     * @param route 航线
     * @param cabinClass 舱位
     * @return 匹配的规则列表
     */
    public List<NewBaggagePricingRule> getRulesByRouteAndCabin(String route, String cabinClass) {
        List<NewBaggagePricingRule> rules = ruleMapper.selectByRouteAndCabin(route, cabinClass);

        // 为每条规则加载关联的限制信息
        rules.forEach(rule -> {
            List<BaggageLimit> limits = limitMapper.selectByRuleId(rule.getId());
            rule.setLimits(limits);
        });

        return rules;
    }

    /**
     * 查询指定日期有效的规则
     *
     * @param date 查询日期
     * @return 有效规则列表
     */
    public List<NewBaggagePricingRule> getEffectiveRules(LocalDate date) {
        List<NewBaggagePricingRule> rules = ruleMapper.selectEffectiveRules(date);

        // 为每条规则加载关联的限制信息
        rules.forEach(rule -> {
            List<BaggageLimit> limits = limitMapper.selectByRuleId(rule.getId());
            rule.setLimits(limits);
        });

        return rules;
    }

    /**
     * 查询当前有效的规则
     *
     * @return 当前有效规则列表
     */
    public List<NewBaggagePricingRule> getCurrentEffectiveRules() {
        return getEffectiveRules(LocalDate.now());
    }
}
