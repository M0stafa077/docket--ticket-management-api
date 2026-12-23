package com.docket.docket.ticket.services;

import java.util.List;
import java.util.UUID;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import com.docket.docket.ticket.dtos.LabelDto;
import com.docket.docket.ticket.entities.Label;
import com.docket.docket.ticket.repositories.LabelRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ProjectLabels {

    public static final String CACHE_NAME = "project-labels";

    private static final Sort BY_NAME = Sort.by("name", "id");

    private final LabelRepository labels;

    @Cacheable(cacheNames = CACHE_NAME, key = "#projectId")
    public List<LabelDto> usableIn(UUID projectId) {
        return labels
            .findUsableIn(projectId, BY_NAME)
            .stream()
            .map(Label::toDto)
            .toList();
    }

    @CacheEvict(cacheNames = CACHE_NAME, key = "#projectId")
    public void evict(UUID projectId) {
    }
}
