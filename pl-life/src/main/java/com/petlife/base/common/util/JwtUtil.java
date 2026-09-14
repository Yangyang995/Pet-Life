package com.petlife.base.common.util;

import com.petlife.base.common.security.LoginUser;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;


/*
* jwt工具类
* */
@Component
public class JwtUtil {


    @Value("${jwt.secret}")
    private String secretKey;  //密钥

    @Value("${jwt.expiration}")
    private long jwtExpiration; //过期时间

    //从token中提取声明
    public <T> T extractClaim(String token, Function<Claims,T> claimsResolver) {
         final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    //生成token
    public String generateToken(UserDetails userDetails) {
        return generateToken(new HashMap<>(),userDetails);
    }

    //生成带额外信息的token
    public String generateToken(Map<String,Object> extraClaims,UserDetails userDetails) {
        return buildToken(extraClaims, (LoginUser) userDetails,jwtExpiration);
    }

    //获取token过期时间
    public Long getExpirationTime() {
        return jwtExpiration;
    }

    //判断是否需要刷新（剩余时间<=10分钟）
    public boolean shouldRefreshToken(String token) {
        Date expiration = extractExpiration(token);
        long remaining = expiration.getTime() - System.currentTimeMillis();
        return remaining > 0 && remaining < 600000; //10分钟（单位：毫秒）
    }

    //刷新Token过期时间（保持原有声明） 每次过期前10分钟有请求 就会生成全新Token
    public String refreshTokenExpiration(String token) {
        Claims claims = extractAllClaims(token);
        return Jwts.builder()
                .setClaims(claims)
                .setExpiration(new Date(System.currentTimeMillis() + jwtExpiration))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    //构建token(构建令牌)
    private String buildToken(Map<String,Object> extraClaims,
                              LoginUser userDetails,
                              Long expiration) {
        return Jwts
                .builder()
                .setClaims(extraClaims)
                .setSubject(userDetails.getUsername())
                .setId(userDetails.getId().toString()) // 唯一标识
                .setIssuedAt(new Date((System.currentTimeMillis())))
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSigningKey(),SignatureAlgorithm.HS256)
                .compact();
    }

    //统一的令牌验证方法
    public boolean validateToken(String token,UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername())) && !isTokenExpired(token);
    }

    //检查token是否过期
    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }


    //提取过期时间
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    //提取用户名
    public String extractUsername(String token) {
        return extractClaim(token,Claims::getSubject);
    }

    //提取所有声明
    // JwtUtil.java
    public Claims extractAllClaims(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (JwtException e) {
            throw new AuthenticationException("无效的token") {}; // 抛出自定义认证异常
        }
    }

    //获取签名密钥
       private Key getSigningKey() {
            byte[] keyBytes = Decoders.BASE64.decode(secretKey);
            return Keys.hmacShaKeyFor(keyBytes);
       }

}