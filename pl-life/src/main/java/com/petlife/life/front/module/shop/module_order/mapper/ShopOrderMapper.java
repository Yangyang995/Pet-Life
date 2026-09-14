package com.petlife.life.front.module.shop.module_order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petlife.life.front.module.shop.module_order.domain.entity.ShopOrderEntity;
import com.petlife.life.front.module.shop.module_order.domain.form.OrderListForm;
import com.petlife.life.front.module.shop.module_order.domain.form.ShopOrderListForm2;
import com.petlife.life.front.module.shop.module_order.domain.vo.OrderListVO;
import com.petlife.life.front.module.shop.module_order.domain.vo.ShopOrderVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ShopOrderMapper extends BaseMapper<ShopOrderEntity> {

    // 更新评价时间
    @Update("update t_shop_order set comment_time = now(),order_status = 4 where id = #{id}")
    int updateCommentTime(Long id);

    // 软删除订单信息
    @Update("update t_shop_order set is_deleted = 1 where id = #{id}")
    void deleteByOrderId(Long id);

    // 取消订单信息
    @Update("update t_shop_order set order_status = 5, update_time = now(),is_deleted = 1,deleted_time = now() where order_sn = #{orderSn}")
    int cancelOrderById(String orderSn);

    // 获取订单列表
    IPage<OrderListVO> getOrderList(Page<OrderListVO> page, Long userId, OrderListForm orderListForm);

    // 获取订单详情
    ShopOrderVO getOrderDetail(String orderSn, Long userId);

    // 取消订单
    @Update("update t_shop_order set order_status = 5, update_time = now() where order_sn = #{orderSn} and user_id = #{userId} and order_status = 0")
    int cancelOrderByOrderSn(String orderSn, Long userId);

    // 获取店铺订单列表
    IPage<ShopOrderVO> getShopOrderList(Page<ShopOrderVO> page, Long shopId, ShopOrderListForm2 orderListForm);

    // 根据订单编号查询订单信息
    @Select("select * from t_shop_order where order_sn = #{orderSn}")
    ShopOrderEntity selectByOrderSn(String orderSn);
}
