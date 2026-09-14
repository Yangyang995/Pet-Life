package com.petlife.life.front.module.travel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.petlife.base.common.util.CacheClient;
import com.petlife.life.front.module.travel.domain.entity.HotelEntity;
import com.petlife.life.front.module.travel.domain.query.HotelQuery;
import com.petlife.life.front.module.travel.domain.vo.HotelVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;

/**
 * 酒店缓存服务
 * 处理酒店数据的Redis缓存操作
 */
@Slf4j
@Service
public class HotelCacheService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private CacheClient cacheClient;

    // 缓存键前缀
    private static final String HOTEL_CACHE_PREFIX = "hotel:cache:";
    private static final String HOTEL_LIST_CACHE_PREFIX = "hotel:list:cache:";
    private static final long CACHE_EXPIRE_HOURS = 2; // 缓存过期时间：2小时

    /**
     * 根据ID获取酒店缓存
     */
    public HotelVO getHotelByIdFromCache(Long hotelId) {
        try {
            String cacheKey = HOTEL_CACHE_PREFIX + hotelId;
            Object cached = redisTemplate.opsForValue().get(cacheKey);
            
            if (cached instanceof HotelVO) {
                log.debug("从缓存获取酒店详情，酒店ID: {}", hotelId);
                return (HotelVO) cached;
            }
        } catch (Exception e) {
            log.warn("获取酒店缓存失败，酒店ID: {}", hotelId, e);
        }
        return null;
    }

    /**
     * 缓存酒店详情
     */
    public void cacheHotel(HotelVO hotelVO) {
        if (hotelVO == null || hotelVO.getId() == null) {
            return;
        }
        
        try {
            String cacheKey = HOTEL_CACHE_PREFIX + hotelVO.getId();
            redisTemplate.opsForValue().set(
                cacheKey, 
                hotelVO, 
                Duration.ofHours(CACHE_EXPIRE_HOURS)
            );
            log.debug("缓存酒店详情成功，酒店ID: {}", hotelVO.getId());
        } catch (Exception e) {
            log.warn("缓存酒店详情失败，酒店ID: {}", hotelVO.getId(), e);
        }
    }


    /**
     * 清除所有酒店缓存
     */
    public void clearAllHotelCache() {
        try {
            // 删除所有酒店相关缓存
            String pattern = HOTEL_CACHE_PREFIX + "*";
            redisTemplate.delete(redisTemplate.keys(pattern));
            
            pattern = HOTEL_LIST_CACHE_PREFIX + "*";
            redisTemplate.delete(redisTemplate.keys(pattern));
            
            log.debug("清除所有酒店缓存成功");
        } catch (Exception e) {
            log.warn("清除所有酒店缓存失败", e);
        }
    }



    /**
     * 获取缓存统计信息
     */
    public CacheStats getCacheStats() {
        try {
            long hotelCacheCount = redisTemplate.keys(HOTEL_CACHE_PREFIX + "*").size();
            long listCacheCount = redisTemplate.keys(HOTEL_LIST_CACHE_PREFIX + "*").size();
            
            return new CacheStats(hotelCacheCount, listCacheCount);
        } catch (Exception e) {
            log.warn("获取缓存统计信息失败", e);
            return new CacheStats(0, 0);
        }
    }

    /**
     * 缓存统计信息
     */
    public static class CacheStats {
        private final long hotelCacheCount;
        private final long listCacheCount;

        public CacheStats(long hotelCacheCount, long listCacheCount) {
            this.hotelCacheCount = hotelCacheCount;
            this.listCacheCount = listCacheCount;
        }

        public long getHotelCacheCount() { return hotelCacheCount; }
        public long getListCacheCount() { return listCacheCount; }
        public long getTotalCacheCount() { return hotelCacheCount + listCacheCount; }

        @Override
        public String toString() {
            return "CacheStats{" +
                    "hotelCacheCount=" + hotelCacheCount +
                    ", listCacheCount=" + listCacheCount +
                    ", totalCacheCount=" + getTotalCacheCount() +
                    '}';
        }
    }
}