package com.petlife.base.config;


import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
/**
 * swagger文档信息配置类
 */
@Configuration
public class Knife4jConfig {


    @Bean
    public OpenAPI api() {
        return new OpenAPI()
                .info(new Info()
                        // 接口文档标题
                        .title("PetLife接口文档")
                        // 联系人信息
                        .contact(new Contact().name("未来软件工作室").email("").url(""))
                        // 版本号
                        .version("v1.0.0")
                        // 接口文档描述
                        .description("PetLife管理系统API文档")
                        .termsOfService("https://doc.xiaominfo.com") // 服务条款
                        .license(new License().name("Apache 2.0").url("https://www.apache.org/licenses/LICENSE-2.0.html")))
                .components(new Components()
                        .addSecuritySchemes("bearer-jwt",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .in(SecurityScheme.In.HEADER)
                                        .name("Authorization")))
                .addSecurityItem(new SecurityRequirement().addList("bearer-jwt"));
    }

    // API分组配置 - 用户模块
    @Bean
    public GroupedOpenApi userApi() {
        return GroupedOpenApi.builder()
                .group("用户模块")
                .pathsToMatch("/api/user/**")
                .build();
    }

    // API分组配置 - 旅行模块
    @Bean
    public GroupedOpenApi travelApi() {
        return GroupedOpenApi.builder()
                .group("旅行模块")
                .pathsToMatch("/api/travel/**")
                .build();
    }

    // API分组配置 - 商店模块
    @Bean
    public GroupedOpenApi shopApi() {
        return GroupedOpenApi.builder()
                .group("商店模块")
                .pathsToMatch("/api/shop/**","/api/user/login/**","/api/shop-admin/**")
                .build();
    }

    @Bean
    public GroupedOpenApi messageApi() {
        return GroupedOpenApi.builder()
                .group("站内信息模块")
                .pathsToMatch("/api/In-site/message/**")
                .build();
    }


    // API分组配置 - 宠物模块
    @Bean
    public GroupedOpenApi petApi() {
        return GroupedOpenApi.builder()
                .group("宠物模块")
                .pathsToMatch("/api/pet/**")
                .build();
    }

    @Bean
    public GroupedOpenApi fosterApi() {
        return GroupedOpenApi.builder()
                .group("寄养方模块")
                .pathsToMatch("/api/foster/provider/**")
                .build();
    }

    @Bean
    public GroupedOpenApi chatApi() {
        return GroupedOpenApi.builder()
                .group("聊天模块")
                .pathsToMatch("/api/chat/**")
                .build();
    }

    @Bean
    public GroupedOpenApi fileApi() {
        return GroupedOpenApi.builder()
                .group("文件模块")
                .pathsToMatch("/api/file/**")
                .build();
    }

    @Bean
    public GroupedOpenApi aiApi() {
        return GroupedOpenApi.builder()
                .group("AI模块")
                .pathsToMatch("/api/ai/**")
                .build();
    }




}