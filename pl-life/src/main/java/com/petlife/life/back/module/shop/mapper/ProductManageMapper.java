package com.petlife.life.back.module.shop.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petlife.life.back.module.shop.domain.form.ProductListForm;
import com.petlife.life.back.module.shop.domain.vo.ProductListVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ProductManageMapper {

    // 分页查询商品列表
    IPage<ProductListVO> getProductList(Page<ProductListVO> page, ProductListForm productListForm);

    // 解封商品
    @Update("update t_shop_product set status = 1 where id = #{id}")
    int unbanProduct(Long id);

    // 封禁商品
    @Update("update t_shop_product set status = 3 where id = #{id}")
    int banProduct(Long id);
}
