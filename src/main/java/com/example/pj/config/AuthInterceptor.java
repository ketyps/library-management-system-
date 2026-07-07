package com.example.pj.config;

import com.example.pj.common.AuthContext;
import com.example.pj.common.SessionManager;
import com.example.pj.entity.SysUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 会话验证拦截器 — 检查 Token Header，将用户信息注入 AuthContext
 */
public class AuthInterceptor implements HandlerInterceptor {

    /** 无需登录即可访问的路径前缀 */
    private static final String[] PUBLIC_PATHS = {
            "/api/auth/",
            "/login.html",
            "/css/",
            "/js/",
            "/favicon.ico"
    };

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 放行公开路径
        String path = request.getRequestURI();
        for (String pp : PUBLIC_PATHS) {
            if (path.startsWith(pp)) {
                return true;
            }
        }

        // 放行静态资源
        if (path.endsWith(".html") || path.endsWith(".css") || path.endsWith(".js")
                || path.endsWith(".png") || path.endsWith(".jpg") || path.endsWith(".ico")
                || path.endsWith(".svg")) {
            return true;
        }

        // 检查 token
        String token = request.getHeader("Authorization");
        if (token == null || token.isEmpty()) {
            response.setContentType("application/json;charset=utf-8");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"code\":401,\"message\":\"未登录，请先登录\",\"data\":null}");
            return false;
        }

        SessionManager.Session session = SessionManager.getSession(token);
        if (session == null) {
            response.setContentType("application/json;charset=utf-8");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"code\":401,\"message\":\"会话已过期，请重新登录\",\"data\":null}");
            return false;
        }

        SysUser user = session.getUser();
        if (!user.isActive()) {
            response.setContentType("application/json;charset=utf-8");
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.getWriter().write("{\"code\":403,\"message\":\"账户已被禁用\",\"data\":null}");
            return false;
        }

        AuthContext.setUser(user);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        AuthContext.clear();
    }
}
