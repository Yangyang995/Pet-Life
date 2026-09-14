package com.petlife.life.front.module.shop.module_comment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petlife.life.front.module.shop.module_comment.domain.entity.ProductCommentReplyEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ProductCommentReplyMapper extends BaseMapper<ProductCommentReplyEntity> {

    // 根据回复id删除回复
    @Update("update t_shop_comment_reply set is_deleted = 1, deleted_time = now(),status = 2 where id = #{replyId}")
    int deleteReplyBuId(String replyId);
}
