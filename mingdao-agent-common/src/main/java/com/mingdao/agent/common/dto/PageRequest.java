package com.mingdao.agent.common.dto;

/**
 * Paginated request parameters.
 */
public record PageRequest(
        int page,
        int size,
        String sort
) {
    public static PageRequest of(int page, int size) {
        return new PageRequest(page, size, null);
    }

    public static PageRequest defaults() {
        return new PageRequest(1, 20, null);
    }

    public int offset() {
        return (page - 1) * size;
    }
}
