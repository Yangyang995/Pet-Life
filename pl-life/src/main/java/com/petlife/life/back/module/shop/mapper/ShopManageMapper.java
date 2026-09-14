package com.petlife.life.back.module.shop.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petlife.life.back.module.shop.domain.form.ShopListForm;
import com.petlife.life.back.module.shop.domain.vo.ShopListVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ShopManageMapper {

    // 分页查询店铺列表
    IPage<ShopListVO> getListShop(Page<ShopListVO> page, ShopListForm shopListForm);

    // 更新店铺状态
    @Update("update t_shop set status = #{status} where id = #{shopId}")
    int updateShopStatus(Long shopId,int status);
}