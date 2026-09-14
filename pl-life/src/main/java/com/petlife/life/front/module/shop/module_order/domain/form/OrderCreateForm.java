package com.petlife.life.front.module.shop.module_order.domain.form;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.shop.module_order.controller.UserAddressManageController;
import com.petlife.life.front.module.shop.module_order.domain.vo.UserAddressListVO;
import com.petlife.life.front.module.shop.module_order.enums.PayTypeEnum;
import com.petlife.life.front.module.shop.module_order.enums.PurchaseTypeEnum;
import com.petlife.life.front.module.shop.module_order.mapper.UserAddressManageMapper;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.annotation.Resource;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * <p>
 * OrderCreateForm
 * </p>
 * 创建订单表单
 * @author han
 * @Date 2026/4/2 14:52
 */
@Data
public class OrderCreateForm {

     @Schema(description = "购买方式 (1-购物车购买/2-立即购买)", requiredMode = Schema.RequiredMode.REQUIRED)
     @NotNull(message = "购买方式不能为空")
     private PurchaseTypeEnum purchaseType;

     @Schema(description = "购物车 ID 列表 (购物车购买时需要)")
     private List<String> cartIds;

     @Schema(description = "商品 ID (立即购买时需要)")
     private String productId;

     @Schema(description = "sku ID (立即购买时需要)")
     private String skuId;

     @Schema(description = "购买数量 (立即购买时需要)", defaultValue = "1")
     private Integer quantity;

     @Schema(description = "收货地址id")
     @NotNull(message = "收货地址不能为空")
     private String addressId;

    @Schema(description = "优惠券 ID 列表")
    private List<String> couponIds;

    @Schema(description = "订单备注 (买家留言)", maxLength = 300)
    @Size(max = 300, message = "订单备注不能超过 300 字")
    private String orderRemark;

    @Schema(description = "支付方式 (1-支付宝/2-微信/3-银行卡)")
    @NotNull(message = "支付方式不能为空")
    private PayTypeEnum payType;

}
