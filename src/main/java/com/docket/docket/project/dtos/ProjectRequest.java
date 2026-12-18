package com.docket.docket.project.dtos;

import com.docket.docket.project.services.Slugs;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ProjectRequest(
    @NotBlank @Size(max = 255) @Pattern(regexp = "\\P{Cntrl}*") String name,
    @Size(max = Slugs.MAX_LENGTH) @Pattern(regexp = Slugs.FORMAT) String slug
) {
}
