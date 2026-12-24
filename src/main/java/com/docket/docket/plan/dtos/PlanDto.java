package com.docket.docket.plan.dtos;

import java.time.Instant;
import java.util.List;

import com.docket.docket.plan.enums.Plan;

public record PlanDto(Plan plan, List<LimitDto> limits, Instant graceEndsAt, boolean readOnly) {
}
