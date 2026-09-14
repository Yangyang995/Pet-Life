package com.petlife.life.front.module.user.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.user.domain.Form.FosterOrdersForm;
import com.petlife.life.front.module.user.domain.entity.FosterOrders;
import com.petlife.life.front.module.user.domain.vo.FosterOrderDetailVO;
import com.petlife.life.front.module.user.domain.vo.FosterOrderListVO;
import com.petlife.life.front.module.user.domain.vo.FosterOrdersVO;
import com.petlife.life.front.module.user.domain.vo.PayFosterOrdersVO;

import java.util.Map;

public interface IFosterOrdersService extends IService<FosterOrders> {
    ResponseDTO<Map<String, Object>> reserveFoster(FosterOrdersForm fosterOrdersForm);

    ResponseDTO<String> payFosterOrders(PayFosterOrdersVO payFosterOrdersVO);

    ResponseDTO<FosterOrderDetailVO> getFosterOrdersDetails(Long userId, Long orderNo);

    ResponseDTO<PageResult<FosterOrderListVO>> userOrderList(Long userId, Integer pageNum, Integer pageSize);

    ResponseDTO<String> applyRefund(Long userId, Long orderNo);

    ResponseDTO<PageResult<FosterOrderListVO>> fosterOrdersList(Long userId, Integer pageNum, Integer pageSize);

    ResponseDTO<String> finishOrder(Long userId, Long orderNo);

    ResponseDTO<Map<String, Object>> orderTrend(Long providerId);
}
