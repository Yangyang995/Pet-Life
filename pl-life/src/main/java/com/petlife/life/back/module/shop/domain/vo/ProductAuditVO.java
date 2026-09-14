package com.petlife.life.back.module.shop.domain.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.petlife.life.front.module.shop.module_product.domain.form.SkuAddForm;
import com.petlife.life.back.module.shop.enums.AuditResultEnum;
import com.petlife.life.back.module.shop.enums.AuditTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * ProductAuditVO
 * </p>
 *
 * @author han
 * @since 2025/11/21
 */
@Data
public class ProductAuditVO {

    @Schema(description = "商品审核记录id")
    private String id;

    @Schema(description = "商品id")
    private String productId;

    @Schema(description = "商铺id")
    private String shopId;

    @Schema(description = "商铺名称")
    private String shopName;

    @Schema(description = "商品编号(必填项)")
    @NotBlank(message = "商品编号不能为空")
    private String productSn;

    @Schema(description = "商品主标题(必填项)")
    @NotBlank(message = "商品主标题不能为空")
    private String title;

    @Schema(description = "商品副标题(可选项)")
    private String subTitle;

    @Schema(description = "所属品牌(可选项)")
    private Long brandId;

    @Schema(description = "品牌名称")
    private String name;

    @Schema(description = "商品类型id")
    private Long typeId;

    @Schema(description = "商品销售价(必填项)")
    @NotNull(message = "商品销售价不能为空")
    private Double currentPrice;

    @Schema(description = "市场价(可选项)")
    private Double marketPrice;

    @Schema(description = "原价(可选项)")
    private Double costPrice;

    @Schema(description = "商品库存")
    private Long stock;

    @Schema(description = "商品主图(必填项)")
    private String mainImage;

    @Schema(description = "轮播图(必填项,最多5张)")
    private String images;

    @Schema(description = "商品视频(仅一个,可选项)")
    private String videoUrl;

    @Schema(description = "商品详情(可选项)")
    private String detail;

    @Schema(description = "商品质保信息(可选项)")
    private String warrantyTip;

    @Schema(description = "申请时间")
    private LocalDateTime applyTime;

    @Schema(description = "1-审核通过 2-审核不通过")
    private AuditResultEnum auditResult;

    @Schema(description = "审核类型(1-商品添加/2-商品修改)")
    private AuditTypeEnum auditType;

    @Schema(description = "sku列表")
    private List<SkuAddForm> skuList;

}
