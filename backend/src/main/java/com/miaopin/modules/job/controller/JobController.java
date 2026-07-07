package com.miaopin.modules.job.controller;

import com.miaopin.common.api.BatchIdsReq;
import com.miaopin.common.api.PageR;
import com.miaopin.common.api.R;
import com.miaopin.modules.job.dto.JobCreateRequest;
import com.miaopin.modules.job.dto.JobDetailResponse;
import com.miaopin.modules.job.dto.JobQueryRequest;
import com.miaopin.modules.job.dto.JobResponse;
import com.miaopin.modules.job.dto.JobStatusUpdateRequest;
import com.miaopin.modules.job.dto.JobUpdateRequest;
import com.miaopin.modules.job.service.JobService;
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

/** Job 基础 API（Phase 2B）。前缀 /api/v1/jobs */
@Tag(name = "Job", description = "岗位管理")
@RestController
@RequestMapping("/api/v1/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;

    @Operation(summary = "分页查询岗位")
    @GetMapping
    public R<PageR<JobResponse>> list(@Valid @ModelAttribute JobQueryRequest query) {
        return R.ok(jobService.list(query));
    }

    @Operation(summary = "岗位详情（含 AI 标签）")
    @GetMapping("/{id}")
    public R<JobDetailResponse> getDetail(@PathVariable Long id) {
        return R.ok(jobService.getDetail(id));
    }

    @Operation(summary = "创建岗位")
    @PostMapping
    public R<JobDetailResponse> create(@Valid @RequestBody JobCreateRequest request) {
        return R.ok("created", jobService.create(request));
    }

    @Operation(summary = "更新岗位")
    @PutMapping("/{id}")
    public R<JobDetailResponse> update(@PathVariable Long id,
                                       @Valid @RequestBody JobUpdateRequest request) {
        return R.ok("updated", jobService.update(id, request));
    }

    @Operation(summary = "修改岗位状态")
    @PatchMapping("/{id}/status")
    public R<Void> updateStatus(@PathVariable Long id,
                                @Valid @RequestBody JobStatusUpdateRequest request) {
        jobService.updateStatus(id, request);
        return R.ok("status updated", null);
    }

    @Operation(summary = "软删单个岗位")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        jobService.delete(id);
        return R.ok("deleted", null);
    }

    @Operation(summary = "批量软删岗位")
    @DeleteMapping("/batch")
    public R<Integer> batchDelete(@Valid @RequestBody BatchIdsReq request) {
        return R.ok("batch deleted", jobService.batchDelete(request));
    }
}
