package com.petlife.life.back.module.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petlife.life.back.module.shop.domain.entity.ShopFreezeTimeEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface ShopFreezeTimeMapper extends BaseMapper<ShopFreezeTimeEntity> {

    // 更新冻结记录为已解冻
    @Update("update t_shop_freeze_time set is_unfrozen = 1, freeze_end_time = now(), update_time = now() where shop_id = #{shopId}")
    int markAsUnfrozen(Long shopId);

    // 获取最新的冻结记录
    @Select("select id, shop_id, is_unfrozen, freeze_start_time, freeze_end_time, freeze_days, freeze_type, freeze_reason, operator_id, operator_name, create_time, update_time from t_shop_freeze_time where shop_id = #{shopId} order by id desc limit 1")
    ShopFreezeTimeEntity getLatestFreezeRecord(@Param("shopId")Long shopId);

    // 获取已过期的冻结记录
    @Select("select id, shop_id, is_unfrozen, freeze_start_time, freeze_end_time, freeze_days, freeze_type, freeze_reason, operator_id, operator_name, create_time, update_time from t_shop_freeze_time where is_unfrozen = 0 and freeze_end_time < now()")
    List<ShopFreezeTimeEntity> getExpiredFreezeRecords();
}
