package com.planetlive.common.constant;

public final class SecurityConstants {
    private SecurityConstants() {}

    public static final String JWT_HEADER = "Authorization";
    public static final String JWT_PREFIX = "Bearer ";

    public static final String[] WHITE_LIST = {
            "/auth/login",
            "/auth/register",
            "/doc.html",
            "/webjars/**",
            "/swagger-resources/**",
            "/v3/api-docs/**",
            "/news/**",
            "/tour/**",
            "/resources/**",
            "/ai/**",
            "/gallery/**",
            "/uploads/**",
            "/works/placeholder/**"
    };
}
