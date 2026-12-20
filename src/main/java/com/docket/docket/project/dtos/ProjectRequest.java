package com.docket.docket.project.dtos;

import java.util.Locale;

import com.docket.docket.project.services.ProjectKeys;
import com.docket.docket.project.services.Slugs;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ProjectRequest(
    @NotBlank @Size(max = 255) @Pattern(regexp = "\\P{Cntrl}*") String name,
    @Size(max = Slugs.MAX_LENGTH) @Pattern(regexp = Slugs.FORMAT) String slug,
    @Pattern(regexp = ProjectKeys.INPUT_FORMAT, message = "must be 2 to 10 letters or digits and start with a letter")
    String key
) {

    public String normalizedKey() {
        return key == null ? null : key.toUpperCase(Locale.ROOT);
    }
}
