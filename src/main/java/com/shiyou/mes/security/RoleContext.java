package com.shiyou.mes.security;

import com.shiyou.mes.util.JwtConstants;
import com.shiyou.mes.util.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;

public final class RoleContext {
    public static final String ROLE_ATTRIBUTE = "role";
    public static final String EMPLOYEE_ID_ATTRIBUTE = "employeeId";
    public static final String EMP_NO_ATTRIBUTE = "empNo";
    public static final String EMP_NAME_ATTRIBUTE = "empName";

    private RoleContext() {}

    public static Claims parseClaims(HttpServletRequest request, JwtUtil jwtUtil) {
        String token = request.getHeader(JwtConstants.HEADER_NAME);
        if (token == null || token.isBlank()) return null;
        return jwtUtil.parseToken(token);
    }

    public static void setLoginInfo(HttpServletRequest request, Claims claims) {
        Object empNo = claims.get("empNo");
        request.setAttribute(EMP_NO_ATTRIBUTE, empNo == null ? claims.getSubject() : empNo);
        request.setAttribute(EMP_NAME_ATTRIBUTE, claims.get("empName"));
        request.setAttribute(EMPLOYEE_ID_ATTRIBUTE, toLong(claims.get("employeeId")));
        request.setAttribute(ROLE_ATTRIBUTE, toInteger(claims.get("role")));
    }

    public static Integer getRole(HttpServletRequest request) { return toInteger(request.getAttribute(ROLE_ATTRIBUTE)); }
    public static Long getEmployeeId(HttpServletRequest request) { return toLong(request.getAttribute(EMPLOYEE_ID_ATTRIBUTE)); }
    public static String getEmpNo(HttpServletRequest request) { Object empNo = request.getAttribute(EMP_NO_ATTRIBUTE); return empNo == null ? null : String.valueOf(empNo); }
    public static String getEmpName(HttpServletRequest request) { Object empName = request.getAttribute(EMP_NAME_ATTRIBUTE); return empName == null ? null : String.valueOf(empName); }

    private static Integer toInteger(Object value) {
        if (value instanceof Number number) return number.intValue();
        return value == null ? null : Integer.valueOf(String.valueOf(value));
    }
    private static Long toLong(Object value) {
        if (value instanceof Number number) return number.longValue();
        return value == null ? null : Long.valueOf(String.valueOf(value));
    }
}
