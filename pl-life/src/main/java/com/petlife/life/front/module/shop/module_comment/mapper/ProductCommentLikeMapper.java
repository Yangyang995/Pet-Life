package com.petlife.life.front.module.shop.module_comment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petlife.life.front.module.shop.module_comment.domain.entity.ProductCommentLikeEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface ProductCommentLikeMapper extends BaseMapper<ProductCommentLikeEntity> {

    // 根据评价ID和用户ID查询点赞记录
    @Select("select id,data_id,user_id,like_type,is_cancel,create_time,update_time,is_deleted,deleted_time from t_shop_comment_like where data_id = #{dataId} and user_id = #{userId}")
    ProductCommentLikeEntity selectByCommentIdAndUserId(Long dataId, Long userId);
}
