package com.miaopin.modules.demo;

import com.miaopin.common.api.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

@Tag(name = "Demo", description = "Phase 0 占位端点，验证骨架可启动")
@RestController
@RequestMapping("/api/v1/demo")
public class DemoController {

    @Operation(summary = "占位健康检查（Phase 1 替换为完整 health）")
    @GetMapping("/health")
    public R<Map<String, Object>> health() {
        return R.ok("ok", Map.of(
                "status", "UP",
                "phase", "0-skeleton",
                "timestamp", Instant.now().toString()
        ));
    }
}
