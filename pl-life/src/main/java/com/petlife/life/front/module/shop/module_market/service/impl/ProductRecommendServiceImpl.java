package com.petlife.life.front.module.shop.module_market.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.shop.module_market.domain.entity.ProductRecommendEntity;
import com.petlife.life.front.module.shop.module_market.mapper.ProductRecommendMapper;
import com.petlife.life.front.module.shop.module_market.service.IProductRecommendService;
import com.petlife.life.front.module.shop.module_product.domain.vo.ProductPageVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * <p>
 * ProductRecommendServiceImpl
 * </p>
 *商品推荐服务实现类
 * @author han
 * @Date 2026/3/17 11:51
 */
@Service
@RequiredArgsConstructor
public class ProductRecommendServiceImpl extends ServiceImpl<ProductRecommendMapper, ProductRecommendEntity> implements IProductRecommendService {

    private final ProductRecommendMapper productRecommendMapper;

    @Override
    public ResponseDTO<PageResult<ProductPageVO>> getRecommendProducts(Integer pageNum, Integer pageSize) {
        return null;
    }
}