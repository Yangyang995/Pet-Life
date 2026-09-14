package com.petlife.life.front.module.shop.module_product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petlife.life.front.module.shop.module_product.domain.entity.ShopCartEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface ShopCartMapper extends BaseMapper<ShopCartEntity> {

    //移除单个cartItem
    @Update("update t_shop_shopping_carts set is_deleted = 1 where id = #{cartId}")
    int deleteCartItem(String cartId);

    //批量更新商品状态
    int updateBatchByIds(@Param("cartItemIds") List<Long> validProductIds);

    // 获取购物车中符合条件的商品
    List<ShopCartEntity> getCartItems(List<String> cartIds, Long userId);
}
