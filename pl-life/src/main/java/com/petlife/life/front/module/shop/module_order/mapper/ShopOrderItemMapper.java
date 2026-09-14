package com.petlife.life.front.module.shop.module_order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petlife.life.front.module.shop.module_order.domain.entity.ShopOrderItemEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ShopOrderItemMapper extends BaseMapper<ShopOrderItemEntity> {

    // 更新评论状态
    @Update("update t_shop_order_item set comment_status = #{value} where id = #{id}")
    int updateCommentStatus(Long id, int value);
}
