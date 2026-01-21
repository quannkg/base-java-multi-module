package com.example.baseadmin.controller;

import com.example.baseadmin.service.NotificationPublisherService;
import com.example.basemodel.constants.PermissionCodes;
import com.example.basemodel.dto.common.ApiResponse;
import com.example.basesecurity.annotation.RequirePermission;
import com.example.basesecurity.context.TraceIdHolder;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ws/notify")
@Tag(name = "WebSocket Notifications")
@PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
@RequirePermission(PermissionCodes.ADMIN_MENU_MANAGE)
public class NotificationController {

    private final NotificationPublisherService notificationPublisherService;

    public NotificationController(NotificationPublisherService notificationPublisherService) {
        this.notificationPublisherService = notificationPublisherService;
    }

    @PostMapping("/user/{userId}")
    public ApiResponse<Void> notifyUser(@PathVariable("userId") Long userId,
                                        @Valid @RequestBody NotifyRequest request) {
        notificationPublisherService.sendToUser(userId, request.title(), request.message());
        return ApiResponse.success(TraceIdHolder.getTraceId());
    }

    public record NotifyRequest(@NotBlank String title, @NotBlank String message) {
    }
}

