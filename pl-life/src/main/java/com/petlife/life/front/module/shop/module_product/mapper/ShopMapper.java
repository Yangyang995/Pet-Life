package com.petlife.life.front.module.shop.module_product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petlife.life.front.module.shop.module_product.domain.entity.ShopEntity;
import com.petlife.life.front.module.shop.module_product.domain.form.ShopUpdateForm;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ShopMapper extends BaseMapper<ShopEntity> {

//检查用户是否有商铺
@Select("select count(*) from t_shop where user_id = #{userId} and is_deleted = 1")
    int isUserHasShop(Long userId);

//更新商铺信息
    int updateShop(@Param("updateForm")ShopUpdateForm updateForm);

//删除商铺
@Update("update t_shop set is_deleted = 1,status = 4 where id = #{shopId}")
    int deleteByShopId(@Param("shopId") Long shopId);

//关闭商铺
@Update("update t_shop set status = #{status} where id = #{shopId}")
    int openOrCloseByShopId(@Param("shopId") Long shopId, @Param("status") Integer status);

//根据商品id查询商铺id
    @Select("select shop_id from t_shop_product where id = #{productId}")
    Long getShopId(Long productId);
}
