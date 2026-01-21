package com.example.baseclient.controller;

import com.example.baseclient.service.impl.UserProfileServiceImpl;
import com.example.basemodel.dto.common.ApiResponse;
import com.example.basemodel.dto.user.MeResponse;
import com.example.basesecurity.context.TraceIdHolder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/me")
@Tag(name = "Profile")
public class MeController {

    private final UserProfileServiceImpl userProfileService;

    public MeController(UserProfileServiceImpl userProfileService) {
        this.userProfileService = userProfileService;
    }

    @GetMapping
    @Operation(summary = "Get current user profile, permissions, menus")
    public ApiResponse<MeResponse> profile() {
        return ApiResponse.success(userProfileService.currentProfile(), TraceIdHolder.getTraceId());
    }
}
