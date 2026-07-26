package com.music.platform.common.utils;

import com.music.platform.common.exception.BusinessException;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

public class UserContext {

    private static final String USER_ID_ATTR = "currentUserId";
    private static final String USERNAME_ATTR = "currentUsername";
    private static final String ROLE_ATTR = "currentUserRole";

    public static Long getCurrentUserId() {
        Object userId = getAttribute(USER_ID_ATTR);
        if (userId == null) {
            throw new BusinessException(401, "Not logged in");
        }
        return (Long) userId;
    }

    public static String getCurrentUsername() {
        Object username = getAttribute(USERNAME_ATTR);
        return username != null ? (String) username : null;
    }

    public static Integer getCurrentUserRole() {
        Object role = getAttribute(ROLE_ATTR);
        return role != null ? (Integer) role : null;
    }

    public static void setCurrentUser(Long userId, String username, Integer role) {
        setAttribute(USER_ID_ATTR, userId);
        setAttribute(USERNAME_ATTR, username);
        setAttribute(ROLE_ATTR, role);
    }

    public static boolean isLoggedIn() {
        return getAttribute(USER_ID_ATTR) != null;
    }

    public static boolean isAdmin() {
        Integer role = getCurrentUserRole();
        return role != null && role == 1;
    }

    private static Object getAttribute(String name) {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) return null;
        return attrs.getRequest().getAttribute(name);
    }

    private static void setAttribute(String name, Object value) {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            attrs.getRequest().setAttribute(name, value);
        }
    }
}
