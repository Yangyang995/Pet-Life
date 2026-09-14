package com.petlife.base.common.security;

import cn.hutool.core.bean.BeanUtil;
import com.petlife.base.common.util.JwtUtil;
import com.petlife.base.constant.RedisKeyConst;
import com.petlife.life.front.module.user.domain.vo.UserVO;
import com.petlife.life.front.module.user.domain.entity.User;
import io.jsonwebtoken.Claims;
import jakarta.annotation.Resource;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import static com.petlife.base.constant.RedisKeyConst.LOGIN_USER_KEY;
import static com.petlife.base.constant.RedisKeyConst.LOGIN_USER_TTL;

/*
 * jwt认证过滤器
 * */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    @Resource
    @Lazy
    private JwtUtil jwtUtils;
    @Resource
    @Lazy
    private UserDetailsService userDetailsService;
    @Autowired
    @Lazy
    private StringRedisTemplate stringRedisTemplate;
    @Resource
    @Lazy
    private AuthenticationEntryPoint authenticationEntryPoint;

    public JwtAuthenticationFilter(JwtUtil jwtUtil, UserDetailsService userDetailsService) {
        this.jwtUtils = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        final String authorizationHeader = request.getHeader("Authorization");
        final String token;
        final String username;

        try {
            // 1. 从请求头提取 Token（假设格式：Bearer <token>）
            token = extractToken((HttpServletRequest) request);
            if(token == null){
                filterChain.doFilter(request, response);
                return;
            }
            Claims claims = jwtUtils.extractAllClaims(token);
            String id = claims.getId();
            String redisToken = stringRedisTemplate.opsForValue().get(LOGIN_USER_KEY + id);
            if(!StringUtils.hasText(redisToken) || !redisToken.equals(token)){
                filterChain.doFilter(request, response);
                return;
            }

            if (token != null) {
                // 2. 核心：校验 Token 是否在黑名单中
                String blacklistKey = RedisKeyConst.TOKEN_BLACKLIST_KEY + token;
                Boolean isBlacklisted = stringRedisTemplate.hasKey(blacklistKey);
                if (Boolean.TRUE.equals(isBlacklisted)) {
                    throw new AuthenticationException("Token 已失效（已登出）") {};
                }

//                if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
//                    filterChain.doFilter(request, response);
//                    return;
//                }
                username = jwtUtils.extractUsername(token);
                if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                   UserDetails userDetails =  this.userDetailsService.loadUserByUsername(username);

                   logger.info("userDetails:{}", userDetails);

                    boolean isTokenValid = jwtUtils.validateToken(token, userDetails);
                    logger.info("Token 验证结果: {}", isTokenValid);
                    if (isTokenValid) {
                        //在token过期前10分钟,如果用户发送请求,刷新token
                        if (jwtUtils.shouldRefreshToken(token)) {
                            String newToken = jwtUtils.refreshTokenExpiration(token);
                            response.setHeader("Authorization", "Bearer " + newToken);

                            String userId = ((User) userDetails).getId().toString();
                            String redisKey = LOGIN_USER_KEY + userId;
                            //更新redis存储token的时间
                            stringRedisTemplate.opsForValue().set(redisKey, newToken, LOGIN_USER_TTL, TimeUnit.MINUTES);
                        }
                        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
                                userDetails, null, userDetails.getAuthorities()
                        );
                        authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(authenticationToken);

                        //将用户信息存入UserHolder
                        UserVO userVO = BeanUtil.copyProperties(userDetails, UserVO.class);
                        logger.info("userDTO:{}", userVO);
                        UserHolder.saveUser(userVO);
                    }
                }
            }
            filterChain.doFilter(request, response);
        }
        catch (AuthenticationException e) {
            //认证失败处理（返回 401 错误）
           authenticationEntryPoint.commence(request, response, e);
        }
    }
    private String extractToken (HttpServletRequest request){
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring("Bearer ".length()).trim();
        }
        return null;
    }
}