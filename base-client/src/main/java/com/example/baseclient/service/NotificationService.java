package com.example.baseclient.service;

import com.example.basemodel.domain.entity.Notification;
import com.example.basemodel.domain.entity.User;
import com.example.basemodel.dto.common.PageResponse;
import com.example.basemodel.dto.notification.NotificationResponse;
import com.example.basemodel.exception.BusinessException;
import com.example.basemodel.exception.ErrorCode;
import com.example.basemodel.exception.NotFoundException;
import com.example.basemodel.repository.NotificationRepository;
import com.example.basemodel.repository.UserRepository;
import com.example.basemodel.service.BaseService;
import com.example.basesecurity.context.UserPrincipal;
import com.example.basesecurity.util.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class NotificationService extends BaseService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationService(NotificationRepository notificationRepository,
                               UserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    public PageResponse<NotificationResponse> currentUserNotifications(Integer page, Integer size) {
        User user = loadCurrentUser();
        Pageable pageable = buildPageable(page, size, null, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Notification> notifications = notificationRepository.findByUserIdOrderByCreatedAtDesc(user.getId(), pageable);
        return PageResponse.<NotificationResponse>builder()
            .items(notifications.map(this::toResponse).getContent())
            .page(pageable.getPageNumber())
            .size(pageable.getPageSize())
            .totalElements(notifications.getTotalElements())
            .totalPages(notifications.getTotalPages())
            .build();
    }

    private NotificationResponse toResponse(Notification notification) {
        return NotificationResponse.builder()
            .id(notification.getId())
            .title(notification.getTitle())
            .content(notification.getContent())
            .status(notification.getStatus())
            .createdAt(notification.getCreatedAt())
            .deliveredAt(notification.getDeliveredAt())
            .build();
    }

    private User loadCurrentUser() {
        UserPrincipal current = SecurityUtils.getCurrentUser();
        if (current == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "Unauthenticated");
        }
        return userRepository.findById(current.getUserId())
            .orElseThrow(() -> new NotFoundException("User not found"));
    }
}
