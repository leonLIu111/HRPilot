package com.miaopin.modules.interview.controller;

import com.miaopin.common.api.PageR;
import com.miaopin.common.api.R;
import com.miaopin.modules.interview.dto.InterviewCreateRequest;
import com.miaopin.modules.interview.dto.InterviewOnboardingPatchRequest;
import com.miaopin.modules.interview.dto.InterviewQueryRequest;
import com.miaopin.modules.interview.dto.InterviewResponse;
import com.miaopin.modules.interview.dto.InterviewStatusPatchRequest;
import com.miaopin.modules.interview.dto.InterviewUpdateRequest;
import com.miaopin.modules.interview.service.InterviewService;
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

/**
 * 面试管理 API（Phase 9）。前缀 /api/v1/interviews
 */
@Tag(name = "Interview", description = "面试管理")
@RestController
@RequestMapping("/api/v1/interviews")
@RequiredArgsConstructor
public class InterviewController {

    private final InterviewService interviewService;

    @Operation(summary = "分页查询面试")
    @GetMapping
    public R<PageR<InterviewResponse>> list(@Valid @ModelAttribute InterviewQueryRequest query) {
        return R.ok(interviewService.list(query));
    }

    @Operation(summary = "面试详情")
    @GetMapping("/{id}")
    public R<InterviewResponse> getDetail(@PathVariable Long id) {
        return R.ok(interviewService.getDetail(id));
    }

    @Operation(summary = "创建面试")
    @PostMapping
    public R<InterviewResponse> create(@Valid @RequestBody InterviewCreateRequest request) {
        return R.ok("created", interviewService.create(request));
    }

    @Operation(summary = "更新面试")
    @PutMapping("/{id}")
    public R<InterviewResponse> update(@PathVariable Long id,
                                       @Valid @RequestBody InterviewUpdateRequest request) {
        return R.ok("updated", interviewService.update(id, request));
    }

    @Operation(summary = "修改面试状态")
    @PatchMapping("/{id}/status")
    public R<Void> updateStatus(@PathVariable Long id,
                                @Valid @RequestBody InterviewStatusPatchRequest request) {
        interviewService.updateStatus(id, request);
        return R.ok("status updated", null);
    }

    @Operation(summary = "修改入职状态")
    @PatchMapping("/{id}/onboarding")
    public R<Void> updateOnboarding(@PathVariable Long id,
                                    @Valid @RequestBody InterviewOnboardingPatchRequest request) {
        interviewService.updateOnboarding(id, request);
        return R.ok("onboarding updated", null);
    }

    @Operation(summary = "软删面试")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        interviewService.delete(id);
        return R.ok("deleted", null);
    }
}