package com.miaopin.common.api;

import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

/**
 * 分页响应信封。
 * 与 PLAN_v1.1 §9.9 对齐：{ list, total, page, pageSize }。
 * 附带 getPageNum/getPages 便捷方法兼容前端可选字段。
 */
public record PageR<T>(List<T> list, long total, int page, int pageSize) {

    public static <T> PageR<T> of(List<T> list, long total, int page, int pageSize) {
        return new PageR<>(list, total, page, pageSize);
    }

    public static <T> PageR<T> empty(int page, int pageSize) {
        return new PageR<>(List.of(), 0L, page, pageSize);
    }

    /**
     * Spring Data Page 0-based → 1-based 对齐前端。
     */
    public static <S, T> PageR<T> from(Page<S> page, Function<S, T> mapper) {
        List<T> list = page.getContent().stream().map(mapper).toList();
        return new PageR<>(list, page.getTotalElements(), page.getNumber() + 1, page.getSize());
    }

    public int getPages() {
        if (pageSize <= 0) return 0;
        return (int) Math.ceil(total / (double) pageSize);
    }

    public int getPageNum() {
        return page;
    }
}