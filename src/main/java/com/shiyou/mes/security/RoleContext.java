package com.shiyou.mes.security;

import com.shiyou.mes.util.JwtConstants;
import com.shiyou.mes.util.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;

public final class RoleContext {
    public static final String ROLE_ATTRIBUTE = "role";
    public static final String EMPLOYEE_ID_ATTRIBUTE = "employeeId";
    public static final String USERNAME_ATTRIBUTE = "username";
    public static final String EMP_NAME_ATTRIBUTE = "empName";

    private RoleContext() {
    }

    public static Claims parseClaims(HttpServletRequest request, JwtUtil jwtUtil) {
        String token = request.getHeader(JwtConstants.HEADER_NAME);
        if (token == null || token.isBlank()) {
            return null;
        }
        return jwtUtil.parseToken(token);
    }

    public static void setLoginInfo(HttpServletRequest request, Claims claims) {
        request.setAttribute(USERNAME_ATTRIBUTE, claims.getSubject());
        request.setAttribute(EMP_NAME_ATTRIBUTE, claims.get("empName"));
        Object employeeId = claims.get("employeeId");
        Object role = claims.get("role");
        request.setAttribute(EMPLOYEE_ID_ATTRIBUTE, toLong(employeeId));
        request.setAttribute(ROLE_ATTRIBUTE, toInteger(role));
    }

    public static Integer getRole(HttpServletRequest request) {
        Object role = request.getAttribute(ROLE_ATTRIBUTE);
        if (role instanceof Number number) {
            return number.intValue();
        }
        if (role != null) {
            return Integer.valueOf(String.valueOf(role));
        }
        return null;
    }

    public static Long getEmployeeId(HttpServletRequest request) {
        Object employeeId = request.getAttribute(EMPLOYEE_ID_ATTRIBUTE);
        if (employeeId instanceof Number number) {
            return number.longValue();
        }
        if (employeeId != null) {
            return Long.valueOf(String.valueOf(employeeId));
        }
        return null;
    }

    public static String getUsername(HttpServletRequest request) {
        Object username = request.getAttribute(USERNAME_ATTRIBUTE);
        return username == null ? null : String.valueOf(username);
    }

    public static String getEmpName(HttpServletRequest request) {
        Object empName = request.getAttribute(EMP_NAME_ATTRIBUTE);
        return empName == null ? null : String.valueOf(empName);
    }

    private static Integer toInteger(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        return value == null ? null : Integer.valueOf(String.valueOf(value));
    }

    private static Long toLong(Object value) {
        if (value instanceof Number number) {
            return number.longValue();
        }
        return value == null ? null : Long.valueOf(String.valueOf(value));
    }
}