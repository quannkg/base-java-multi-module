package com.example.baseclient.controller;

import com.example.baseclient.service.impl.UserProfileServiceImpl;
import com.example.basemodel.dto.common.ApiResponse;
import com.example.basemodel.dto.user.MeResponse;
import com.example.basemodel.dto.user.UserProfileDto;
import com.example.basemodel.dto.user.UserProfileUpdateRequest;
import com.example.basesecurity.context.TraceIdHolder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PutMapping;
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

    @PutMapping
    @Operation(summary = "Update current user profile")
    public ApiResponse<UserProfileDto> updateProfile(@Valid @RequestBody UserProfileUpdateRequest request) {
        return ApiResponse.success(userProfileService.updateProfile(request), TraceIdHolder.getTraceId());
    }
}
