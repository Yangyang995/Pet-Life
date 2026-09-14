package com.petlife.life.front.module.shop.module_comment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.base.common.security.UserHolder;
import com.petlife.life.back.module.shop.mapper.ShopManageMapper;
import com.petlife.life.front.module.shop.module_comment.domain.entity.ProductCommentEntity;
import com.petlife.life.front.module.shop.module_comment.domain.entity.ProductCommentLikeEntity;
import com.petlife.life.front.module.shop.module_comment.domain.entity.ProductCommentReplyEntity;
import com.petlife.life.front.module.shop.module_comment.domain.entity.ProductMessageReplyEntity;
import com.petlife.life.front.module.shop.module_comment.domain.form.*;
import com.petlife.life.front.module.shop.module_comment.domain.vo.CommentListVO;
import com.petlife.life.front.module.shop.module_comment.domain.vo.CommentReplyVO;
import com.petlife.life.front.module.shop.module_comment.domain.vo.MyCommentListVO;
import com.petlife.life.front.module.shop.module_comment.domain.vo.ShopCommentListVO;
import com.petlife.life.front.module.shop.module_comment.enums.CommentReplyTypeEnums;
import com.petlife.life.front.module.shop.module_comment.enums.CommentStatusEnums;
import com.petlife.life.front.module.shop.module_comment.enums.CommentTypeEnums;
import com.petlife.life.front.module.shop.module_comment.mapper.*;
import com.petlife.life.front.module.shop.module_comment.service.IProductCommentService;
import com.petlife.life.front.module.shop.module_order.domain.entity.ShopOrderEntity;
import com.petlife.life.front.module.shop.module_order.domain.entity.ShopOrderItemEntity;
import com.petlife.life.front.module.shop.module_order.enums.OrderCommentStatusEnum;
import com.petlife.life.front.module.shop.module_order.enums.OrderItemCommentStatusEnum;
import com.petlife.life.front.module.shop.module_order.mapper.ShopOrderItemMapper;
import com.petlife.life.front.module.shop.module_order.mapper.ShopOrderMapper;
import com.petlife.life.front.module.shop.module_product.domain.entity.ProductEntity;
import com.petlife.life.front.module.shop.module_product.domain.entity.ShopEntity;
import com.petlife.life.front.module.shop.module_product.mapper.ProductMapper;
import com.petlife.life.front.module.shop.module_product.mapper.ShopMapper;
import com.petlife.life.front.module.user.domain.entity.User;
import com.petlife.life.front.module.user.domain.vo.UserVO;
import com.petlife.life.front.module.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.math3.stat.descriptive.summary.Product;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

import static com.petlife.base.common.code.ShopErrorCode.*;
import static com.petlife.base.common.code.UserErrorCode.LOGIN_STATE_INVALID;
import static com.petlife.base.common.util.PageUtil.convert2PageResult;
import static com.petlife.life.front.module.shop.constant.CommentConstant.COMMENT_AVATAR;
import static com.petlife.life.front.module.shop.constant.CommentConstant.COMMENT_NICKNAME;
import static com.petlife.life.front.module.shop.module_comment.enums.CommentReplyTypeEnums.MERCHANT_REPLY;
import static com.petlife.life.front.module.shop.module_comment.enums.CommentReplyTypeEnums.USER_REPLY;
import static com.petlife.life.front.module.shop.module_comment.enums.CommentStatusEnums.HIDE;
import static com.petlife.life.front.module.shop.module_comment.enums.CommentStatusEnums.NORMAL;
import static com.petlife.life.front.module.shop.module_comment.enums.CommentTypeEnums.*;
import static com.petlife.life.front.module.shop.module_comment.enums.MyCommentStatus.COMMENTED;
import static com.petlife.life.front.module.shop.module_product.enums.IsAnonymousEnum.ANONYMOUS;

