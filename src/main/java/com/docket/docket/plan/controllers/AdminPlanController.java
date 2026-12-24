package com.docket.docket.plan.controllers;

import java.util.UUID;

import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.docket.docket.auth.annotations.AdminOnly;
import com.docket.docket.common.api.ApiResponse;
import com.docket.docket.plan.dtos.PlanChangeRequest;
import com.docket.docket.plan.dtos.PlanDto;
import com.docket.docket.plan.services.PlanService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@AdminOnly
@RestController
@RequestMapping("/admin/users/{userId}/plan")
@RequiredArgsConstructor
public class AdminPlanController {

    private final PlanService planService;

    @PatchMapping
    ApiResponse<PlanDto> change(@PathVariable UUID userId, @Valid @RequestBody PlanChangeRequest request) {
        return ApiResponse.ok(planService.change(userId, request.plan()));
    }
}
