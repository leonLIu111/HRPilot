package com.miaopin.modules.talent_pool.controller;

import com.miaopin.common.api.PageR;
import com.miaopin.common.api.R;
import com.miaopin.modules.talent_pool.dto.TalentPoolQueryRequest;
import com.miaopin.modules.talent_pool.dto.TalentPoolResponse;
import com.miaopin.modules.talent_pool.service.TalentPoolService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 人才池 API（Phase 9）。前缀 /api/v1/talent-pool
 */
@Tag(name = "Talent Pool", description = "人才池管理")
@RestController
@RequestMapping("/api/v1/talent-pool")
@RequiredArgsConstructor
public class TalentPoolController {

    private final TalentPoolService talentPoolService;

    @Operation(summary = "分页查询人才池")
    @GetMapping
    public R<PageR<TalentPoolResponse>> list(@Valid @ModelAttribute TalentPoolQueryRequest query) {
        return R.ok(talentPoolService.list(query));
    }

    @Operation(summary = "人才池单条详情")
    @GetMapping("/{id}")
    public R<TalentPoolResponse> getDetail(@PathVariable Long id) {
        return R.ok(talentPoolService.getDetail(id));
    }

    @Operation(summary = "从候选人移入人才池")
    @PostMapping("/from-candidate/{candidateId}")
    public R<TalentPoolResponse> addFromCandidate(@PathVariable Long candidateId,
                                                   @RequestBody(required = false) Map<String, Object> body) {
        String remark = body != null && body.get("remark") instanceof String s ? s : null;
        return R.ok("added", talentPoolService.addFromCandidate(candidateId, remark));
    }

    @Operation(summary = "移出人才池（软删）")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        talentPoolService.delete(id);
        return R.ok("removed", null);
    }
}