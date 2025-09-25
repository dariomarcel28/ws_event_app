package com.kyotourbandata.events_api.utils;

import com.kyotourbandata.events_api.security.JwtUser;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {
    private SecurityUtils() {
    }

    public static JwtUser getCurrentUser() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        return (a != null && a.getPrincipal() instanceof JwtUser ju) ? ju : null;
    }

    public static Long getCurrentUserId() {
        JwtUser jsonUser = getCurrentUser();
        return (jsonUser != null) ? jsonUser.id() : null;
    }
}
