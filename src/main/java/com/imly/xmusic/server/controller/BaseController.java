package com.imly.xmusic.server.controller;

import com.imly.xmusic.server.common.exception.BusinessException;
import com.imly.xmusic.server.common.enums.ErrorCode;
import com.imly.xmusic.server.entity.CustomUser;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public abstract class BaseController {

    /**
     * 获取当前用户ID（可能为 null）
     */
    protected Long getCurrentUserId() {
        CustomUser user = getCurrentUser();
        return user != null ? user.getId() : null;
    }

    /**
     * 获取当前用户（可能为 null）
     */
    protected CustomUser getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }

        Object principal = authentication.getPrincipal();
        if (principal instanceof CustomUser) {
            return (CustomUser) principal;
        }

        return null;
    }

    /**
     * 获取当前用户ID（必须登录）
     */
    protected Long getRequiredUserId() {
        Long userId = getCurrentUserId();
        if (userId == null) {
            throw new BusinessException(ErrorCode.USER_TOKEN_INVALID, "请先登录");
        }
        return userId;
    }

    /**
     * 获取当前用户（必须登录）
     */
    protected CustomUser getRequiredUser() {
        CustomUser user = getCurrentUser();
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_TOKEN_INVALID, "请先登录");
        }
        return user;
    }
}