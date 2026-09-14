package com.petlife.life.front.module.shop.module_product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petlife.life.front.module.shop.module_product.domain.entity.ProductEntity;
import com.petlife.life.front.module.shop.module_product.domain.form.ProductFilterForm;
import com.petlife.life.front.module.shop.module_product.domain.form.ProductQueryForm;
import com.petlife.life.front.module.shop.module_product.domain.form.ProductUpdateForm;
import com.petlife.life.front.module.shop.module_product.domain.vo.AddressVO;
import com.petlife.life.front.module.shop.module_product.domain.vo.ProductPageVO;
import com.petlife.life.front.module.shop.module_product.domain.vo.ProductVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface ProductMapper extends BaseMapper<ProductEntity> {

//分页查询获取商品列表
    IPage<ProductPageVO> getListProduct(Page<ProductPageVO> page,ProductQueryForm queryForm);

//对搜索后的商品进行筛选
    IPage<ProductPageVO> getFilterProduct(Page<ProductPageVO> page, ProductFilterForm filterForm);

//获取搜索后商品的热门品牌集合
    List<String> getHotBrands(@Param("queryForm") ProductQueryForm queryForm);

//获取搜索后商品发货地集合
    List<AddressVO> getDelivery(@Param("queryForm") ProductQueryForm queryForm);

//获取商品详情
    ProductVO detailProduct(String productId);

//更新商品信息
    int updateProduct(@Param("updateForm") ProductUpdateForm updateForm,
                          @Param("productId") Long productId,
                          @Param("typeId") Long typeId);

//根据子类id获取父类id
@Select("select parent_id from t_shop_type where id = #{childId}")
    Long getParentId(Long childId);

//删除：批量更新产品状态
    int updateBatchByIds(@Param("productIds") List<Long> validProductIds);

//根据类别id获取商品列表
    IPage<ProductPageVO> getProductListByType(@Param("typeId")Long typeId,
                                              @Param("parentId") Long parentId,
                                              Page<ProductPageVO> page);

//软删除商品
@Update("update t_shop_product set is_deleted = 1,status = 0 where id = #{productId}")
    int deleteProduct(String productId);

//获取品牌id获取品牌名称
    @Select("select name from t_shop_brand where id = #{brandId}")
    String getBrandName(Long brandId);
}
