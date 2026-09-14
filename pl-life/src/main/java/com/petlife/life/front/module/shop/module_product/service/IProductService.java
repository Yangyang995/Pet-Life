package com.petlife.life.front.module.shop.module_product.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.shop.module_product.domain.entity.ProductEntity;
import com.petlife.life.front.module.shop.module_product.domain.form.*;
import com.petlife.life.front.module.shop.module_product.domain.vo.ProductPageVO;
import com.petlife.life.front.module.shop.module_product.domain.vo.ProductTypeVO;
import com.petlife.life.front.module.shop.module_product.domain.vo.ProductVO;

import java.util.List;
import java.util.Map;

public interface IProductService extends IService<ProductEntity> {

    //分页查询获取商品列表
    ResponseDTO<PageResult<ProductPageVO>> getListProduct(ProductQueryForm queryForm);

    //对搜索后的商品进行筛选
    ResponseDTO<PageResult<ProductPageVO>> getFilterProduct(ProductFilterForm filterForm);

    //获取搜索后商品的热门品牌集合
    ResponseDTO<List<String>> getBrand(ProductQueryForm queryForm);

    //获取搜索商品发货地集合
    ResponseDTO<List<String>> getDelivery(ProductQueryForm queryForm);

    //根据id获取商品详情
    ResponseDTO<ProductVO> detailProduct(String productId);

    //添加商品服务
    ResponseDTO<String> addProduct(ProductAddForm addForm);

    //更新商品信息服务
    ResponseDTO<String> updateProduct(ProductUpdateForm updateForm,String productId);

    //商户移除商品服务
    ResponseDTO<String> removeProduct(String productId);

    //获取品牌列表
    ResponseDTO<Map<Long,String>> getBrandList();

    //获取父级类别列表
    ResponseDTO<Map<Long,String>> getParentTypeList();

    //获取子级类别列表
    ResponseDTO<Map<Long,String>> getChildTypeList(Long parentId);

    //批量移除商品服务
    ResponseDTO<String> removeBatchProduct(List<String> productIds);

    //根据类型获取商品列表
    ResponseDTO<PageResult<ProductPageVO>> getProductListByType(Long typeId,Integer pageNum,Integer pageSize);

    //商品类别展示
    ResponseDTO<List<ProductTypeVO>> getTypeList();
}
