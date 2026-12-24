package com.docket.docket.tenant.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record TenantRequest(
    @NotBlank @Size(max = 255) @Pattern(regexp = "\\P{Cntrl}*") String name
) {
}
