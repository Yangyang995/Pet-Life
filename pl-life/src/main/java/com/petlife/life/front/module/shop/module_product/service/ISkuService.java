package com.petlife.life.front.module.shop.module_product.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.shop.module_product.domain.entity.SkuEntity;
import com.petlife.life.front.module.shop.module_product.domain.form.SkuAddForm;
import com.petlife.life.front.module.shop.module_product.domain.form.SkuUpdateForm;
import com.petlife.life.front.module.shop.module_product.domain.vo.ShopSkuListVO;
import com.petlife.life.front.module.shop.module_product.domain.vo.ShopSkuVO;

import java.util.List;

public interface ISkuService extends IService<SkuEntity> {

    //添加sku服务
    ResponseDTO<String> addSku(List<SkuAddForm> addFormList, String productId);

    //更新商品sku信息服务
    ResponseDTO<String> updateSku(List<SkuUpdateForm> updateFormList, String productId);

    //获取商铺中商品的sku列表
    ResponseDTO<PageResult<ShopSkuListVO>> getSkuList(String productId,Integer pageNum,Integer pageSize);

    //获取商品sku详情服务
    ResponseDTO<ShopSkuVO> getSkuDetail(String skuId);

    //上架/下架sku(面向商家)
    ResponseDTO<String> updateSkuStatus(String skuId, Integer status);

    //批量上架/下架sku(面向商家)
    ResponseDTO<String> updateSkuStatusBatch(List<String> skuIds, Integer status);

    //删除sku(面向商家)
    ResponseDTO<String> deleteSku(String skuId);

    //批量删除sku(面向商家)
    ResponseDTO<String> deleteSkuBatch(List<String> skuIds);
}
