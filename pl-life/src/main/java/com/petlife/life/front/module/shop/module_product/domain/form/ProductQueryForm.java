package com.petlife.life.front.module.shop.module_product.domain.form;

import com.petlife.base.common.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * ProductQueryForm  商品查询表单实体类
 * </p>
 *
 * @author han
 * @since 2025/11/15
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ProductQueryForm extends PageParam {

    @Schema(description = "商品标题")
    private String title;

    @Schema(description = "商品副标题")
    private String subTitle;

    @Schema(description = "类型名称")
    private String typeName;

    @Schema(description = "店铺名称")
    private String shopName;

    @Schema(description = "品牌名称")
    private String brandName;

    @Schema(description = "商品详情")
    private String detail;

}
