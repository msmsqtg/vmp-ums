package com.vmp.ums.utils.jwt;

import io.jsonwebtoken.*;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;
@Service
public class ImpUmsJwtUtil {
    //后台管理token校验
    private String secret;
    private Integer expire;
    public ImpUmsJwtUtil(Environment environment){
        this.secret = environment.getProperty("imp-ums-jwt.secret");
        this.expire = Integer.valueOf(environment.getProperty("imp-ums-jwt.expire"));
    }
    public String generateToken(Map<String, Object> claims) {
        Header header = Jwts.header()
                .setType("JWT");
        claims.put("iss","imp.ums");
        return Jwts.builder()
                .setHeader((Map<String, Object>) header)
                .setClaims(claims)
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * expire)) // 10 hours expiration
                .signWith(SignatureAlgorithm.HS256, secret.getBytes(StandardCharsets.UTF_8))
                .compact();
    }
}
