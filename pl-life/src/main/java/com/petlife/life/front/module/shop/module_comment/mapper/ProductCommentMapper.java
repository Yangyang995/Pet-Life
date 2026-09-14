package com.petlife.life.front.module.shop.module_comment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petlife.life.front.module.shop.module_comment.domain.entity.ProductCommentEntity;
import com.petlife.life.front.module.shop.module_comment.domain.form.CommentListForm;
import com.petlife.life.front.module.shop.module_comment.domain.form.MyCommentListForm;
import com.petlife.life.front.module.shop.module_comment.domain.form.ShopCommentListForm;
import com.petlife.life.front.module.shop.module_comment.domain.vo.CommentListVO;
import com.petlife.life.front.module.shop.module_comment.domain.vo.CommentReplyVO;
import com.petlife.life.front.module.shop.module_comment.domain.vo.MyCommentListVO;
import com.petlife.life.front.module.shop.module_comment.domain.vo.ShopCommentListVO;
import org.apache.ibatis.annotations.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Mapper
public interface ProductCommentMapper extends BaseMapper<ProductCommentEntity> {

    // 分页查询评论列表
    IPage<CommentListVO> getCommentList(Page<CommentListVO> page, CommentListForm commentListForm);

    // 分页查询我的待评价列表
    IPage<MyCommentListVO> getPendingCommentList(Page<MyCommentListVO> page, MyCommentListForm myCommentListForm,@Param("userId") Long userId);

    // 分页查询可追加的评价列表
    IPage<MyCommentListVO> getAppendableCommentList(Page<MyCommentListVO> page, MyCommentListForm myCommentListForm,@Param("userId") Long id);

    // 分页查询已评价列表
    IPage<MyCommentListVO> getCommentedCommentList(Page<MyCommentListVO> page, MyCommentListForm myCommentListForm,@Param("userId") Long id);

    // 删除评价
    @Update("update t_shop_comment set is_deleted = 1, deleted_time = now(),status = 2 where id = #{commentId}")
    int deleteCommentById(@Param("commentId") String commentId);

    // 分页查询评价回复列表
    List<CommentReplyVO> getReplyListByCommentId(Long id);

    // 批量查询用户昵称
    @MapKey("id")
    List<Map<String, Object>> getUserNicknamesByIds(@Param("userIds") List<Long> userIds);

    // 商家分页查询店铺评价列表
    IPage<ShopCommentListVO> getShopCommentList(Page<ShopCommentListVO> page, ShopCommentListForm shopCommentListForm,@Param("shopId") Long shopId);
}
