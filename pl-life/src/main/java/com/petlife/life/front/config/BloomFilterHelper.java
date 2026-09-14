package com.petlife.life.front.config;

import com.google.common.hash.BloomFilter;
import com.google.common.hash.Funnels;
import com.petlife.life.front.module.foster.mapper.FosterProviderMapper;
import com.petlife.life.front.module.pet.mapper.PetHealthRecordMapper;
import com.petlife.life.front.module.pet.mapper.PetMapper;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.nio.charset.Charset;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class BloomFilterHelper {

    private  BloomFilter<String> bloomFilter;

    private final PetMapper petMapper;

    private final PetHealthRecordMapper petHealthRecordMapper;

    private final FosterProviderMapper fosterProviderMapper;

    /**
     * 预期插入的元素数量（根据业务场景调整）
     */
    private static final long EXPECTED_INSERTIONS = 1000000L;

    /**
     * 可接受的误判率（0~1，值越小内存占用越高）
     */
    private static final double FALSE_POSITIVE_RATE = 0.01;

    /**
     * 初始化布隆过滤器（Spring 启动后自动执行）
     */
    @PostConstruct
    public void init() {
        bloomFilter = BloomFilter.create(
                Funnels.stringFunnel(Charset.forName("UTF-8")),
                EXPECTED_INSERTIONS,
                FALSE_POSITIVE_RATE
        );
        // 初始化数据
        initWithData();
        log.info("布隆过滤器初始化完成，预期元素数量：{}，误判率：{}",
                EXPECTED_INSERTIONS, FALSE_POSITIVE_RATE);
    }

    /**
     * 检查元素是否可能存在
     * @param element 待检查元素
     * @return true：可能存在（存在误判可能）；false：一定不存在
     */
    public boolean mightContain(String element) {
        return bloomFilter.mightContain(element);
    }

    /**
     * 添加元素到布隆过滤器
     * @param element 待添加元素
     */
    public void put(String element) {
        bloomFilter.put(element);
    }

    /**
     * 批量初始化数据
     */
    public void initWithData() {
        // 从数据库查询所有宠物ID
        List<Long> petIds = petMapper.getALlPetId();
        for (Long petId : petIds) {
            put(String.valueOf(petId));
        }
        // 添加所有宠物健康记录的id
        List<Long> healthRecordIds = petHealthRecordMapper.getALlHealthRecordId();
        for (Long healthRecordId : healthRecordIds) {
            put(String.valueOf(healthRecordId));
        }
        // 获取所有寄养方的id
        List<Long> fosterIds = fosterProviderMapper.getALlProviderId();
        for (Long fosterId : fosterIds) {
            put(String.valueOf(fosterId));
        }
        // 其他的业务的id，如用户ID、订单ID等等
        //List<Long> otherIds = otherMapper.getOtherIds();
        log.info("初始化数据完成，已添加{}个元素", petIds.size() + healthRecordIds.size()+ fosterIds.size());
    }
}