package com.petlife.life.front.module.shop.module_order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petlife.life.front.module.shop.module_order.domain.entity.ShopOrderRefundEntity;
import com.petlife.life.front.module.shop.module_order.domain.form.RefundApplyListForm;
import com.petlife.life.front.module.shop.module_order.domain.vo.RefundApplyVO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ShopOrderRefundMapper extends BaseMapper<ShopOrderRefundEntity> {

    // 商户获取退款申请列表
    IPage<RefundApplyVO> getRefundList(Page<RefundApplyVO> page, RefundApplyListForm listForm, Long shopId);

    // 商户获取退款申请详情
    RefundApplyVO getRefundDetail(String refundId);
}
