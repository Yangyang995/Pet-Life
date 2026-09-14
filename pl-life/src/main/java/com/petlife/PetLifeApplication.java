package com.petlife;


import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

import org.springframework.scheduling.annotation.EnableScheduling;

@EnableRabbit
@EnableAspectJAutoProxy(exposeProxy = true)
@EnableScheduling
@SpringBootApplication
public class PetLifeApplication {

    public static void main(String[] args) {
        SpringApplication.run(PetLifeApplication.class, args);
    }

}