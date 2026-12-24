package com.docket.docket.plan.dtos;

import com.docket.docket.plan.enums.PlanLimit;

public record LimitDto(PlanLimit name, Integer max, long used) {
}
