package com.petlife.life.front.module.foster.schedule;


import com.petlife.life.front.module.foster.mapper.FosterProviderMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.concurrent.TimeUnit;

@Component
public class ScheduleTask {
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private FosterProviderMapper fosterProviderMapper;
    private static final String TOTAL_ORDERS_CACHE_PREFIX = "foster:audit:card";

    @Scheduled(cron = "0 59 23 * * *")
    public void scheduleTask() {
        int i = fosterProviderMapper.countTotalOrders();
        stringRedisTemplate.opsForValue().set(TOTAL_ORDERS_CACHE_PREFIX+ LocalDate.now(), String.valueOf(i),2L, TimeUnit.DAYS);
    }
}
