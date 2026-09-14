package com.petlife.life.back.module.shop.domain.form;

import com.petlife.base.common.domain.PageParam;
import com.petlife.life.front.module.shop.module_product.enums.SkuStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * SkuListForm
 * </p>
 * Sku列表查询参数
 * @author han
 * @Date 2026/3/22 08:37
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SkuListForm extends PageParam {
    @Schema(description = "skuID")
    private Long skuId;

    @Schema(description = "sku编号(商家自定义)")
    private String skuSn;

    @Schema(description = "sku状态(0-下架,1-上架,2-缺货,3-审核中,4-审核通过,5-审核不通过)")
    private SkuStatusEnum status;

    @Schema(description = "删除标志(0-未删除/1-已删除)")
    private Integer isDeleted;

}
