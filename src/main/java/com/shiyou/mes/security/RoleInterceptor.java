package com.shiyou.mes.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shiyou.mes.common.ResultCode;
import com.shiyou.mes.common.ResultData;
import com.shiyou.mes.util.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;

@Component
public class RoleInterceptor implements HandlerInterceptor {
    private final ObjectMapper objectMapper;
    private final JwtUtil jwtUtil;

    public RoleInterceptor(ObjectMapper objectMapper, JwtUtil jwtUtil) {
        this.objectMapper = objectMapper;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        RequireRole requireRole = handlerMethod.getMethodAnnotation(RequireRole.class);
        if (requireRole == null) {
            requireRole = handlerMethod.getBeanType().getAnnotation(RequireRole.class);
        }
        if (requireRole == null) {
            return true;
        }

        Claims claims;
        try {
            claims = RoleContext.parseClaims(request, jwtUtil);
        } catch (Exception e) {
            writeError(response, HttpServletResponse.SC_UNAUTHORIZED, ResultCode.TOKEN_ERROR);
            return false;
        }
        if (claims == null) {
            writeError(response, HttpServletResponse.SC_UNAUTHORIZED, ResultCode.UNAUTHORIZED);
            return false;
        }
        RoleContext.setLoginInfo(request, claims);

        Integer role = RoleContext.getRole(request);
        boolean allowed = role != null && Arrays.stream(requireRole.value()).anyMatch(item -> item == role);
        if (allowed) {
            return true;
        }

        writeError(response, HttpServletResponse.SC_FORBIDDEN, ResultCode.FORBIDDEN);
        return false;
    }

    private void writeError(HttpServletResponse response, int status, ResultCode resultCode) throws Exception {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(ResultData.fail(resultCode)));
    }
}