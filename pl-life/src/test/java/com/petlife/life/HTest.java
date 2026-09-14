package com.petlife.life;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.petlife.base.common.util.MapUtil;
import com.petlife.life.front.module.foster.domain.vo.FosterAuditCard;
import com.petlife.life.front.module.foster.mapper.FosterProviderMapper;
import com.petlife.life.front.module.pet.mapper.PetMapper;
import com.petlife.life.front.module.pet.service.PetService;

import com.petlife.life.front.module.travel.mapper.RoomInventoryEntityMapper;
import com.petlife.life.front.module.travel.mapper.RoomTypeMapper;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;


@SpringBootTest
public class HTest {

    @Autowired
    private PetMapper petMapper;

    @Autowired
    private FosterProviderMapper fosterProviderMapper;




    @Resource
    private PetService petService;
    @Autowired
    private RoomInventoryEntityMapper roomInventoryEntityMapper;
    @Autowired
    private RoomTypeMapper roomTypeMapper;
    @Test
    @DisplayName("测试数据库连接池是否正常")
    public void test() {

    }


    @Test
    @DisplayName("测试sql语句")
    public void test01(){
        FosterAuditCard auditCardById = fosterProviderMapper.getAuditCard();
        System.out.println(auditCardById);
    }


    @Test
    void test02() throws JsonProcessingException {
        BigDecimal[] coordinates = MapUtil.getCoordinatesByAddress("北京市海淀区");
        System.out.println(coordinates);
    }
}