/**
 * <p>
 * ProductReviewServiceImpl
 * </p>
 * 商品评价服务实现类
 * @author han
 * @since 2025/11/13
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ProductCommentServiceImpl extends ServiceImpl<ProductCommentMapper, ProductCommentEntity> implements IProductCommentService {

     private final ProductCommentMapper productCommentMapper;
     private final ShopOrderMapper shopOrderMapper;
     private final ShopOrderItemMapper  shopOrderItemMapper;
     private final ProductCommentLikeMapper productCommentLikeMapper;
     private final ProductCommentReplyMapper productCommentReplyMapper;
     private final ProductMapper productMapper;
     private final ShopMapper shopMapper;
     private final UserMapper userMapper;
     private final ProductMessageMapper productMessageMapper;
     private final ProductMessageReplyMapper productMessageReplyMapper;


     /*
     *  用户提交评价
     * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<String> userSubmitComment(UserCommentForm userCommentForm) {
           // 校验用户是否已登录
        UserVO userVO = UserHolder.getUser();
        if(userVO == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
        }
        //获取用户昵称
        String userNickname = userMapper.getNickNameById(userVO.getId());
          // 校验用户是否已经对该订单项评价过
        ProductCommentEntity hasCommentEntity = productCommentMapper.selectOne(
                new LambdaQueryWrapper<ProductCommentEntity>()
                .eq(ProductCommentEntity::getOrderItemId,userCommentForm.getOrderItemId())
                .eq(ProductCommentEntity::getUserId,userVO.getId()));
        if(hasCommentEntity != null){
            return ResponseDTO.error(ORDER_ITEM_COMMENTED,ORDER_ITEM_COMMENTED.getMsg());
        }
        // 校验订单项是否存在
        ShopOrderItemEntity shopOrderItemEntity = shopOrderItemMapper.selectById(userCommentForm.getOrderItemId());
        if(shopOrderItemEntity == null){
            return ResponseDTO.error(ORDER_ITEM_NOT_EXIST,ORDER_ITEM_NOT_EXIST.getMsg());
        }
          // TODO 对评价内容快速校验
          // 校验星星评分是否进行
        if(userCommentForm.getProductScore() == null || userCommentForm.getLogisticsScore() == null || userCommentForm.getServiceScore() == null){
            return ResponseDTO.error(STAR_SCORE_INVALID,STAR_SCORE_INVALID.getMsg());
        }
        // 校验评价内容是否为空
        if(userCommentForm.getContent() == null || userCommentForm.getContent().isEmpty()) {
            return ResponseDTO.error(COMMENT_CONTENT_IS_EMPTY,COMMENT_CONTENT_IS_EMPTY.getMsg());
        }
        // 发布评价
        ProductCommentEntity productCommentEntity = new ProductCommentEntity();
        if(userCommentForm.getIsAnonymous() == ANONYMOUS){
            productCommentEntity.setUserNickname(COMMENT_NICKNAME)
                                .setUserAvatar(COMMENT_AVATAR);
        }
        productCommentEntity.setOrderItemId(Long.valueOf(userCommentForm.getOrderItemId()))
                            .setProductId(shopOrderItemEntity.getProductId())
                            .setUserId(userVO.getId())
                            .setIsAnonymous(userCommentForm.getIsAnonymous())
                            .setUserNickname(userNickname)
                            .setUserAvatar(userVO.getAvatar())
                            .setProductScore(userCommentForm.getProductScore())
                            .setLogisticsScore(userCommentForm.getLogisticsScore())
                            .setServiceScore(userCommentForm.getServiceScore())
                            .setContent(userCommentForm.getContent())
                            .setImageUrls(userCommentForm.getImageUrls())
                            .setVideoUrl(userCommentForm.getVideoUrl());
        int insert = productCommentMapper.insert(productCommentEntity);
        if(insert <= 0){
            return ResponseDTO.error(COMMENT_PUBLISH_FAILED,COMMENT_PUBLISH_FAILED.getMsg());
        }
        // 更新订单表和订单项表
           // 获取订单
        ShopOrderEntity shopOrderEntity = shopOrderMapper.selectById(shopOrderItemEntity.getOrderId());
        if(shopOrderEntity == null){
            return ResponseDTO.error(ORDER_NOT_EXIST,ORDER_NOT_EXIST.getMsg());
        }
        int updateCommentStatus = shopOrderItemMapper.updateCommentStatus(shopOrderItemEntity.getId(), OrderItemCommentStatusEnum.COMMENTED.getValue());
        int updateCommentTime = shopOrderMapper.updateCommentTime(shopOrderEntity.getId());
        if(updateCommentStatus <= 0 || updateCommentTime <= 0){
            return ResponseDTO.fail("订单评价时间更新失败或订单项评价状态更新失败");
        }

        return ResponseDTO.success("评价发布成功");
    }

    /*
    *   用户提交追评
    * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<String> userSubmitComment2(UserCommentForm2 userCommentForm2) {
        // 校验用户是否已登录
        UserVO userVO = UserHolder.getUser();
        if(userVO == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
        }
        // 校验原评价是否存在
        ProductCommentEntity productCommentEntity = productCommentMapper.selectById(userCommentForm2.getCommentId());
        if(productCommentEntity == null){
            return ResponseDTO.error(COMMENT_NOT_EXIST,COMMENT_NOT_EXIST.getMsg());
        }
        // 校验该评价的状态是否正确
        if(productCommentEntity.getStatus() != NORMAL || productCommentEntity.getMyCommentStatus() != 2){
            return ResponseDTO.error(COMMENT_STATUS_INVALID,COMMENT_STATUS_INVALID.getMsg());
        }
        // 校验追评内容是否为空
        if(userCommentForm2.getAppendContent() == null || userCommentForm2.getAppendContent().isEmpty()) {
            return ResponseDTO.error(COMMENT_CONTENT_IS_EMPTY,COMMENT_CONTENT_IS_EMPTY.getMsg());
        }
        // TODO 对追评图片视频进行快速校验
        // 插入追评的内容
        productCommentEntity.setAppendContent(userCommentForm2.getAppendContent())
                            .setAppendImageUrls(userCommentForm2.getAppendImageUrls())
                            .setAppendVideoUrl(userCommentForm2.getAppendVideoUrl())
                            .setAppendTime(LocalDateTime.now())
                            .setMyCommentStatus(3);
        int update = productCommentMapper.updateById(productCommentEntity);
        if(update <= 0){
            return ResponseDTO.error(COMMENT_APPEND_FAILED,COMMENT_APPEND_FAILED.getMsg());
        }
        // 更新订单项表的评价状态
        ShopOrderItemEntity shopOrderItemEntity = shopOrderItemMapper.selectById(productCommentEntity.getOrderItemId());
        int updateCommentStatus = shopOrderItemMapper.updateCommentStatus(shopOrderItemEntity.getId(), OrderCommentStatusEnum.COMMENTED_AGAIN.getValue());
        if (updateCommentStatus <= 0){
            return ResponseDTO.fail("订单项评价状态更新失败");
        }

        return ResponseDTO.success("追评发布成功");
    }

    /*
    *   用户查看评价列表
    * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<PageResult<CommentListVO>> userViewCommentList(CommentListForm commentListForm) {
        // 校验用户是否已登录
        UserVO userVO = UserHolder.getUser();
        if(userVO == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
        }
        // 获取商品评价列表
        Page<CommentListVO> page = new Page<>(commentListForm.getCurrent(),commentListForm.getPageSize());
        IPage<CommentListVO> resultPage = productCommentMapper.getCommentList(page,commentListForm);
        if(resultPage == null){
            return ResponseDTO.ok(
                    convert2PageResult(new Page<>(commentListForm.getCurrent(), commentListForm.getPageSize()), null));
        }

        // 为每条评价填充回复列表（树状结构）
        for (CommentListVO comment : resultPage.getRecords()) {
            List<CommentReplyVO> replyList = productCommentMapper.getReplyListByCommentId(Long.valueOf(comment.getId()));
            // 将扁平的回复列表转换为树状结构
            List<CommentReplyVO> treeReplies = buildReplyTree(replyList);
            comment.setReplyList(treeReplies);
        }

        PageResult<CommentListVO> pageResult = PageResult.of(
                resultPage.getCurrent(),
                resultPage.getSize(),
                resultPage.getTotal(),
                resultPage.getPages(),
                resultPage.getRecords());
        return ResponseDTO.ok(pageResult);
    }
    /*
     * 构建回复的树状结构
     */
    private List<CommentReplyVO> buildReplyTree(List<CommentReplyVO> replyList) {
        if (replyList == null || replyList.isEmpty()) {
            return new ArrayList<>();
        }
        // 收集所有需要查询的用户 ID
        Set<Long> userIds = new HashSet<>();
        for (CommentReplyVO reply : replyList) {
            if (reply.getFromUid() != null) {
                userIds.add(reply.getFromUid());
            }
            if (reply.getToUid() != null) {
                userIds.add(reply.getToUid());
            }
        }
        // 批量查询用户昵称
        Map<Long, String> nicknameMap = new HashMap<>();
        if (!userIds.isEmpty()) {
            List<Map<String, Object>> userMaps = productCommentMapper.getUserNicknamesByIds(new ArrayList<>(userIds));
            for (Map<String, Object> userMap : userMaps) {
                Long uid = ((Number) userMap.get("id")).longValue();
                String nickname = (String) userMap.get("nickname");
                nicknameMap.put(uid, nickname);
            }
        }
        // 填充被回复人昵称
        for (CommentReplyVO reply : replyList) {
            if (reply.getToUid() != null && nicknameMap.containsKey(reply.getToUid())) {
                reply.setToNickname(nicknameMap.get(reply.getToUid()));
            }
            // 初始化子回复列表
            reply.setChildReplies(new ArrayList<>());
        }
        // 构建 ID 到回复对象的映射，方便快速查找
        Map<Long, CommentReplyVO> replyMap = new HashMap<>();
        for (CommentReplyVO reply : replyList) {
            replyMap.put(Long.valueOf(reply.getId()), reply);
        }

        // 存储最终结果（一级回复列表）
        List<CommentReplyVO> rootReplies = new ArrayList<>();

        // 遍历所有回复，构建树形结构
        for (CommentReplyVO reply : replyList) {
            if (reply.getParentId() == null || reply.getParentId().equals("0")) {
                // 一级回复（直接回复评价）
                rootReplies.add(reply);
            } else {
                // 子回复，找到父回复并挂载
                CommentReplyVO parentReply = replyMap.get(Long.valueOf(reply.getParentId()));
                if (parentReply != null) {
                    parentReply.getChildReplies().add(reply);
                } else {
                    // 如果找不到父回复（可能被过滤或已删除），降级为一级回复
                    rootReplies.add(reply);
                }
            }
        }
        return rootReplies;
    }


    /*
    *   用户查看我的评价列表
    * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<PageResult<MyCommentListVO>> myViewCommentList(MyCommentListForm myCommentListForm) {
        // 校验用户是否已登录
        UserVO userVO = UserHolder.getUser();
        if (userVO == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }

        // 校验评价状态参数
        if (myCommentListForm.getCommentStatus() == null) {
            return ResponseDTO.error(MY_COMMENT_STATUS_IS_EMPTY,MY_COMMENT_STATUS_IS_EMPTY.getMsg());
        }

        Page<MyCommentListVO> page = new Page<>(myCommentListForm.getCurrent(),myCommentListForm.getPageSize());
        IPage<MyCommentListVO> resultPage;

        switch (myCommentListForm.getCommentStatus()) {
            case PENDING -> {
                // 待评价：查询已确认收货但未评价的订单
                resultPage = productCommentMapper.getPendingCommentList(
                        page,
                        myCommentListForm
                        ,userVO.getId()
                );
            }
            case COMMENTABLE -> {
                // 可追评：查询在追评期内的评价
                resultPage = productCommentMapper.getAppendableCommentList(
                        page,
                        myCommentListForm,
                        userVO.getId()
                );
            }
            case COMMENTED -> {
                // 已评价：查询所有已完成的评价
                resultPage = productCommentMapper.getCommentedCommentList(
                        page,
                        myCommentListForm,
                        userVO.getId()
                );
            }
            default -> {
                return ResponseDTO.error(INVALID_COMMENT_STATUS,INVALID_COMMENT_STATUS.getMsg());
            }
        }
        if(resultPage == null){
            return ResponseDTO.ok(
                    convert2PageResult(new Page<>(myCommentListForm.getCurrent(), myCommentListForm.getPageSize()), null));
        }
        PageResult<MyCommentListVO> pageResult = PageResult.of(
                resultPage.getCurrent(),
                resultPage.getSize(),
                resultPage.getTotal(),
                resultPage.getPages(),
                resultPage.getRecords());
        return ResponseDTO.ok(pageResult);
    }

    /*
    *   用户更改评价
    *   用户只能修改一次评价
    *   只能修改：星级、文字、图片、视频
    *   用户不能删除评价，只能对其进行修改
    *   用户只能修改主评，不能修改追评
    *   修改后update_count加1作为标记
    * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<String> userUpdateComment(UserUpdateCommentForm userUpdateCommentForm) {
        // 校验用户是否已登录
        UserVO userVO = UserHolder.getUser();
        if (userVO == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        //获取用户昵称
        String userNickname = userMapper.getNickNameById(userVO.getId());
        // 校验评价 ID 是否为空
        if (userUpdateCommentForm.getCommentId() == null || userUpdateCommentForm.getCommentId().isEmpty()) {
            return ResponseDTO.fail("评价ID不能为空");
        }

        // 查询原评价
        ProductCommentEntity productCommentEntity = productCommentMapper.selectOne(
                new LambdaQueryWrapper<ProductCommentEntity>()
                        .eq(ProductCommentEntity::getId, Long.valueOf(userUpdateCommentForm.getCommentId()))
                        .eq(ProductCommentEntity::getUserId, userVO.getId())
        );
        if (productCommentEntity == null) {
            return ResponseDTO.error(COMMENT_NOT_EXIST, COMMENT_NOT_EXIST.getMsg());
        }
        // 校验修改次数：最多只能修改一次
        if (productCommentEntity.getUpdateCount() != null && productCommentEntity.getUpdateCount() >= 1) {
            return ResponseDTO.fail("评价已修改过，无法再次修改");
        }
        // 校验评价状态：必须是正常状态且可修改
        if (productCommentEntity.getStatus() != NORMAL) {
            return ResponseDTO.error(COMMENT_STATUS_INVALID, "该评价状态不允许修改");
        }
        // 校验是否已有追评：有追评则不能修改主评
        if (productCommentEntity.getAppendContent() != null && !productCommentEntity.getAppendContent().isEmpty()) {
            return ResponseDTO.fail("已发布追评，不能修改主评内容");
        }
        //检查是否在修改期限内（如评价后 7 天内）
             LocalDateTime modifyDeadline = productCommentEntity.getCreateTime().plusDays(7);
             if (LocalDateTime.now().isAfter(modifyDeadline)) {
                     return ResponseDTO.fail("已超过修改期限，无法修改");
                 }
        // 校验至少有一项需要修改的内容
        boolean hasUpdateContent = userUpdateCommentForm.getProductScore() != null
                || userUpdateCommentForm.getLogisticsScore() != null
                || userUpdateCommentForm.getServiceScore() != null
                || userUpdateCommentForm.getContent() != null
                || userUpdateCommentForm.getImageUrls() != null
                || userUpdateCommentForm.getVideoUrl() != null;
        if (!hasUpdateContent) {
            return ResponseDTO.fail("至少需要修改一项内容");
        }
        // 更新评价内容（只允许修改的字段）
        if (userUpdateCommentForm.getProductScore() != null) {
            productCommentEntity.setProductScore(userUpdateCommentForm.getProductScore());
        }
        if (userUpdateCommentForm.getLogisticsScore() != null) {
            productCommentEntity.setLogisticsScore(userUpdateCommentForm.getLogisticsScore());
        }
        if (userUpdateCommentForm.getServiceScore() != null) {
            productCommentEntity.setServiceScore(userUpdateCommentForm.getServiceScore());
        }
        if (userUpdateCommentForm.getContent() != null) {
            productCommentEntity.setContent(userUpdateCommentForm.getContent());
        }
        if (userUpdateCommentForm.getImageUrls() != null) {
            productCommentEntity.setImageUrls(userUpdateCommentForm.getImageUrls());
        }
        if (userUpdateCommentForm.getVideoUrl() != null) {
            productCommentEntity.setVideoUrl(userUpdateCommentForm.getVideoUrl());
        }
        // 处理匿名设置
        if (userUpdateCommentForm.getIsAnonymous() != null) {
            if (userUpdateCommentForm.getIsAnonymous() == ANONYMOUS) {
                // 设置为匿名
                productCommentEntity.setUserNickname(COMMENT_NICKNAME)
                                    .setUserAvatar(COMMENT_AVATAR);
            } else {
                // 取消匿名，恢复用户真实信息
                productCommentEntity.setUserNickname(userNickname)
                                    .setUserAvatar(userVO.getAvatar());
            }
            productCommentEntity.setIsAnonymous(userUpdateCommentForm.getIsAnonymous());
        }
        // 修改次数加 1
        Integer updateCount = productCommentEntity.getUpdateCount();
        if (updateCount == null) {
            updateCount = 0;
        }
        productCommentEntity.setUpdateCount(updateCount + 1);

        // 执行更新
        int update = productCommentMapper.updateById(productCommentEntity);
        if (update <= 0) {
            return ResponseDTO.error(UPDATE_COMMENT_FAILED,UPDATE_COMMENT_FAILED.getMsg());
        }

        return ResponseDTO.success("评价修改成功");
    }

    /*
    * 用户删除评价
    * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<String> userDeleteComment(String commentId) {
        // 校验用户是否已登录
        UserVO userVO = UserHolder.getUser();
        if (userVO == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        // 校验评论 ID 是否为空
        if (commentId == null || commentId.isEmpty()) {
            return ResponseDTO.fail("评论 ID 不能为空");
        }
        // 查询评价信息
        ProductCommentEntity productCommentEntity = productCommentMapper.selectById(commentId);
        if (productCommentEntity == null) {
            return ResponseDTO.error(COMMENT_NOT_EXIST, COMMENT_NOT_EXIST.getMsg());
        }
        // 校验是否为评价作者本人
        if (!productCommentEntity.getUserId().equals(userVO.getId())) {
            return ResponseDTO.fail("只能删除自己发布的评价");
        }
        // 校验评价状态：必须是正常状态
        if (productCommentEntity.getStatus() != NORMAL) {
            return ResponseDTO.error(COMMENT_STATUS_INVALID, "该评价状态不允许删除");
        }
        // 检查是否已有回复：有回复的评价不能删除
        if (productCommentEntity.getReplyCount() != null && productCommentEntity.getReplyCount() > 0) {
            return ResponseDTO.fail("该评价已有回复，无法删除");
        }
        // 检查是否已过追评期（可选）：如果评价刚发布不久，建议给用户一个犹豫期
        // 这里设置为评价发布 2 小时内可以删除
        LocalDateTime deleteDeadline = productCommentEntity.getCreateTime().plusHours(2);
        if (LocalDateTime.now().isBefore(deleteDeadline)) {
            // 在删除期限内，允许删除
            int update = productCommentMapper.deleteCommentById(commentId);
            if (update <= 0) {
                return ResponseDTO.error(DELETE_COMMENT_FAILED,DELETE_COMMENT_FAILED.getMsg());
            }
        } else {
            // 超过删除期限，提示用户
            return ResponseDTO.fail("评价发布超过 2 小时，无法删除，可联系管理员处理");
        }
            return ResponseDTO.success("评价删除成功");
    }

    /*
    * 用户点赞评价/评论
    * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<String> userLikeComment(String dataId, Integer likeType) {
        // 校验用户是否已登录
        UserVO userVO = UserHolder.getUser();
        if (userVO == null) {
           return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        // 获取点赞类型
        CommentTypeEnums likeTypeEnum = CommentTypeEnums.getEnumByValue(likeType);
        // 校验点赞类型
        if (likeType == null) {
            return ResponseDTO.error(LIKE_TYPE_EMPTY,LIKE_TYPE_EMPTY.getMsg());
        }
        if (likeTypeEnum == ASSESS) {
            // 点赞评价
            return likeAssess(dataId, userVO);
        } else if (likeTypeEnum == COMMENT) {
            // 点赞评论/回复
            return likeAssessReply(dataId, userVO);
        } else if(likeTypeEnum == MESSAGE){
            return likeMessageReply(dataId, userVO);
        }
        else {
            return ResponseDTO.error(LIKE_TYPE_INVALID,LIKE_TYPE_INVALID.getMsg());
        }
    }
    /*
    * 点赞：评价
    * */
    private ResponseDTO<String> likeAssess(String commentId, UserVO userVO) {
        // 校验评价是否存在
        ProductCommentEntity commentEntity = productCommentMapper.selectById(commentId);
        if (commentEntity == null) {
            return ResponseDTO.error(COMMENT_NOT_EXIST, COMMENT_NOT_EXIST.getMsg());
        }
        // 检查评价状态
        if (commentEntity.getStatus() != NORMAL) {
            return ResponseDTO.error(COMMENT_STATUS_INVALID, COMMENT_STATUS_INVALID.getMsg());
        }
        // 检查用户是否已点赞
        ProductCommentLikeEntity existingLike = productCommentLikeMapper.selectByCommentIdAndUserId(Long.valueOf(commentId), userVO.getId());
        if (existingLike != null) {
            // 如果之前取消了点赞，恢复点赞状态
            if (existingLike.getIsCancel() == 1) {
                existingLike.setIsCancel(0)
                            .setUpdateTime(LocalDateTime.now());
                int update = productCommentLikeMapper.updateById(existingLike);
                if (update <= 0) {
                    return ResponseDTO.error(LIKE_COMMENT_FAILED, LIKE_COMMENT_FAILED.getMsg());
                }
            } else {
                // 已经点赞过且未取消
                return ResponseDTO.error(HAVE_LIKED_COMMENT, HAVE_LIKED_COMMENT.getMsg());
            }
        } else {
            // 创建新的点赞记录
            ProductCommentLikeEntity likeEntity = new ProductCommentLikeEntity();
            likeEntity.setDataId(Long.valueOf(commentId))
                      .setUserId(userVO.getId())
                      .setLikeType(ASSESS)
                      .setIsCancel(0)
                      .setCreateTime(LocalDateTime.now())
                      .setUpdateTime(LocalDateTime.now())
                      .setIsDeleted(0);

            int insert = productCommentLikeMapper.insert(likeEntity);
            if (insert <= 0) {
                return ResponseDTO.error(LIKE_COMMENT_FAILED, LIKE_COMMENT_FAILED.getMsg());
            }
        }
        // 更新评价的点赞数
        Long likeCount = commentEntity.getLikeCount();
        if (likeCount == null) {
            likeCount = 0L;
        }
        commentEntity.setLikeCount(likeCount + 1);
        int update = productCommentMapper.updateById(commentEntity);
        if (update <= 0) {
            return ResponseDTO.error(LIKE_COMMENT_FAILED, LIKE_COMMENT_FAILED.getMsg());
        }
        return ResponseDTO.success("点赞成功");
    }
    /*
    * 点赞：评价回复(评论)
    * */
    private ResponseDTO<String> likeAssessReply(String replyId, UserVO userVO) {
        // 校验回复是否存在
        ProductCommentReplyEntity replyEntity = productCommentReplyMapper.selectById(replyId);
        if (replyEntity == null) {
            return ResponseDTO.error(COMMENT_REPLY_NOT_EXIST, COMMENT_REPLY_NOT_EXIST.getMsg());
        }
        // 检查回复状态
        if (replyEntity.getStatus() != CommentStatusEnums.NORMAL || replyEntity.getIsDeleted() != 0) {
            return ResponseDTO.error(LIKE_REPLY_STATUS_INVALID, LIKE_REPLY_STATUS_INVALID.getMsg());
        }
        // 检查用户是否已点赞
        ProductCommentLikeEntity existingLike = productCommentLikeMapper.selectByCommentIdAndUserId(Long.valueOf(replyId), userVO.getId());
        if (existingLike != null) {
            // 如果之前取消了点赞，恢复点赞状态
            if (existingLike.getIsCancel() == 1) {
                existingLike.setIsCancel(0)
                        .setUpdateTime(LocalDateTime.now());
                int update = productCommentLikeMapper.updateById(existingLike);
                if (update <= 0) {
                    return ResponseDTO.error(LIKE_REPLY_FAILED, LIKE_REPLY_FAILED.getMsg());
                }
            } else {
                // 已经点赞过且未取消
                return ResponseDTO.error(HAVE_LIKED_REPLY, HAVE_LIKED_REPLY.getMsg());
            }
        } else {
            // 创建新的点赞记录
            ProductCommentLikeEntity likeEntity = new ProductCommentLikeEntity();
            likeEntity.setDataId(Long.valueOf(replyId))
                      .setUserId(userVO.getId())
                      .setLikeType(COMMENT)
                      .setIsCancel(0)
                      .setCreateTime(LocalDateTime.now())
                      .setUpdateTime(LocalDateTime.now())
                      .setIsDeleted(0);

            int insert = productCommentLikeMapper.insert(likeEntity);
            if (insert <= 0) {
                return ResponseDTO.error(LIKE_REPLY_FAILED, LIKE_REPLY_FAILED.getMsg());
            }
        }
        // 更新回复的点赞数
        Long likeCount = replyEntity.getLikeCount();
        if (likeCount == null) {
            likeCount = 0L;
        }
        replyEntity.setLikeCount(likeCount + 1);
        int update = productCommentReplyMapper.updateById(replyEntity);
        if (update <= 0) {
            return ResponseDTO.error(LIKE_COMMENT_FAILED, LIKE_COMMENT_FAILED.getMsg());
        }
        return ResponseDTO.success("点赞成功");
    }

    /*
    * 点赞：留言回复
    * */
    private ResponseDTO<String> likeMessageReply(String replyId, UserVO userVO) {
        // 校验回复是否存在
        ProductMessageReplyEntity replyEntity = productMessageReplyMapper.selectById(replyId);
        if (replyEntity == null) {
            return ResponseDTO.error(MESSAGE_REPLY_NOT_EXIST, MESSAGE_REPLY_NOT_EXIST.getMsg());
        }
        // 检查回复状态
        if (replyEntity.getStatus() != CommentStatusEnums.NORMAL || replyEntity.getIsDeleted() != 0) {
            return ResponseDTO.error(LIKE_REPLY_STATUS_INVALID, LIKE_REPLY_STATUS_INVALID.getMsg());
        }
        // 检查用户是否已点赞
        ProductCommentLikeEntity existingLike = productCommentLikeMapper.selectByCommentIdAndUserId(Long.valueOf(replyId), userVO.getId());
        if (existingLike != null) {
            // 如果之前取消了点赞，恢复点赞状态
            if (existingLike.getIsCancel() == 1) {
                existingLike.setIsCancel(0)
                        .setUpdateTime(LocalDateTime.now());
                int update = productCommentLikeMapper.updateById(existingLike);
                if (update <= 0) {
                    return ResponseDTO.error(LIKE_REPLY_FAILED, LIKE_REPLY_FAILED.getMsg());
                }
            } else {
                // 已经点赞过且未取消
                return ResponseDTO.error(HAVE_LIKED_REPLY, HAVE_LIKED_REPLY.getMsg());
            }
        } else {
            // 创建新的点赞记录
            ProductCommentLikeEntity likeEntity = new ProductCommentLikeEntity();
            likeEntity.setDataId(Long.valueOf(replyId))
                    .setUserId(userVO.getId())
                    .setLikeType(MESSAGE)
                    .setIsCancel(0)
                    .setCreateTime(LocalDateTime.now())
                    .setUpdateTime(LocalDateTime.now())
                    .setIsDeleted(0);

            int insert = productCommentLikeMapper.insert(likeEntity);
            if (insert <= 0) {
                return ResponseDTO.error(LIKE_REPLY_FAILED, LIKE_REPLY_FAILED.getMsg());
            }
        }
        // 更新回复的点赞数
        Long likeCount = replyEntity.getLikeCount();
        if (likeCount == null) {
            likeCount = 0L;
        }
        replyEntity.setLikeCount(likeCount + 1);
        int update = productMessageReplyMapper.updateById(replyEntity);
        if (update <= 0) {
            return ResponseDTO.error(LIKE_COMMENT_FAILED, LIKE_COMMENT_FAILED.getMsg());
        }
        return ResponseDTO.success("点赞成功");
    }


    /*
    * 用户取消点赞评价/评论
    * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<String> userCancelLikeComment(String dataId, Integer likeType) {
        // 校验用户是否已登录
        UserVO userVO = UserHolder.getUser();
        if (userVO == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        // 获取点赞类型
        CommentTypeEnums likeTypeEnum = CommentTypeEnums.getEnumByValue(likeType);
        // 校验点赞类型
        if (likeTypeEnum == null) {
            return ResponseDTO.error(LIKE_TYPE_EMPTY,LIKE_TYPE_EMPTY.getMsg());
        }
        //获取点赞信息实体
        ProductCommentLikeEntity existingLike = productCommentLikeMapper.selectByCommentIdAndUserId(Long.valueOf(dataId), userVO.getId());
        if (existingLike == null || existingLike.getIsCancel() == 1) {
            return ResponseDTO.error(HAVE_NOT_LIKED_COMMENT, HAVE_NOT_LIKED_COMMENT.getMsg());
        }

        // 根据点赞类型进行取消点赞
        if (likeTypeEnum == ASSESS) {
            // 校验
            if(existingLike.getLikeType() != likeTypeEnum){
                return ResponseDTO.fail("不是取消点赞的评价类型");
            }
            // 取消点赞评价
            return cancelLikeAssess(dataId, existingLike);
        } else if (likeTypeEnum == COMMENT) {
            // 校验
            if(existingLike.getLikeType() != likeTypeEnum){
                return ResponseDTO.fail("不是取消点赞的评价回复类型");
            }
            // 取消点赞回复/评论
            return cancelLikeAssessReply(dataId, existingLike);
        }
        else if(likeTypeEnum == MESSAGE){
            // 校验
            if(existingLike.getLikeType() != likeTypeEnum){
                return ResponseDTO.fail("不是取消点赞的留言回复类型");
            }
            return cancelLikeMessageReply(dataId, existingLike);
        }
        else {
            return ResponseDTO.error(LIKE_TYPE_INVALID,LIKE_TYPE_INVALID.getMsg());
        }
    }
    /*
    * 取消点赞：评价
    * */
    private ResponseDTO<String> cancelLikeAssess(String commentId,ProductCommentLikeEntity existingLike) {
        // 标记为取消点赞（不真正删除记录）
        existingLike.setIsCancel(1)
                    .setUpdateTime(LocalDateTime.now());
        int update = productCommentLikeMapper.updateById(existingLike);
        if (update <= 0) {
            return ResponseDTO.error(CANCEL_LIKE_COMMENT_FAILED, CANCEL_LIKE_COMMENT_FAILED.getMsg());
        }

        // 更新评价的点赞数
        ProductCommentEntity commentEntity = productCommentMapper.selectById(commentId);
        if (commentEntity != null) {
            Long likeCount = commentEntity.getLikeCount();
            if (likeCount != null && likeCount > 0) {
                commentEntity.setLikeCount(likeCount - 1);
                update = productCommentMapper.updateById(commentEntity);
                if (update <= 0) {
                    return ResponseDTO.error(CANCEL_LIKE_COMMENT_FAILED, CANCEL_LIKE_COMMENT_FAILED.getMsg());
                }
            }
        }
        return ResponseDTO.success("取消点赞成功");
    }
    /*
    * 取消点赞：评论(评价回复)
    * */
    private ResponseDTO<String> cancelLikeAssessReply(String replyId,ProductCommentLikeEntity existingLike) {
        // 标记为取消点赞（不真正删除记录）
        existingLike.setIsCancel(1)
                    .setUpdateTime(LocalDateTime.now());
        int update = productCommentLikeMapper.updateById(existingLike);
        if (update <= 0) {
            return ResponseDTO.error(CANCEL_LIKE_COMMENT_FAILED, CANCEL_LIKE_COMMENT_FAILED.getMsg());
        }

        // 更新回复的点赞数
        ProductCommentReplyEntity replyEntity = productCommentReplyMapper.selectById(replyId);
        if (replyEntity != null) {
            Long likeCount = replyEntity.getLikeCount();
            if (likeCount != null && likeCount > 0) {
                replyEntity.setLikeCount(likeCount - 1);
                update = productCommentReplyMapper.updateById(replyEntity);
                if (update <= 0) {
                    return ResponseDTO.error(CANCEL_LIKE_COMMENT_FAILED, CANCEL_LIKE_COMMENT_FAILED.getMsg());
                }
            }
        }
        return ResponseDTO.success("取消点赞成功");
    }
    /*
    * 点赞取消：留言回复
    * */
    private ResponseDTO<String> cancelLikeMessageReply(String replyId,ProductCommentLikeEntity existingLike) {
        // 标记为取消点赞（不真正删除记录）
        existingLike.setIsCancel(1)
                    .setUpdateTime(LocalDateTime.now());
        int update = productCommentLikeMapper.updateById(existingLike);
        if (update <= 0) {
            return ResponseDTO.error(CANCEL_LIKE_COMMENT_FAILED, CANCEL_LIKE_COMMENT_FAILED.getMsg());
        }

        // 更新回复的点赞数
        ProductMessageReplyEntity replyEntity = productMessageReplyMapper.selectById(replyId);
        if (replyEntity != null) {
            Long likeCount = replyEntity.getLikeCount();
            if (likeCount != null && likeCount > 0) {
                replyEntity.setLikeCount(likeCount - 1);
                update = productMessageReplyMapper.updateById(replyEntity);
                if (update <= 0) {
                    return ResponseDTO.error(CANCEL_LIKE_COMMENT_FAILED, CANCEL_LIKE_COMMENT_FAILED.getMsg());
                }
            }
        }
        return ResponseDTO.success("取消点赞成功");
    }


    /*
    * 回复评价
    * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<String> replyComment(ReplyCommentForm replyCommentForm) {
        // 获取当前登录用户信息
        UserVO userVO = UserHolder.getUser();
        if (userVO == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        //获取用户昵称
        String userNickname = userMapper.getNickNameById(userVO.getId());
        // 校验评价是否存在
        ProductCommentEntity commentEntity = productCommentMapper.selectById(replyCommentForm.getCommentId());
        if (commentEntity == null) {
            return ResponseDTO.error(COMMENT_NOT_EXIST, COMMENT_NOT_EXIST.getMsg());
        }
        // 校验评价状态
        if (commentEntity.getStatus() != NORMAL) {
            return ResponseDTO.error(COMMENT_STATUS_INVALID, COMMENT_STATUS_INVALID.getMsg());
        }
        // 校验回复内容
        if (replyCommentForm.getContent() == null || replyCommentForm.getContent().isEmpty()) {
            return ResponseDTO.error(REPLY_CONTENT_EMPTY, REPLY_CONTENT_EMPTY.getMsg());
        }
        // 确定回复类型
        CommentReplyTypeEnums replyType;
        // 根据商品id获取商家信息
        ProductEntity productEntity = productMapper.selectById(commentEntity.getProductId());
        if (productEntity == null) {
            return ResponseDTO.error(PRODUCT_NOT_EXIST, PRODUCT_NOT_EXIST.getMsg());
        }
        ShopEntity shopEntity = shopMapper.selectById(productEntity.getShopId());
        //商家id
        Long merchantId = shopEntity.getUserId();
        if(userVO.getId().equals(merchantId)){
            replyType = MERCHANT_REPLY;
        }else{
            replyType = USER_REPLY;
        }

        //多级回复逻辑
        // 查询父级回复的id
        Long parentId = Long.valueOf(replyCommentForm.getParentId());
        ProductCommentReplyEntity parentReply = null;
        if (parentId.equals(0L)) {
            //直接回复评价(一级回复)
            parentId = 0L;
            //直接回复评价时，不填写 toUid
            if (replyCommentForm.getToUid() != null && !replyCommentForm.getToUid().isEmpty()) {
                return ResponseDTO.fail("直接回复评价时，不需要填写被回复人");
            }
        }else {
            // 回复某人的回复（楼中楼回复）
            // 查询父级回复是否存在
            parentReply = productCommentReplyMapper.selectById(parentId);
            if (parentReply == null) {
                return ResponseDTO.error(PARENT_REPLY_NOT_EXIST, PARENT_REPLY_NOT_EXIST.getMsg());
            }
            // 校验父级回复与评价的关联性
            if (!parentReply.getCommentId().equals(Long.valueOf(replyCommentForm.getCommentId()))) {
                return ResponseDTO.fail("父级回复与评价不匹配");
            }
            // 校验父级回复状态
            if (parentReply.getStatus() != NORMAL || parentReply.getIsDeleted() != 0) {
                return ResponseDTO.error(PARENT_REPLY_INVALID, PARENT_REPLY_INVALID.getMsg());
            }
            if (replyCommentForm.getToUid() == null) {
                replyCommentForm.setToUid(String.valueOf(parentReply.getFromUid()));
            }
            // 校验被回复人是否存在
            if (replyCommentForm.getToUid() != null) {
                User toUser = userMapper.selectById(replyCommentForm.getToUid());
                if (toUser == null) {
                    return ResponseDTO.fail("被回复用户不存在");
                }
            }
        }
        // 创建回复记录
        ProductCommentReplyEntity replyEntity = new ProductCommentReplyEntity();
        replyEntity.setCommentId(Long.valueOf(replyCommentForm.getCommentId()))
                   .setReplyType(replyType)
                   .setParentId(parentId)
                   .setFromUid(userVO.getId())
                   .setFromNickname(userNickname)
                   .setFromAvatar(userVO.getAvatar())
                   .setContent(replyCommentForm.getContent())
                   .setStatus(NORMAL)
                   .setCreateTime(LocalDateTime.now())
                   .setUpdateTime(LocalDateTime.now())
                   .setIsDeleted(0);

        // 只有楼中楼回复时才设置 toUid
        if (!parentId.equals(0L)) {
            String toUidStr = replyCommentForm.getToUid();
            if (toUidStr != null && !toUidStr.trim().isEmpty()) {
                try {
                    replyEntity.setToUid(Long.valueOf(toUidStr.trim()));
                } catch (NumberFormatException e) {
                    return ResponseDTO.fail("被回复人 ID 格式不正确");
                }
            } else {
                // 如果没传 toUid，自动设置为父级回复的作者
                replyEntity.setToUid(parentReply.getFromUid());
            }
        }

        int insert = productCommentReplyMapper.insert(replyEntity);
        if (insert <= 0) {
            return ResponseDTO.error(REPLY_COMMENT_FAILED, REPLY_COMMENT_FAILED.getMsg());
        }

        // 更新评价的回复数（只有直接回复评价时才增加回复数）
        if (parentId == 0L) {
            Long replyCount = commentEntity.getReplyCount();
            if (replyCount == null) {
                replyCount = 0L;
            }
            commentEntity.setReplyCount(replyCount + 1);
            int update = productCommentMapper.updateById(commentEntity);
            if (update <= 0) {
                return ResponseDTO.error(UPDATE_REPLY_COUNT_FAILED, UPDATE_REPLY_COUNT_FAILED.getMsg());
            }
        }
        return ResponseDTO.success("回复成功");
    }

    /*
    * 商家撤销自己的回复
    * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<String> shopCancelReply(String replyId) {
        // 获取当前登录用户信息
        UserVO userVO = UserHolder.getUser();
        if (userVO == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        // 校验回复 ID 是否为空
        if (replyId == null || replyId.isEmpty()) {
            return ResponseDTO.fail("回复 ID 不能为空");
        }
        // 校验回复是否存在
        ProductCommentReplyEntity replyEntity = productCommentReplyMapper.selectById(replyId);
        if (replyEntity == null) {
            return ResponseDTO.error(REPLY_RECORD_NOT_EXIST,REPLY_RECORD_NOT_EXIST.getMsg());
        }
        // 校验是否为商家回复
        if (replyEntity.getReplyType() != MERCHANT_REPLY) {
            return ResponseDTO.error(ONLY_SHOP_CAN_DELETE_REPLY,ONLY_SHOP_CAN_DELETE_REPLY.getMsg());
        }
        if (!replyEntity.getFromUid().equals(userVO.getId())) {
            return ResponseDTO.error(ONLY_SHOP_CAN_DELETE_REPLY,ONLY_SHOP_CAN_DELETE_REPLY.getMsg());
        }
        // 执行逻辑删除
        int update = productCommentReplyMapper.deleteReplyBuId(replyId);
        if (update <= 0) {
            return ResponseDTO.error(DELETE_REPLY_FAILED,DELETE_REPLY_FAILED.getMsg());
        }
        // 更新评价的回复数
        ProductCommentEntity commentEntity = productCommentMapper.selectById(replyEntity.getCommentId());
        if (commentEntity != null) {
            Long replyCount = commentEntity.getReplyCount();
            if (replyCount != null && replyCount > 0) {
                commentEntity.setReplyCount(replyCount - 1);
                update = productCommentMapper.updateById(commentEntity);
                if (update <= 0) {
                    return ResponseDTO.error(UPDATE_REPLY_COUNT_FAILED,UPDATE_REPLY_COUNT_FAILED.getMsg());
                }
            }
        }
        return ResponseDTO.success("删除成功");
    }

    /*
    * 商家查看评价列表
    * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<PageResult<ShopCommentListVO>> shopViewCommentList(ShopCommentListForm shopCommentListForm) {
        // 校验用户是否已登录
        UserVO userVO = UserHolder.getUser();
        if(userVO == null){
            return ResponseDTO.error(LOGIN_STATE_INVALID,LOGIN_STATE_INVALID.getMsg());
        }
        Long shopId = userMapper.getShopId(userVO.getId());
        if(shopId == null){
            return ResponseDTO.error(ONLY_SHOP_CAN_VIEW_COMMENT_LIST,ONLY_SHOP_CAN_VIEW_COMMENT_LIST.getMsg());
        }
        // 获取商品评价列表
        Page<ShopCommentListVO> page = new Page<>(shopCommentListForm.getCurrent(),shopCommentListForm.getPageSize());
        IPage<ShopCommentListVO> resultPage = productCommentMapper.getShopCommentList(page,shopCommentListForm,shopId);
        if(resultPage == null){
            return ResponseDTO.ok(
                    convert2PageResult(new Page<>(shopCommentListForm.getCurrent(), shopCommentListForm.getPageSize()), null));
        }
        PageResult<ShopCommentListVO> pageResult = PageResult.of(
                resultPage.getCurrent(),
                resultPage.getSize(),
                resultPage.getTotal(),
                resultPage.getPages(),
                resultPage.getRecords());
        return ResponseDTO.ok(pageResult);
    }

    /*
    * 查看用户评价/评论(留言)是否点赞
    * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<String> isUserLike(String dataId, Integer likeType) {
        // 校验用户是否已登录
        UserVO userVO = UserHolder.getUser();
        if (userVO == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        // 校验点赞类型
        if (likeType == null) {
            return ResponseDTO.error(LIKE_TYPE_EMPTY, LIKE_TYPE_EMPTY.getMsg());
        }
        // 获取点赞类型
        CommentTypeEnums likeTypeEnum = CommentTypeEnums.getEnumByValue(likeType);
        if (likeTypeEnum == null) {
            return ResponseDTO.error(LIKE_TYPE_INVALID, LIKE_TYPE_INVALID.getMsg());
        }

        // 查询用户的点赞记录
        ProductCommentLikeEntity existingLike = productCommentLikeMapper.selectByCommentIdAndUserId(Long.valueOf(dataId), userVO.getId());

        // 如果没有点赞记录，说明未点赞
        if (existingLike == null) {
            return ResponseDTO.success("FALSE");
        }

        // 如果点赞记录存在但已标记为取消，也视为未点赞
        if (existingLike.getIsCancel() != null && existingLike.getIsCancel() == 1) {
            return ResponseDTO.success("FALSE");
        }

        // 有点赞记录且未取消，说明已点赞
        return ResponseDTO.success("TRUE");
    }
}
