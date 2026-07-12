package com.shiyou.mes.util;

import com.shiyou.mes.entity.Employee;
import com.shiyou.mes.exception.JwtException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {
    private final Key key = Keys.hmacShaKeyFor(JwtConstants.SECRET.getBytes(StandardCharsets.UTF_8));

    public String generateToken(Employee employee) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + JwtConstants.EXPIRATION_MS);
        return Jwts.builder()
                .setSubject(employee.getEmpNo())
                .claim("employeeId", employee.getId())
                .claim("empNo", employee.getEmpNo())
                .claim("empName", employee.getEmpName())
                .claim("role", employee.getRole())
                .setIssuedAt(now)
                .setExpiration(expiration)
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public Claims parseToken(String token) {
        try {
            return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(removeBearerPrefix(token)).getBody();
        } catch (Exception e) {
            throw new JwtException("登录已失效，请重新登录", e);
        }
    }

    public String getEmpNo(String token) { return parseToken(token).getSubject(); }
    public String getUsername(String token) { return getEmpNo(token); }
    public Long getEmployeeId(String token) {
        Object employeeId = parseToken(token).get("employeeId");
        return employeeId instanceof Number n ? n.longValue() : Long.valueOf(String.valueOf(employeeId));
    }
    public Integer getRole(String token) {
        Object role = parseToken(token).get("role");
        return role instanceof Number n ? n.intValue() : Integer.valueOf(String.valueOf(role));
    }
    public String getEmpName(String token) {
        Object empName = parseToken(token).get("empName");
        return empName == null ? null : String.valueOf(empName);
    }
    private String removeBearerPrefix(String token) {
        if (token != null && token.startsWith(JwtConstants.TOKEN_PREFIX)) return token.substring(JwtConstants.TOKEN_PREFIX.length());
        return token;
    }
}
