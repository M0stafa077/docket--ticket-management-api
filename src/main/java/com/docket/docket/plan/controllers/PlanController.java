package com.docket.docket.plan.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.docket.docket.auth.annotations.CurrentUser;
import com.docket.docket.common.api.ApiResponse;
import com.docket.docket.plan.dtos.PlanDto;
import com.docket.docket.plan.services.PlanService;
import com.docket.docket.user.entities.User;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class PlanController {

    private final PlanService planService;

    @GetMapping("/me/plan")
    ApiResponse<PlanDto> mine(@CurrentUser User user) {
        return ApiResponse.ok(planService.ofUser(user.getId()));
    }
}
