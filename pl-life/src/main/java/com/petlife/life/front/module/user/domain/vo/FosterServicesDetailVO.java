package com.petlife.life.front.module.user.domain.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.petlife.life.front.module.user.domain.Form.FosterServicesForm;
import com.petlife.life.front.module.user.domain.entity.FosterServices;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.BeanUtils;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FosterServicesDetailVO {
    /**
     * 服务ID
     */
    private Long id;

    private Long userId;
    /**
     * 服务标题
     */
    private String title;

    /**
     * 服务描述
     */
    private String description;

    /**
     * 服务类型：1-家庭寄养 2-专业寄养
     */
    private Integer serviceType;

    /**
     * 基础价格/天（decimal(10,2)对应Java的BigDecimal）
     */
    private BigDecimal basePrice;

    /**
     * 可接受宠物类型（json类型，存储List<String>）
     * 需配合MyBatis-Plus的TypeHandler或手动JSON转换
     */
    @TableField(value = "pet_types")
    private String petTypes;


    /**
     * 最多接待宠物数
     */
    private Integer maxPets;

    /**
     * 最大体重限制
     */
    private Integer maxWeight;

    public static FosterServicesDetailVO fromEntity(FosterServices fosterServices) {
        FosterServicesDetailVO vo = new FosterServicesDetailVO();
        BeanUtils.copyProperties(fosterServices, vo);
        return vo;
    }

}
