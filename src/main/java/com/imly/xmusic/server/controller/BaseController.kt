package com.imly.xmusic.server.controller

import com.imly.xmusic.server.common.enums.ErrorCode
import com.imly.xmusic.server.common.exception.BusinessException
import com.imly.xmusic.server.entity.CustomUser
import org.springframework.security.core.context.SecurityContextHolder

abstract class BaseController {

    protected fun getCurrentUserId(): Long? {
        return getCurrentUser()?.getId()
    }

    protected fun getCurrentUser(): CustomUser? {
        val authentication = SecurityContextHolder.getContext().authentication
        if (authentication == null || !authentication.isAuthenticated) {
            return null
        }
        return authentication.principal as? CustomUser
    }

    protected val requiredUserId: Long
        get() {
            return getCurrentUserId() ?: throw BusinessException(ErrorCode.USER_TOKEN_INVALID, "请先登录")
        }

    protected val requiredUser: CustomUser
        get() {
            return getCurrentUser() ?: throw BusinessException(ErrorCode.USER_TOKEN_INVALID, "请先登录")
        }
}
