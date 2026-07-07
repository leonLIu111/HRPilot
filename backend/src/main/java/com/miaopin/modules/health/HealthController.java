package com.miaopin.modules.health;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 应用级健康检查。
 * 与 /actuator/health（组件级）并存：
 *   - /actuator/health：DB / disk / 内存等组件状态，运维用；
 *   - /api/v1/health：业务级握手，前端 / Swagger 演示用，按用户提示词返回裸 JSON。
 */
@Tag(name = "Health", description = "应用级健康检查")
@RestController
@RequestMapping("/api/v1/health")
public class HealthController {

    @Value("${spring.application.name:miaopin-backend}")
    private String serviceName;

    @Value("${miaopin.version:0.1.0}")
    private String version;

    @Operation(summary = "应用级健康检查")
    @GetMapping
    public Map<String, String> health() {
        Map<String, String> body = new LinkedHashMap<>();
        body.put("status", "UP");
        body.put("service", serviceName);
        body.put("version", version);
        return body;
    }
}