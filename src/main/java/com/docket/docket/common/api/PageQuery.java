package com.docket.docket.common.api;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record PageQuery(@Min(0) Integer page, @Min(1) @Max(100) Integer size) {

    private static final int DEFAULT_SIZE = 20;

    public Pageable toPageable(Sort sort) {
        return PageRequest.of(
            page == null ? 0 : page,
            size == null ? DEFAULT_SIZE : size,
            sort.and(Sort.by("id"))
        );
    }
}
