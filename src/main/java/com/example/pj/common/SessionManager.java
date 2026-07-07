package com.example.pj.common;

import com.example.pj.entity.SysUser;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 简易内存会话管理器
 */
public class SessionManager {

    private static final Map<String, Session> SESSION_MAP = new ConcurrentHashMap<>();

    public static String createSession(SysUser user) {
        String token = UUID.randomUUID().toString();
        Session session = new Session(token, user);
        SESSION_MAP.put(token, session);
        return token;
    }

    public static Session getSession(String token) {
        return token != null ? SESSION_MAP.get(token) : null;
    }

    public static void removeSession(String token) {
        if (token != null) {
            SESSION_MAP.remove(token);
        }
    }

    public static class Session {
        private final String token;
        private final SysUser user;
        private final long createdAt;

        public Session(String token, SysUser user) {
            this.token = token;
            this.user = user;
            this.createdAt = System.currentTimeMillis();
        }

        public String getToken() { return token; }
        public SysUser getUser() { return user; }
        public long getCreatedAt() { return createdAt; }
    }
}
