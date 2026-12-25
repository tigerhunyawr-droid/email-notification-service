package com.taimoor.notify.dto;

import java.util.List;

/** Generic paginated list, matching the Day 2 Secure REST API shape. */
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last) {
}
