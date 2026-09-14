package com.petlife.base.common.config;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.petlife.base.common.security.CustomPasswordEncoder;
import com.petlife.base.common.security.JwtAuthenticationFilter;
import com.petlife.base.common.security.UserDetailsServiceImpl;
import com.petlife.base.common.util.JwtUtil;
import jakarta.annotation.Resource;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfiguration;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * SecurityConfig  <br>
 * Spring Security配置类，用于配置安全策略和认证机制。
 * 用于配置开放路径
 * </p>
 *
 * @author han
 * @since 2025/11/7
 */
@Getter
@Setter
@Configuration
@EnableGlobalMethodSecurity(prePostEnabled = true)   //开启权限相关配置
@EnableWebSecurity  //启用Web安全功能
@EnableMethodSecurity(securedEnabled = true)   //启用方法级别的安全注解
@ConfigurationProperties(prefix = "router")
@Slf4j
public class SecurityConfig{

    @Resource
    private UserDetailsServiceImpl userDetailsService;
    @Resource
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    // 从配置文件中读取白名单路径
    //@Value("${router.whitelist:}")
    private List<String> whitelist = new ArrayList<>();

   /* @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter(JwtUtil jwtUtil,
                                                           UserDetailsService userDetailsService,
                                                           StringRedisTemplate stringRedisTemplate,
                                                           AuthenticationEntryPoint authenticationEntryPoint) {
        return new JwtAuthenticationFilter(jwtUtil, userDetailsService, stringRedisTemplate, authenticationEntryPoint);
    }*/

    @Bean
    public AuthenticationEntryPoint authenticationEntryPoint() {
        //使用Spring内置的HttpStatusEntryPoint（返回纯 401 状态码）
        return new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED);

    }

    //认证提供者
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    //密码加密器
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new CustomPasswordEncoder();
    }

    //安全过滤器链
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(authorize -> authorize
                 //.requestMatchers("/**").permitAll()

                 // 允许白名单路径的访问
                 .requestMatchers(convertToPatterns(whitelist)).permitAll()
                 // 其他请求需要认证
                 .anyRequest().permitAll()
            )
            //暂时禁用CSRF保护
            .csrf(AbstractHttpConfigurer::disable)
            //允许跨域请求
            .cors(AbstractHttpConfigurer::disable);
        http.authenticationProvider(authenticationProvider());
        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // 转换白名单路径列表为Spring Security需要的AntPathRequestMatcher数组
    private String[] convertToPatterns(List<String> paths) {
        if (CollectionUtils.isEmpty(paths)) {
            // 默认白名单，防止配置为空时所有路径都需要认证
            return new String[] {
                    "/v3/api-docs/**",
                    "/doc.html",
                    "/webjars/**",
                    "/swagger-resources",
                    "/favicon.ico",
                    "/swagger-ui.html",
                    "/api/user/sendCode",
                    "/api/user/register",
                    "/api/user/login/email",
                    "/api/user/login/account",
                    "/api/user/codeValidate",
                    "/api/user/forgetPassword"
            };
        }
        return paths.toArray(new String[0]);
    }

}
