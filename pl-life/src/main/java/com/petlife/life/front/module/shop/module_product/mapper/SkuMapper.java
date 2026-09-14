package com.petlife.life.front.module.shop.module_product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petlife.life.front.module.shop.module_product.domain.entity.SkuEntity;
import com.petlife.life.front.module.shop.module_product.domain.form.SkuUpdateForm;
import com.petlife.life.front.module.shop.module_product.domain.vo.skuVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface SkuMapper extends BaseMapper<SkuEntity> {

    //获取商品的sku列表
    @Select("select sku_id,product_id,sku_sn,spec_json,spec_text,price,image_url,weight,volume from t_shop_sku where product_id=#{productId}")
    List<skuVO> getSkuList(String productId);

    //更新商品sku信息
    int updateSku(@Param("updateForm") SkuUpdateForm skuUpdateForm
                 ,@Param("productId") Long productId);

    //删除:批量更新sku状态
    int updateBatchByProductIds(@Param("productIds") List<Long> validProductIds);

    //检查同一商品内SKU编码是否已存在（用于添加sku）
    @Select("select count(*) from t_shop_sku where sku_sn = #{skuSn} and product_id = #{productId} and is_deleted = 0")
        int isSkuSnExistsInProduct(String skuSn, Long productId);

    //预扣库存：减少可用库存，增加锁定库存
    @Update("UPDATE t_shop_sku SET stock = stock - #{quantity}, lock_stock = lock_stock + #{quantity} WHERE sku_id = #{skuId} AND stock >= #{quantity} AND is_deleted = 0")
    int deductStockAndAddLock(Long skuId, int quantity);

    //确认库存扣减 减少锁定库存，增加销量
    @Update("UPDATE t_shop_sku SET lock_stock = GREATEST(lock_stock - #{quantity}, 0), sales = sales + #{quantity} WHERE sku_id = #{skuId} AND is_deleted = 0")
    int confirmStockDeduction(@Param("skuId") Long skuId, @Param("quantity") Integer quantity);

    //释放锁定库存 增加可用库存，减少锁定库存
    @Update("UPDATE t_shop_sku SET stock = stock + #{quantity}, lock_stock = GREATEST(lock_stock - #{quantity}, 0) WHERE sku_id = #{skuId} AND lock_stock >= #{quantity}  AND is_deleted = 0")
    int releaseLockStock(@Param("skuId") Long skuId, @Param("quantity") Integer quantity);
}
