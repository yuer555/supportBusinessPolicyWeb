package com.baggage.pricing;

import com.baggage.pricing.entity.BaggagePricingRule;
import com.baggage.pricing.entity.SpecialItemFee;
import com.baggage.pricing.entity.RoutePricing;
import com.baggage.pricing.repository.*;
import com.baggage.pricing.service.impl.BaggagePricingServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@SpringBootTest
public class BaggagePricingServiceTest {

    @Mock
    private BaggagePricingRuleRepository ruleRepository;

    @Mock
    private WeightRangePriceRepository weightRangeRepository;

    @Mock
    private SizeRangePriceRepository sizeRangeRepository;

    @Mock
    private SpecialItemFeeRepository specialItemFeeRepository;

    @Mock
    private RoutePricingRepository routePricingRepository;

    @Mock
    private BaggagePriceRecordRepository priceRecordRepository;

    @InjectMocks
    private BaggagePricingServiceImpl baggagePricingService;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testCalculatePriceByWeight() {
        // 准备测试数据
        BaggagePricingRule rule = new BaggagePricingRule();
        rule.setId(1L);
        rule.setRuleName("重量计费规则");
        rule.setRuleType("WEIGHT");
        rule.setBasePrice(new BigDecimal("10.00"));
        rule.setUnitPrice(new BigDecimal("5.00"));

        // Mock仓库方法
        when(ruleRepository.findByRuleTypeAndIsActive("WEIGHT", 1))
                .thenReturn(Arrays.asList(rule));

        // 执行测试
        BigDecimal price = baggagePricingService.calculatePrice(
                new BigDecimal("3.0"), // 3kg
                null, null, null, // 不使用尺寸
                null, // 无特殊物品
                null, null // 无路线信息
        );

        // 验证结果 (基础价格10 + 单价5 * 重量3 = 25)
        assertEquals(new BigDecimal("25.00"), price);
    }

    @Test
    public void testCalculatePriceWithSpecialItem() {
        // 准备测试数据
        BaggagePricingRule rule = new BaggagePricingRule();
        rule.setId(1L);
        rule.setRuleName("重量计费规则");
        rule.setRuleType("WEIGHT");
        rule.setBasePrice(new BigDecimal("10.00"));
        rule.setUnitPrice(new BigDecimal("5.00"));

        SpecialItemFee specialFee = new SpecialItemFee();
        specialFee.setId(1L);
        specialFee.setItemType("FRAGILE");
        specialFee.setAdditionalFee(new BigDecimal("15.00"));

        // Mock仓库方法
        when(ruleRepository.findByRuleTypeAndIsActive("WEIGHT", 1))
                .thenReturn(Arrays.asList(rule));
        when(specialItemFeeRepository.findByItemTypeAndIsActive("FRAGILE", 1))
                .thenReturn(specialFee);

        // 执行测试
        BigDecimal price = baggagePricingService.calculatePrice(
                new BigDecimal("2.0"), // 2kg
                null, null, null,
                "FRAGILE", // 易碎品
                null, null
        );

        // 验证结果 (基础价格10 + 单价5 * 重量2 + 易碎品附加费15 = 35)
        assertEquals(new BigDecimal("35.00"), price);
    }

    @Test
    public void testGetAllActiveRules() {
        // 准备测试数据
        BaggagePricingRule rule1 = new BaggagePricingRule();
        rule1.setId(1L);
        rule1.setRuleName("规则1");

        BaggagePricingRule rule2 = new BaggagePricingRule();
        rule2.setId(2L);
        rule2.setRuleName("规则2");

        // Mock仓库方法
        when(ruleRepository.findByIsActiveOrderByCreatedAtDesc(1))
                .thenReturn(Arrays.asList(rule1, rule2));

        // 执行测试
        List<BaggagePricingRule> rules = baggagePricingService.getAllActiveRules();

        // 验证结果
        assertEquals(2, rules.size());
        assertEquals("规则1", rules.get(0).getRuleName());
        assertEquals("规则2", rules.get(1).getRuleName());
    }

    @Test
    public void testCreateRule() {
        // 准备测试数据
        BaggagePricingRule rule = new BaggagePricingRule();
        rule.setRuleName("新规则");
        rule.setRuleType("WEIGHT");
        rule.setBasePrice(new BigDecimal("10.00"));
        rule.setUnitPrice(new BigDecimal("5.00"));

        BaggagePricingRule savedRule = new BaggagePricingRule();
        savedRule.setId(1L);
        savedRule.setRuleName("新规则");
        savedRule.setRuleType("WEIGHT");
        savedRule.setBasePrice(new BigDecimal("10.00"));
        savedRule.setUnitPrice(new BigDecimal("5.00"));

        // Mock仓库方法 - MyBatis-Plus使用insert方法
        when(ruleRepository.insert(any(BaggagePricingRule.class))).thenAnswer(invocation -> {
            BaggagePricingRule r = invocation.getArgument(0);
            r.setId(1L);
            return 1;
        });

        // 执行测试
        BaggagePricingRule result = baggagePricingService.createRule(rule);

        // 验证结果
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("新规则", result.getRuleName());
    }
}