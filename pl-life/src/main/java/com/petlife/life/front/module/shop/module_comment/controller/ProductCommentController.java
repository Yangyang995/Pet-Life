package com.petlife.life.front.module.shop.module_comment.controller;

import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.life.front.module.shop.module_comment.domain.form.*;
import com.petlife.life.front.module.shop.module_comment.domain.vo.CommentListVO;
import com.petlife.life.front.module.shop.module_comment.domain.vo.MyCommentListVO;
import com.petlife.life.front.module.shop.module_comment.domain.vo.ShopCommentListVO;
import com.petlife.life.front.module.shop.module_comment.enums.CommentTypeEnums;
import com.petlife.life.front.module.shop.module_comment.service.IProductCommentReplyService;
import com.petlife.life.front.module.shop.module_comment.service.IProductCommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 * ProductCommentController
 * </p>
 * 商品评价控制类
 * @author han
 * @since 2025/11/15
 */
@RestController
@RequiredArgsConstructor
@Slf4j
@RequestMapping("/api/shop/product/comment")
@Tag(name = "前台业务-电商模块-商品评价模块",description = "商品评价模块相关接口")
public class ProductCommentController {

       private final IProductCommentService productCommentService;
       private final IProductCommentReplyService productCommentReplyService;

        /*
        * 前台用户端接口（C 端用户）
        */
       @Operation(summary = "用户提交评价",description = "用户提交商品评价")
       @PostMapping("/user-submit-comment")
       public ResponseDTO<String> userSubmitComment(@RequestBody @Validated UserCommentForm userCommentForm){
              return productCommentService.userSubmitComment(userCommentForm);
       }


       @Operation(summary = "用户提交追评",description = "用户提交商品追评（只有评价的作者本人可以追评，追评时间限制（如确认收货后 30 天内）)")
       @PostMapping("/user-submit-comment2")
       public ResponseDTO<String> userSubmitComment2(@RequestBody @Validated UserCommentForm2 userCommentForm2){
              return productCommentService.userSubmitComment2(userCommentForm2);
       }


       @Operation(summary = "用户查看商品评价列表",description = "用户查看商品评价列表")
       @PostMapping("/user-view-comment-list")
       public ResponseDTO<PageResult<CommentListVO>> userViewCommentList(@RequestBody @Validated CommentListForm commentListForm){
              return productCommentService.userViewCommentList(commentListForm);
       }


       @Operation(summary = "用户查看我的评价列表",description = "用户查看我的评价列表")
       @PostMapping("/my-view-comment-list")
       public ResponseDTO<PageResult<MyCommentListVO>> myViewCommentList(@RequestBody @Validated MyCommentListForm myCommentListForm){
              return productCommentService.myViewCommentList(myCommentListForm);
       }


       @Operation(summary = "用户修改评价",description = "用户修改商品评价(只能修改未回复的评价，有时间限制（评价后 7 天内）)")
       @PostMapping("/user-update-comment")
       public ResponseDTO<String> userUpdateComment(@RequestBody @Validated UserUpdateCommentForm userUpdateCommentForm){
              return productCommentService.userUpdateComment(userUpdateCommentForm);
       }


       @Operation(summary = "用户删除评价",description = "用户删除商品评价(只能删除自己发布的评价,已有回复的评价不能删除)")
       @PostMapping("/user-delete-comment/{commentId}")
       public ResponseDTO<String> userDeleteComment(@PathVariable("commentId") String commentId){
              return productCommentService.userDeleteComment(commentId);
       }


       @Operation(summary = "用户点赞",description = "用户点赞(每个用户对同一条评价/评论只能点赞一次)")
       @PostMapping("/user-like-comment/{dataId}")
       public ResponseDTO<String> userLikeComment(@PathVariable("dataId") String dataId,@RequestParam @Schema(description = "1-评价/2-评价回复(评论)/3-留言回复") Integer likeType){
              return productCommentService.userLikeComment(dataId,likeType);
          }


       @Operation(summary = "用户取消点赞",description = "用户取消对商品评价/评论的点赞")
       @PostMapping("/user-cancel-like-comment/{dataId}")
       public ResponseDTO<String> userCancelLikeComment(@PathVariable("dataId") String dataId,@RequestParam @Schema(description = "1-评价/2-评价回复(评论)/3-留言回复") Integer likeType){
              return productCommentService.userCancelLikeComment(dataId,likeType);
       }

       @Operation(summary = "查看评价/评论(留言)是否点赞",description = "查看评价/评论(留言)是否点赞")
       @PostMapping("/user-is-like/{dataId}")
       public ResponseDTO<String> isUserLike(@PathVariable("dataId") String dataId,@RequestParam @Schema(description = "1-评价/2-评论") Integer likeType){
              return productCommentService.isUserLike(dataId,likeType);
       }


       /*
       * 商家端接口（B 端商铺）
       * */
       @Operation(summary = "评价回复接口",description = "普通用户和商家回复评价")
       @PostMapping("/reply-comment")
       public ResponseDTO<String> replyComment(@RequestBody @Validated ReplyCommentForm replyCommentForm){
              return productCommentService.replyComment(replyCommentForm);
       }

       /*@Operation(summary = "商家撤销自己的回复",description = "商家撤销自己的回复(只能撤销自己的回复)")
       @PostMapping("/shop-cancel-reply-comment/{replyId}")
       public ResponseDTO<String> shopCancelReply(@PathVariable("replyId") String replyId){
              return productCommentService.shopCancelReply(replyId);
       }*/

       @Operation(summary = "商家查看自己店铺的评价记录",description = "商家查看自己店铺的评价记录")
       @PostMapping("/shop-view-comment-list")
       public ResponseDTO<PageResult<ShopCommentListVO>> shopViewCommentList(@RequestBody @Validated ShopCommentListForm shopCommentListForm){
              return productCommentService.shopViewCommentList(shopCommentListForm);
       }


       //TODO  评价统计功能

}
