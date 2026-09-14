package com.petlife.life.front.module.shop.module_product.domain.form;

import com.petlife.base.common.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * ProductFilter  商品筛选条件实体类
 * </p>
 *
 * @author han
 * @since 2025/11/15
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ProductFilterForm extends PageParam {

    @Schema(description = "最低价格")
    private Long minPrice;

    @Schema(description = "最高价格")
    private Long maxPrice;

    @Schema(description = "排序方式(1-价格升序/2-价格降序/3-销量升序/4-销量降序)")
    private Integer sortType;

    @Schema(description = "发货地")
    private String originAddress;

    // 添加搜索条件字段，关联搜索后的数据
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
