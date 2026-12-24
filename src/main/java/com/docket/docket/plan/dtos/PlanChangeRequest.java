package com.docket.docket.plan.dtos;

import com.docket.docket.plan.enums.Plan;

import jakarta.validation.constraints.NotNull;

public record PlanChangeRequest(@NotNull Plan plan) {
}
