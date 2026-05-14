package com.mingdao.agent.common.dto;

import java.util.List;

/**
 * Paginated response wrapper.
 */
public record PageResponse<T>(
        List<T> records,
        long total,
        int page,
        int size
) {
    public static <T> PageResponse<T> of(List<T> records, long total, int page, int size) {
        return new PageResponse<>(records, total, page, size);
    }
}
