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
    public Long getEmployeeId(String token) { return toLong(parseToken(token).get("employeeId")); }
    public Integer getRole(String token) { return toInteger(parseToken(token).get("role")); }
    public String getEmpName(String token) { Object empName = parseToken(token).get("empName"); return empName == null ? null : String.valueOf(empName); }

    private String removeBearerPrefix(String token) {
        if (token != null && token.startsWith(JwtConstants.TOKEN_PREFIX)) return token.substring(JwtConstants.TOKEN_PREFIX.length());
        return token;
    }

    private Long toLong(Object value) {
        if (value instanceof Number number) return number.longValue();
        return value == null ? null : Long.valueOf(String.valueOf(value));
    }
    private Integer toInteger(Object value) {
        if (value instanceof Number number) return number.intValue();
        return value == null ? null : Integer.valueOf(String.valueOf(value));
    }
}
