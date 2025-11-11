package com.baggage.pricing;

import com.baggage.pricing.entity.BaggagePricingRule;
import com.baggage.pricing.service.BaggagePricingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Arrays;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class BaggagePricingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BaggagePricingService baggagePricingService;

    private BaggagePricingRule testRule;

    @BeforeEach
    public void setUp() {
        testRule = new BaggagePricingRule();
        testRule.setId(1L);
        testRule.setRuleName("测试规则");
        testRule.setRuleType("WEIGHT");
        testRule.setBasePrice(new BigDecimal("10.00"));
        testRule.setUnitPrice(new BigDecimal("5.00"));
        testRule.setIsActive(1);
    }

    @Test
    public void testCalculatePrice() throws Exception {
        // Mock服务方法
        when(baggagePricingService.calculatePrice(any(), any(), any(), any(), anyString(), anyString(), anyString()))
                .thenReturn(new BigDecimal("25.50"));

        // 执行测试
        mockMvc.perform(get("/api/baggage-pricing/calculate")
                .param("weight", "3.1")
                .param("length", "50")
                .param("width", "30")
                .param("height", "20")
                .param("specialItemType", "FRAGILE")
                .param("origin", "北京")
                .param("destination", "上海")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("25.50"));
    }

    @Test
    public void testGetAllActiveRules() throws Exception {
        // Mock服务方法
        when(baggagePricingService.getAllActiveRules()).thenReturn(Arrays.asList(testRule));

        // 执行测试
        mockMvc.perform(get("/api/baggage-pricing/rules")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].ruleName").value("测试规则"));
    }

    @Test
    public void testGetRuleById() throws Exception {
        // Mock服务方法
        when(baggagePricingService.getRuleById(1L)).thenReturn(testRule);

        // 执行测试
        mockMvc.perform(get("/api/baggage-pricing/rules/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.ruleName").value("测试规则"));
    }

    @Test
    public void testCreateRule() throws Exception {
        // Mock服务方法
        when(baggagePricingService.createRule(any(BaggagePricingRule.class))).thenReturn(testRule);

        // 执行测试
        String ruleJson = "{\"ruleName\":\"测试规则\",\"ruleType\":\"WEIGHT\",\"basePrice\":10.00,\"unitPrice\":5.00,\"isActive\":1}";

        mockMvc.perform(post("/api/baggage-pricing/rules")
                .content(ruleJson)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.ruleName").value("测试规则"));
    }
}