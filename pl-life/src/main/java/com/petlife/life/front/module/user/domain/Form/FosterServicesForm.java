package com.petlife.life.front.module.user.domain.Form;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.petlife.life.front.module.user.domain.entity.FosterServices;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.poi.hpsf.Decimal;
import org.springframework.beans.BeanUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FosterServicesForm {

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

    public static FosterServicesForm fromEntity(FosterServices fosterServices) {
        FosterServicesForm form = new FosterServicesForm();
        BeanUtils.copyProperties(fosterServices, form);
        return form;
    }

}
