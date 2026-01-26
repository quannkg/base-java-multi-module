package com.example.baseclient.controller;

import com.example.baseclient.service.NotificationService;
import com.example.basemodel.dto.common.ApiResponse;
import com.example.basemodel.dto.common.PageResponse;
import com.example.basemodel.dto.notification.NotificationResponse;
import com.example.basesecurity.context.TraceIdHolder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/notifications")
@Tag(name = "Notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    @Operation(summary = "List notifications for current user")
    public ApiResponse<PageResponse<NotificationResponse>> list(@RequestParam(defaultValue = "0") Integer page,
                                                                @RequestParam(defaultValue = "20") Integer size) {
        return ApiResponse.success(notificationService.currentUserNotifications(page, size),
            TraceIdHolder.getTraceId());
    }
}
