package com.baggage.pricing.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baggage.pricing.entity.NewBaggagePricingRule;
import com.baggage.pricing.service.NewBaggagePricingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 行李计价规则 REST API 控制器
 * Feature: 002-baggage-pricing-refactor
 *
 * RESTful API 设计:
 * - GET    /api/baggage-pricing/rules       查询所有规则 (分页+筛选)
 * - GET    /api/baggage-pricing/rules/:id   查询单条规则
 * - POST   /api/baggage-pricing/rules       创建新规则
 * - PUT    /api/baggage-pricing/rules/:id   更新规则
 * - DELETE /api/baggage-pricing/rules/:id   删除规则
 */
@RestController
@RequestMapping("/api/baggage-pricing")
@Validated
@CrossOrigin(origins = "*") // 允许所有跨域请求 (生产环境建议配置具体域名)
public class NewBaggagePricingController {

    @Autowired
    private NewBaggagePricingService pricingService;

    /**
     * GET /api/baggage-pricing/rules
     * 查询所有规则 (支持分页和筛选)
     *
     * @param page 页码 (默认: 0)
     * @param size 每页大小 (默认: 20)
     * @param route 航线筛选 (可选)
     * @param cabinClass 舱位筛选 (可选)
     * @param currency 货币筛选 (可选)
     * @return 分页结果
     */
    @GetMapping("/rules")
    public ResponseEntity<Map<String, Object>> getAllRules(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) int size,
            @RequestParam(required = false) String route,
            @RequestParam(required = false) String cabinClass,
            @RequestParam(required = false) String currency
    ) {
        IPage<NewBaggagePricingRule> result = pricingService.getAllRules(
                page, size, route, cabinClass, currency
        );

        // 构建响应 (符合前端期望的格式)
        Map<String, Object> response = new HashMap<>();
        response.put("content", result.getRecords());

        Map<String, Object> pageInfo = new HashMap<>();
        pageInfo.put("size", result.getSize());
        pageInfo.put("number", result.getCurrent() - 1); // 转换为从 0 开始
        pageInfo.put("totalElements", result.getTotal());
        pageInfo.put("totalPages", result.getPages());
        response.put("page", pageInfo);

        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/baggage-pricing/rules/:id
     * 查询单条规则 (包含关联的限制信息)
     *
     * @param id 规则 ID
     * @return 规则对象
     */
    @GetMapping("/rules/{id}")
    public ResponseEntity<Object> getRuleById(@PathVariable Long id) {
        NewBaggagePricingRule rule = pricingService.getRuleById(id);

        if (rule == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(createErrorResponse("规则不存在: " + id));
        }

        return ResponseEntity.ok(rule);
    }

    /**
     * POST /api/baggage-pricing/rules
     * 创建新规则
     *
     * @param rule 规则对象 (包含 limits)
     * @return 创建后的规则对象 (201 Created)
     */
    @PostMapping("/rules")
    public ResponseEntity<Object> createRule(@Valid @RequestBody NewBaggagePricingRule rule) {
        try {
            NewBaggagePricingRule createdRule = pricingService.createRule(rule);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdRule);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse("创建规则失败: " + e.getMessage()));
        }
    }

    /**
     * PUT /api/baggage-pricing/rules/:id
     * 更新规则
     *
     * @param id 规则 ID
     * @param rule 更新后的规则对象
     * @return 更新后的规则对象
     */
    @PutMapping("/rules/{id}")
    public ResponseEntity<Object> updateRule(
            @PathVariable Long id,
            @Valid @RequestBody NewBaggagePricingRule rule
    ) {
        try {
            NewBaggagePricingRule updatedRule = pricingService.updateRule(id, rule);
            return ResponseEntity.ok(updatedRule);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse("更新规则失败: " + e.getMessage()));
        }
    }

    /**
     * DELETE /api/baggage-pricing/rules/:id
     * 删除规则 (级联删除关联的限制信息)
     *
     * @param id 规则 ID
     * @return 204 No Content
     */
    @DeleteMapping("/rules/{id}")
    public ResponseEntity<Object> deleteRule(@PathVariable Long id) {
        try {
            pricingService.deleteRule(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("删除规则失败: " + e.getMessage()));
        }
    }

    /**
     * 统一错误响应格式
     *
     * @param message 错误消息
     * @return 错误响应对象
     */
    private Map<String, Object> createErrorResponse(String message) {
        Map<String, Object> error = new HashMap<>();
        error.put("message", message);
        error.put("timestamp", LocalDateTime.now().toString());
        return error;
    }

    /**
     * 全局异常处理 (验证错误)
     */
    @ExceptionHandler(org.springframework.web.bind.MethodArgumentNotValidException.class)
    public ResponseEntity<Object> handleValidationException(
            org.springframework.web.bind.MethodArgumentNotValidException ex
    ) {
        Map<String, Object> error = new HashMap<>();
        error.put("message", "验证失败");
        error.put("timestamp", LocalDateTime.now().toString());

        java.util.List<Map<String, String>> errors = new java.util.ArrayList<>();
        ex.getBindingResult().getFieldErrors().forEach(fieldError -> {
            Map<String, String> fieldErrorMap = new HashMap<>();
            fieldErrorMap.put("field", fieldError.getField());
            fieldErrorMap.put("message", fieldError.getDefaultMessage());
            errors.add(fieldErrorMap);
        });

        error.put("errors", errors);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
}
