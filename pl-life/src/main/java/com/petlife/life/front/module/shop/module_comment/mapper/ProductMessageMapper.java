package com.petlife.life.front.module.shop.module_comment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petlife.life.front.module.shop.module_comment.domain.entity.ProductMessageEntity;
import com.petlife.life.front.module.shop.module_comment.domain.form.UserMessageListForm;
import com.petlife.life.front.module.shop.module_comment.domain.vo.UserMessageListVO;
import com.petlife.life.front.module.shop.module_comment.domain.vo.UserMessageReplyVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface ProductMessageMapper extends BaseMapper<ProductMessageEntity> {

    // 删除评论
    @Update("update t_shop_product_message set is_deleted = 1 , deleted_time = now() , status = 2 where id = #{messageId}")
    int deleteMessageById(String messageId);

    // 获取评论列表
    IPage<UserMessageListVO> getMessageList(Page<UserMessageListVO> page, UserMessageListForm userMessageListForm);

    // 根据留言id获取回复列表
    List<UserMessageReplyVO> getReplyListByMessageId(Long id);

}
