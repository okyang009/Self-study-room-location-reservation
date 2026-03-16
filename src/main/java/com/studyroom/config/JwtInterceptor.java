package com.studyroom.config;

import com.studyroom.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
        // 放行OPTIONS请求
        if ("OPTIONS".equals(request.getMethod())) {
            return true;
        }

        // 获取请求头中的token
        String token = request.getHeader("Authorization");
        if (!StringUtils.hasText(token)) {
            response.setStatus(401);
            response.getWriter().write("请先登录");
            return false;
        }

        // 解析token
        Claims claims = JwtUtils.getClaimsByToken(token);
        if (claims == null) {
            response.setStatus(401);
            response.getWriter().write("无效的token");
            return false;
        }

        // 检查token是否过期
        if (JwtUtils.isTokenExpired(claims)) {
            response.setStatus(401);
            response.getWriter().write("token已过期，请重新登录");
            return false;
        }

        // 将用户信息存入request
        Object userIdObj = claims.get("userId");
        Long userId = Long.valueOf(userIdObj.toString());
        request.setAttribute("userId", userId);
        request.setAttribute("username", claims.get("username"));
        request.setAttribute("role", claims.get("role"));

        return true;
    }
} 