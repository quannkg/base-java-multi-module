package com.example.basesecurity.aspect;

import com.example.basemodel.exception.BusinessException;
import com.example.basemodel.exception.ErrorCode;
import com.example.basesecurity.annotation.RequirePermission;
import com.example.basesecurity.util.SecurityUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class PermissionCheckAspect {

    @Before("@annotation(requirePermission)")
    public void checkMethod(JoinPoint joinPoint, RequirePermission requirePermission) {
        enforce(requirePermission.value());
    }

    @Before("@within(requirePermission)")
    public void checkClass(JoinPoint joinPoint, RequirePermission requirePermission) {
        enforce(requirePermission.value());
    }

    private void enforce(String permissionCode) {
        var user = SecurityUtils.getCurrentUser();
        if (user == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "Authentication required");
        }
        if (user.getRole() == com.example.basemodel.domain.enums.RoleType.SUPER_ADMIN) {
            return;
        }
        if (!user.getPermissions().contains(permissionCode)) {
            throw new BusinessException(ErrorCode.PERMISSION_DENIED, "Permission " + permissionCode + " is missing");
        }
    }
}
