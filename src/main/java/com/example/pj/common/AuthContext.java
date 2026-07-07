package com.example.pj.common;

import com.example.pj.entity.SysUser;

/**
 * 持有当前请求的用户信息（基于 ThreadLocal）
 */
public class AuthContext {

    private static final ThreadLocal<SysUser> CURRENT_USER = new ThreadLocal<>();

    public static void setUser(SysUser user) {
        CURRENT_USER.set(user);
    }

    public static SysUser getUser() {
        return CURRENT_USER.get();
    }

    public static Long getUserId() {
        SysUser u = CURRENT_USER.get();
        return u != null ? u.getId() : null;
    }

    public static boolean isLoggedIn() {
        return CURRENT_USER.get() != null;
    }

    public static boolean isAdmin() {
        SysUser u = CURRENT_USER.get();
        return u != null && u.isAdmin();
    }

    public static void clear() {
        CURRENT_USER.remove();
    }
}
