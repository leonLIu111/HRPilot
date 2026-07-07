package com.miaopin.modules.candidate.controller;

import com.miaopin.common.api.BatchIdsReq;
import com.miaopin.common.api.PageR;
import com.miaopin.common.api.R;
import com.miaopin.modules.candidate.dto.CandidateCreateRequest;
import com.miaopin.modules.candidate.dto.CandidateDetailResponse;
import com.miaopin.modules.candidate.dto.CandidateQueryRequest;
import com.miaopin.modules.candidate.dto.CandidateResponse;
import com.miaopin.modules.candidate.dto.CandidateStatusUpdateRequest;
import com.miaopin.modules.candidate.dto.CandidateUpdateRequest;
import com.miaopin.modules.candidate.dto.StartEvaluationResp;
import com.miaopin.modules.candidate.service.CandidateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Candidate 基础 API（Phase 2C）。前缀 /api/v1/candidates */
@Tag(name = "Candidate", description = "候选人管理")
@RestController
@RequestMapping("/api/v1/candidates")
@RequiredArgsConstructor
public class CandidateController {

    private final CandidateService candidateService;

    @Operation(summary = "分页查询候选人")
    @GetMapping
    public R<PageR<CandidateResponse>> list(@Valid @ModelAttribute CandidateQueryRequest query) {
        return R.ok(candidateService.list(query));
    }

    @Operation(summary = "候选人详情")
    @GetMapping("/{id}")
    public R<CandidateDetailResponse> getDetail(@PathVariable Long id) {
        return R.ok(candidateService.getDetail(id));
    }

    @Operation(summary = "创建候选人")
    @PostMapping
    public R<CandidateDetailResponse> create(@Valid @RequestBody CandidateCreateRequest request) {
        return R.ok("created", candidateService.create(request));
    }

    @Operation(summary = "更新候选人")
    @PutMapping("/{id}")
    public R<CandidateDetailResponse> update(@PathVariable Long id,
                                             @Valid @RequestBody CandidateUpdateRequest request) {
        return R.ok("updated", candidateService.update(id, request));
    }

    @Operation(summary = "修改候选人面试主状态")
    @PatchMapping("/{id}/status")
    public R<Void> updateStatus(@PathVariable Long id,
                                @Valid @RequestBody CandidateStatusUpdateRequest request) {
        candidateService.updateStatus(id, request);
        return R.ok("status updated", null);
    }

    @Operation(summary = "软删单条候选人")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        candidateService.delete(id);
        return R.ok("deleted", null);
    }

    @Operation(summary = "批量软删候选人")
    @DeleteMapping("/batch")
    public R<Integer> batchDelete(@Valid @RequestBody BatchIdsReq request) {
        return R.ok("batch deleted", candidateService.batchDelete(request));
    }

    @Operation(summary = "触发 Mock AI 评估（不返回完整报告，Phase 8 补详情）")
    @PostMapping("/{id}/evaluation")
    public R<StartEvaluationResp> startEvaluation(@PathVariable Long id) {
        return R.ok("evaluation started", candidateService.startEvaluation(id));
    }
}
