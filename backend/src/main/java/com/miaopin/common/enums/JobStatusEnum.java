package com.miaopin.common.enums;

import com.miaopin.common.exception.BizException;
import com.miaopin.common.exception.ErrorCode;
import lombok.Getter;

/**
 * 岗位状态。PLAN §7.1
 */
@Getter
public enum JobStatusEnum {

    DRAFT("DRAFT", "草稿"),
    IN_PROGRESS("IN_PROGRESS", "进行中"),
    PAUSED("PAUSED", "暂停"),
    CLOSED("CLOSED", "已关闭"),
    FINISHED("FINISHED", "已完成");

    private final String code;
    private final String label;

    JobStatusEnum(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public static JobStatusEnum of(String code) {
        for (JobStatusEnum v : values()) {
            if (v.code.equals(code)) return v;
        }
        throw new BizException(ErrorCode.NOT_FOUND, "未知 JobStatus: " + code);
    }
}