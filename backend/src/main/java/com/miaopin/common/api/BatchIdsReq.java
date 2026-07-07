package com.miaopin.common.api;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/** 批量操作 id 请求（批量删除 / 批量移入人才池）。Phase 2B 通用 */
@Data
@Schema(description = "批量操作 id 请求")
public class BatchIdsReq {

    @Schema(description = "id 列表（非空）")
    @NotEmpty(message = "ids 不能为空")
    @NotNull(message = "ids 不能为 null")
    private List<Long> ids;
}
