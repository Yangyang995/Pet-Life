package com.petlife.life.front.module.shop.module_product.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.shop.module_product.domain.entity.ShopCartEntity;
import com.petlife.life.front.module.shop.module_product.domain.form.ShopCartAddForm;
import com.petlife.life.front.module.shop.module_product.domain.form.ShopCartSelectForm;
import com.petlife.life.front.module.shop.module_product.domain.form.ShopCartUpdateForm;
import com.petlife.life.front.module.shop.module_product.domain.vo.ShopCartVO;
import com.petlife.life.front.module.shop.module_product.enums.SelectStatusEnum;

import java.util.List;

public interface IShopCartService extends IService<ShopCartEntity> {

    //添加商品到购物车
    ResponseDTO<String> addToCart(ShopCartAddForm addForm);

    //获取购物车分页列表
    ResponseDTO<PageResult<ShopCartVO>> getCartProductList(Integer pageNum, Integer pageSize, Integer selectStatus);

    //修改购物车中指定商品的数量
    ResponseDTO<String> updateQuantity(ShopCartUpdateForm updateForm);

    //删除购物车中的指定商品
    ResponseDTO<String> removeFromCart(String cartId);

    //批量删除购物车中的商品
    ResponseDTO<String> batchRemoveFromCart(List<String> cartIds);

    //清空购物车
    ResponseDTO<String> clearCart();

    //获取购物车中商品的数量
    ResponseDTO<Integer> getCartCount();

    //获取购物车中商品的总价格(不含优惠)
    ResponseDTO<Double> getSelectedTotalPrice();

    //获取购物车中商品的总价格(包含优惠券)
    ResponseDTO<Double> getTotalPriceWithCoupon();

    //选中购物车中的商品
    ResponseDTO<String> selectItem(ShopCartSelectForm selectForm);

    //批量选中购物车中的商品
    ResponseDTO<String> batchSelect(List<String> cartIds, Integer selected);

    //全选/取消全选购物车中的商品
    ResponseDTO<String> selectAll(Integer selected);


}
