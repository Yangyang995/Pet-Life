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
public class FosterServicesVO {

    /**
     * 服务ID
     */
    private Long id;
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
     * 已预约宠物总数
     */
    private Long saled;

    /**
     * 剩余可预约宠物数
     */
    private Long available;

    public void setSaled(Long saled) {
        this.saled = saled;
    }
    public void setAvailable(Long available) {
        this.available = available;
    }

    /**
     * 可接受宠物类型（json类型，存储List<String>）
     * 需配合MyBatis-Plus的TypeHandler或手动JSON转换
     */
    @TableField(value = "pet_types")
    private String petTypes;

    public static FosterServicesVO fromEntity(FosterServices fosterServices) {
        FosterServicesVO vo = new FosterServicesVO();
        BeanUtils.copyProperties(fosterServices, vo);
        return vo;
    }

}
