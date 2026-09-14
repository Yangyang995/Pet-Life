package com.petlife.life.front.module.shop.module_product.domain.form;

import com.petlife.base.common.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * ShopProductQueryForm
 * </p>
 *
 * @author han
 * @Date 2025/12/8 11:28
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ShopProductQueryForm extends PageParam {

    @Schema(description = "商品标题")
    private String title;

    @Schema(description = "商品副标题")
    private String subTitle;

    @Schema(description = "商品编号")
    private String productSn;

   /* @Schema(description = "类型名称")
    private String typeName;

    @Schema(description = "品牌名称")
    private String brandName;*/

    @Schema(description = "商品状态(0-下架/1-上架/2-审核中/3-封禁)")
    private Integer status;

    @Schema(description = "排序方式(1-价格升序/2-价格降序/3-销量升序/4-销量降序)")
    private Integer sortType;

}
