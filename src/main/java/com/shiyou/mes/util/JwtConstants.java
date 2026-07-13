package com.shiyou.mes.util;

public final class JwtConstants {
    public static final String SECRET = "mes-default-jwt-secret-key-for-development-please-change";
    /** 登录有效期：24小时。 */
    public static final long EXPIRATION_MS = 24 * 60 * 60 * 1000L;
    public static final String TOKEN_PREFIX = "Bearer ";
    public static final String HEADER_NAME = "Authorization";

    private JwtConstants() {
    }
}
