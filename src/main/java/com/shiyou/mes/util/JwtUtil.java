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
                .setSubject(employee.getUsername())
                .claim("employeeId", employee.getId())
                .claim("empName", employee.getEmpName())
                .claim("role", employee.getRole())
                .setIssuedAt(now)
                .setExpiration(expiration)
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public Claims parseToken(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(removeBearerPrefix(token))
                    .getBody();
        } catch (Exception e) {
            throw new JwtException("invalid token", e);
        }
    }

    public String getUsername(String token) {
        return parseToken(token).getSubject();
    }

    public Long getEmployeeId(String token) {
        Object employeeId = parseToken(token).get("employeeId");
        if (employeeId instanceof Number number) {
            return number.longValue();
        }
        return Long.valueOf(String.valueOf(employeeId));
    }

    public Integer getRole(String token) {
        Object role = parseToken(token).get("role");
        if (role instanceof Number number) {
            return number.intValue();
        }
        return Integer.valueOf(String.valueOf(role));
    }

    public String getEmpName(String token) {
        Object empName = parseToken(token).get("empName");
        return empName == null ? null : String.valueOf(empName);
    }

    private String removeBearerPrefix(String token) {
        if (token != null && token.startsWith(JwtConstants.TOKEN_PREFIX)) {
            return token.substring(JwtConstants.TOKEN_PREFIX.length());
        }
        return token;
    }
}