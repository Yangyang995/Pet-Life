package com.petlife.life.front.module.shop.module_market.controller;

import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.shop.module_market.service.IProductRecommendService;
import com.petlife.life.front.module.shop.module_product.domain.vo.ProductPageVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 * ProductRecommendController
 * </p>
 *商品推荐控制器
 * @author han
 * @Date 2026/3/17 11:52
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/shop/market/recommend")
@Tag(name = "前台业务-电商模块-商品推荐",description = "提供个性化商品推荐功能")
public class ProductRecommendController {

    private final IProductRecommendService productRecommendService;

    @Operation(summary = "基于用户浏览记录推荐商品",description = "针对电商模块的首页推荐商品")
    @GetMapping("/get-recommend")
    public ResponseDTO<PageResult<ProductPageVO>> getRecommendProductsByUser(
                                          @RequestParam(defaultValue = "1") Integer pageNum,
                                          @RequestParam(defaultValue = "10") Integer pageSize){
          return productRecommendService.getRecommendProducts(pageNum,pageSize);
    }



}
