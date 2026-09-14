package com.petlife.life.front.module.shop.module_product.domain.vo;

import com.petlife.life.front.module.shop.module_market.domain.vo.ShopCouponVO;
import com.petlife.life.front.module.shop.module_market.domain.vo.UserCouponVO;
import com.petlife.life.front.module.shop.module_product.enums.ShopTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * <p>
 * ProductVO   商品展示视图类
 * </p>
 *
 * @author han
 * @since 2025/11/14
 */
@Data
public class ProductVO {
    @Schema(description = "商品id")
    private String id;

    @Schema(description = "商铺id")
    private String shopId;

    @Schema(description = "商铺主人id")
    private Long shopOwnerId;

    @Schema(description = "商铺名称")
    private String shopName;

    @Schema(description = "店铺类型（1-个人店，2-企业店，3-旗舰店，4-专卖店，5-专营店）")
    private ShopTypeEnum shopType;

    @Schema(description = "商品编号(商家自定义,唯一)")
    private String productSn;

    @Schema(description = "商品标题")
    private String title;

    @Schema(description = "商品副标题")
    private String subTitle;

    /*@Schema(description = "商品所属分类")
    private Long categoryId;*/

    @Schema(description = "商品所属品牌id")
    private Long brandId;

    @Schema(description = "品牌名称")
    private String brandName;

    @Schema(description = "商品类型id")
    private Long typeId;

    @Schema(description = "销售价(优惠价)")
    private Double currentPrice;

    @Schema(description = "市场价(原价)")
    private Double marketPrice;

    @Schema(description = "累计销量")
    private Long sales;

    @Schema(description = "商品主图")
    private String mainImage;

    @Schema(description = "轮播图(最多5张)")
    private String images;

    @Schema(description = "商品视频url")
    private String videoUrl;

    @Schema(description = "商品累计评价数")
    private Long reviewCount;

    @Schema(description = "商品评分")
    private Double productScore;

    @Schema(description = "商品详情(详细介绍商品信息)")
    private String detail;

    @Schema(description = "商品重量")
    private Double productWeight;

    @Schema(description = "商品质保信息")
    private String warrantyTip;

    @Schema(description = "商品所有sku")
    private List<skuVO> skuList;

    @Schema(description = "商品所有能用优惠券")
    private List<UserCouponVO> couponsList;


}
