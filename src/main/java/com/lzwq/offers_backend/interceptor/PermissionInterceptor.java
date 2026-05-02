package com.lzwq.offers_backend.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lzwq.offers_backend.annotation.RequiresRoles;
import com.lzwq.offers_backend.common.JwtUtils;
import com.lzwq.offers_backend.common.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.Method;

@Component
public class PermissionInterceptor implements HandlerInterceptor {
    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod()) || !(handler instanceof HandlerMethod)) {
            return true;
        }

        if (isPublicReadRequest(request)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;
        String token = resolveBearerToken(request);
        if (token == null || !jwtUtils.validateToken(token)) {
            sendErrorResponse(response, HttpServletResponse.SC_UNAUTHORIZED, "未登录或登录已过期");
            return false;
        }

        Method method = handlerMethod.getMethod();
        if (!method.isAnnotationPresent(RequiresRoles.class)) {
            return true;
        }

        String userRole = jwtUtils.getRoleFromToken(token);
        for (String role : method.getAnnotation(RequiresRoles.class).value()) {
            if (role.equals(userRole)) {
                return true;
            }
        }

        sendErrorResponse(response, HttpServletResponse.SC_FORBIDDEN, "权限不足");
        return false;
    }

    private String resolveBearerToken(HttpServletRequest request) {
        String authorization = request.getHeader("Authorization");
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return null;
        }
        return authorization.substring(7);
    }

    private void sendErrorResponse(HttpServletResponse response, int status, String message) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(status);
        PrintWriter writer = response.getWriter();
        writer.write(objectMapper.writeValueAsString(Result.error(status, message)));
        writer.flush();
        writer.close();
    }

    private boolean isPublicReadRequest(HttpServletRequest request) {
        if (!"GET".equalsIgnoreCase(request.getMethod())) {
            return false;
        }
        String uri = request.getRequestURI();
        return uri.startsWith("/api/questions")
                || uri.startsWith("/api/categories")
                || uri.startsWith("/api/answers")
                || uri.startsWith("/api/statistics")
                || uri.equals("/api/wechat/login");
    }
}
