package com.petlife.base.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@MapperScan(basePackages = "com.petlife.**.mapper", annotationClass = org.apache.ibatis.annotations.Mapper.class)
public class MyBatisConfig {
}