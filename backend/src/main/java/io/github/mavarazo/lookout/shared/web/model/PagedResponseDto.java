package io.github.mavarazo.lookout.shared.web.model;

import lombok.Builder;

import java.util.List;

@Builder
public record PagedResponseDto<T>(
        List<T> items, int page, int size, int totalPages, long totalElements, boolean hasNext, boolean isLast) {

    public PagedResponseDto {
        hasNext = page < totalPages;
        isLast = page >= totalPages;
    }
}
