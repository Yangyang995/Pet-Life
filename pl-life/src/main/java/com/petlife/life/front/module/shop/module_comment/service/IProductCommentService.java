package com.petlife.life.front.module.shop.module_comment.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.shop.module_comment.domain.entity.ProductCommentEntity;
import com.petlife.life.front.module.shop.module_comment.domain.form.*;
import com.petlife.life.front.module.shop.module_comment.domain.vo.CommentListVO;
import com.petlife.life.front.module.shop.module_comment.domain.vo.MyCommentListVO;
import com.petlife.life.front.module.shop.module_comment.domain.vo.ShopCommentListVO;
import com.petlife.life.front.module.shop.module_comment.enums.CommentTypeEnums;

public interface IProductCommentService extends IService<ProductCommentEntity> {


    // 用户提交评论
    ResponseDTO<String> userSubmitComment(UserCommentForm userCommentForm);

    // 用户提交追评
    ResponseDTO<String> userSubmitComment2(UserCommentForm2 userCommentForm2);

    // 用户查看商品评价列表
    ResponseDTO<PageResult<CommentListVO>> userViewCommentList(CommentListForm commentListForm);

    // 用户查看我的评价列表
    ResponseDTO<PageResult<MyCommentListVO>> myViewCommentList(MyCommentListForm myCommentListForm);

    // 用户修改评价
    ResponseDTO<String> userUpdateComment(UserUpdateCommentForm userUpdateCommentForm);

    // 用户删除评价
    ResponseDTO<String> userDeleteComment(String commentId);

    // 用户点赞
    ResponseDTO<String> userLikeComment(String dataId, Integer likeType);

    // 用户取消点赞
    ResponseDTO<String> userCancelLikeComment(String dataId, Integer likeType);

    // 回复评价
    ResponseDTO<String> replyComment(ReplyCommentForm replyCommentForm);

    // 商家撤销自己的回复
    ResponseDTO<String> shopCancelReply(String replyId);

    // 商家查看自己店铺的评价记录
    ResponseDTO<PageResult<ShopCommentListVO>> shopViewCommentList(ShopCommentListForm shopCommentListForm);

    // 查看评价/评论(留言)是否点赞
    ResponseDTO<String> isUserLike(String dataId, Integer likeType);
}
