package com.petlife.life.back.module.shop.domain.form;

import com.petlife.base.common.domain.PageParam;
import com.petlife.life.front.module.shop.module_product.enums.ProductStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * ProductListForm
 * </p>
 *
 * @author han
 * @Date 2026/3/21 11:20
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ProductListForm extends PageParam {
    @Schema(description = "商品id")
    private Long id;

    @Schema(description = "商品编号(商家自定义,唯一)")
    private String productSn;

    @Schema(description = "商品标题")
    private String title;

    @Schema(description = "商品副标题")
    private String subTitle;

    @Schema(description = "商品状态(0-下架/1-上架/2-审核中/3-封禁/4-审核通过/5-审核不通过)")
    private ProductStatusEnum status;

    @Schema(description = "删除标志(0-未删除/1-已删除)")
    private Integer isDeleted;

    @Schema(description = "商品详情")
    private String detail;
}
