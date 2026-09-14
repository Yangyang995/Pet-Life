package com.petlife.base.message.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * <p>
 * MessageConfig
 * </p>
 * 消息相关配置
 *
 * @author han
 * @since 2025/11/28
 */
@Configuration
public class MessageConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/message/**")
                .allowedOriginPatterns("**")   // 对于生产环境要配置具体的域名
                .allowedMethods("GET", "POST", "PUT", "DELETE")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }




}
