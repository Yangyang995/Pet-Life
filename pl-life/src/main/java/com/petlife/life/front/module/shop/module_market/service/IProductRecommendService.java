package com.petlife.life.front.module.shop.module_market.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.shop.module_market.domain.entity.ProductRecommendEntity;
import com.petlife.life.front.module.shop.module_product.domain.vo.ProductPageVO;

/**
 * 商品推荐服务接口
 */
public interface IProductRecommendService extends IService<ProductRecommendEntity> {

    //基于用户浏览记录推荐商品
    ResponseDTO<PageResult<ProductPageVO>> getRecommendProducts(Integer pageNum, Integer pageSize);




}
