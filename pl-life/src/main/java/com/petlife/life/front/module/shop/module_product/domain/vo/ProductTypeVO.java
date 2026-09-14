package com.petlife.life.front.module.shop.module_product.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * <p>
 * ProductTypeVO
 * </p>
 *
 * @author han
 * @Date 2025/12/16 21:24
 */
@Data
@Accessors(chain = true)
public class ProductTypeVO {

    @Schema(description = "类别ID")
    private String id;

    @Schema(description = "类别名称")
    private String name;

    @Schema(description = "子类别列表")
    private List<ProductTypeVO> children;

}
