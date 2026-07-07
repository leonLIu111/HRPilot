package com.miaopin.modules.health;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Phase 1 验证用：让 GlobalExceptionHandler 处理校验异常。
 * 后续业务模块上线后可整体移除。
 */
@Tag(name = "Health", description = "Phase 1 校验示例")
@Validated
@RestController
@RequestMapping("/api/v1/_demo/echo")
public class EchoController {

    @Operation(summary = "验证 query 参数校验 + 类型转换异常")
    @GetMapping
    public Map<String, Object> echo(@RequestParam @NotBlank String name,
                                    @RequestParam @Min(0) int age) {
        return Map.of("name", name, "age", age);
    }
}