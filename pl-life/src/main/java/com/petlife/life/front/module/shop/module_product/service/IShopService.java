package com.petlife.life.front.module.shop.module_product.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.shop.module_product.domain.entity.ShopEntity;
import com.petlife.life.front.module.shop.module_product.domain.form.ShopAddForm;
import com.petlife.life.front.module.shop.module_product.domain.form.ShopProductQueryForm;
import com.petlife.life.front.module.shop.module_product.domain.form.ShopUpdateForm;
import com.petlife.life.front.module.shop.module_product.domain.vo.ShopProductListVO;
import com.petlife.life.front.module.shop.module_product.domain.vo.ShopProductVO;
import com.petlife.life.front.module.shop.module_product.domain.vo.ShopVO;
import com.petlife.life.front.module.shop.module_product.enums.ShopStatusEnum;

import java.util.List;

public interface IShopService extends IService<ShopEntity> {

    //查看店铺信息(用户方)
    ResponseDTO<ShopVO> getShopDetail(String shopId);

    //用户申请店铺
    ResponseDTO<String> addShop(ShopAddForm addForm);

    //更新店铺信息
    ResponseDTO<String> updateShop(ShopUpdateForm updateForm);

    //注销商铺
    ResponseDTO<String> deleteShop(String shopId);

    //店铺商品列表分页展示
    ResponseDTO<PageResult<ShopProductListVO>> listShopProduct(ShopProductQueryForm queryForm);

    //查看店铺中商品详情
    ResponseDTO<ShopProductVO> getShopProductDetail(String productId);

    //上架/下架商品(面向商家)
    ResponseDTO<String> updateProductStatus(String productId, Integer status);

    //批量上架/下架商品(面向商家)
    ResponseDTO<String> updateProductStatusBatch(List<String> productIds, Integer status);

    //店铺详情(面向商户)
    ResponseDTO<ShopEntity> detail(String shopId);

    //营业/休息(面向商家)
    ResponseDTO<String> openOrCloseShop(String shopId, Integer status);
}
