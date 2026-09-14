package com.petlife.life.front.module.shop.module_comment.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petlife.base.common.domain.PageResult;
import com.petlife.base.common.domain.ResponseDTO;
import com.petlife.base.common.security.UserHolder;
import com.petlife.life.front.module.shop.module_comment.domain.entity.ProductMessageEntity;
import com.petlife.life.front.module.shop.module_comment.domain.entity.ProductMessageReplyEntity;
import com.petlife.life.front.module.shop.module_comment.domain.form.ReplyMessageForm;
import com.petlife.life.front.module.shop.module_comment.domain.form.UserMessageForm;
import com.petlife.life.front.module.shop.module_comment.domain.form.UserMessageListForm;
import com.petlife.life.front.module.shop.module_comment.domain.vo.CommentListVO;
import com.petlife.life.front.module.shop.module_comment.domain.vo.UserMessageListVO;
import com.petlife.life.front.module.shop.module_comment.domain.vo.UserMessageReplyVO;
import com.petlife.life.front.module.shop.module_comment.mapper.ProductCommentMapper;
import com.petlife.life.front.module.shop.module_comment.mapper.ProductMessageMapper;
import com.petlife.life.front.module.shop.module_comment.mapper.ProductMessageReplyMapper;
import com.petlife.life.front.module.shop.module_comment.service.IProductMessageService;
import com.petlife.life.front.module.shop.module_product.domain.entity.ProductEntity;
import com.petlife.life.front.module.shop.module_product.mapper.ProductMapper;
import com.petlife.life.front.module.user.domain.entity.User;
import com.petlife.life.front.module.user.domain.vo.UserVO;
import com.petlife.life.front.module.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.apache.commons.math3.stat.descriptive.summary.Product;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

import static com.petlife.base.common.code.ShopErrorCode.*;
import static com.petlife.base.common.code.UserErrorCode.LOGIN_STATE_INVALID;
import static com.petlife.base.common.util.PageUtil.convert2PageResult;
import static com.petlife.life.front.module.shop.module_comment.enums.CommentStatusEnums.NORMAL;

/**
 * <p>
 * ProductMessageServiceImpl
 * </p>
 *
 * @author han
 * @Date 2026/3/26 16:25
 */
@Service
@RequiredArgsConstructor
public class ProductMessageServiceImpl extends ServiceImpl<ProductMessageMapper, ProductMessageEntity> implements IProductMessageService {

    private final ProductMessageMapper productMessageMapper;
    private final ProductMapper productMapper;
    private final UserMapper userMapper;
    private final ProductCommentMapper productCommentMapper;
    private final ProductMessageReplyMapper productMessageReplyMapper;


    /*
    * 用户提交评论/留言
    * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<String> userSubmitMessage(UserMessageForm userMessageForm) {
           // 判断用户是否已登录
        UserVO userVO = UserHolder.getUser();
        if (userVO == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
          // 校验商品是否存在
        ProductEntity productEntity = productMapper.selectById(userMessageForm.getProductId());
        if (productEntity == null) {
            return ResponseDTO.error(PRODUCT_NOT_EXIST, PRODUCT_NOT_EXIST.getMsg());
        }
        // 获取用户昵称
        String userNickname = userMapper.getNickNameById(userVO.getId());
        // 插入数据
        ProductMessageEntity messageEntity = new ProductMessageEntity();
        messageEntity.setProductId(Long.valueOf(userMessageForm.getProductId()))
                     .setUserId(userVO.getId())
                     .setUserNickname(userNickname)
                     .setUserAvatar(userVO.getAvatar())
                     .setContent(userMessageForm.getContent())
                     .setImageUrls(userMessageForm.getImageUrls())
                     .setLikeCount(0L)
                     .setReplyCount(0L)
                     .setStatus(NORMAL);

        int insert = productMessageMapper.insert(messageEntity);
        if (insert <= 0) {
            return ResponseDTO.error(PRODUCT_COMMENT_PUBLISH_FAILED,PRODUCT_COMMENT_PUBLISH_FAILED.getMsg());
        }
        return ResponseDTO.success("评论成功");
    }

    /*
    * 用户查看评论/留言列表
    * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<PageResult<UserMessageListVO>> userViewMessageList(UserMessageListForm userMessageListForm) {
           // 校验用户是否已登录
        UserVO userVO = UserHolder.getUser();
        if (userVO == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }

        Page<UserMessageListVO> page = new Page<>(userMessageListForm.getPageNum(),userMessageListForm.getPageSize());
        IPage<UserMessageListVO> resultPage = productMessageMapper.getMessageList(page,userMessageListForm);
        if(resultPage == null){
            return ResponseDTO.ok(
                    convert2PageResult(new Page<>(userMessageListForm.getPageNum(), userMessageListForm.getPageSize()), null));
        }
        // 为每条留言填充回复列表（树状结构）
        for (UserMessageListVO message : resultPage.getRecords()) {
            List<UserMessageReplyVO> replyList = productMessageMapper.getReplyListByMessageId(Long.valueOf(message.getId()));
            List<UserMessageReplyVO> treeReplies = buildReplyTree(replyList);
            message.setReplyList(treeReplies);
        }

        PageResult<UserMessageListVO> pageResult = PageResult.of(
                resultPage.getCurrent(),
                resultPage.getSize(),
                resultPage.getTotal(),
                resultPage.getPages(),
                resultPage.getRecords());
        return ResponseDTO.ok(pageResult);
    }
    // 构建回复树结构
    private List<UserMessageReplyVO> buildReplyTree(List<UserMessageReplyVO> replyList) {
        if (replyList == null || replyList.isEmpty()) {
            return new ArrayList<>();
        }
        // 先构建一个映射表，key 为回复 ID，value 为该回复对象
         Map<String,UserMessageReplyVO> replyMap = replyList.stream()
                .collect(Collectors.toMap(UserMessageReplyVO::getId, r -> r));

        // 存储最终结果（一级回复列表）
        List<UserMessageReplyVO> rootReplies = new ArrayList<>();

        // 遍历所有回复，构建树形结构
        for (UserMessageReplyVO reply : replyList) {
            // 初始化子回复列表
            if (reply.getChildReplies() == null) {
                reply.setChildReplies(new ArrayList<>());
            }

            if (reply.getParentId() == null || reply.getParentId().equals("0")) {
                // 一级回复（直接回复评论）
                rootReplies.add(reply);
            } else {
                // 子回复，找到父回复并挂载
                UserMessageReplyVO parentReply = replyMap.get(reply.getParentId());
                if (parentReply != null) {
                    if (parentReply.getChildReplies() == null) {
                        parentReply.setChildReplies(new ArrayList<>());
                    }
                    parentReply.getChildReplies().add(reply);
                } else {
                    // 如果找不到父回复，降级为一级回复
                    rootReplies.add(reply);
                }
            }
        }
        return rootReplies;
    }


    /*
    * 用户删除评论/留言
    * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<String> userDeleteMessage(String messageId) {
        // 校验用户是否已登录
        UserVO userVO = UserHolder.getUser();
        if (userVO == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        ProductMessageEntity messageEntity = productMessageMapper.selectById(messageId);
        // 校验用户是否是留言的作者
        if (!messageEntity.getUserId().equals(userVO.getId())) {
            return ResponseDTO.error(USER_NO_PERMISSION_TO_DELETE_MESSAGE, USER_NO_PERMISSION_TO_DELETE_MESSAGE.getMsg());
        }
        // 校验留言是否已被删除
        if (messageEntity.getIsDeleted() == 1) {
            return ResponseDTO.error(MESSAGE_HAS_DELETED,MESSAGE_HAS_DELETED.getMsg());
        }
        // 校验是否存在回复
        if (messageEntity.getReplyCount() > 0) {
            return ResponseDTO.error(HAS_REPLY_MESSAGE,HAS_REPLY_MESSAGE.getMsg());
        }
        // 删除
        int isDelete = productMessageMapper.deleteMessageById(messageId);
        if(isDelete == 0){
            return ResponseDTO.error(MESSAGE_DELETE_FAILED,MESSAGE_DELETE_FAILED.getMsg());
        }
        return ResponseDTO.success("评论删除成功");
    }

    /*
    * 用户回复评论/留言
    * */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseDTO<String> userReplyMessage(ReplyMessageForm replyMessageForm) {
        // 校验用户是否已登录
        UserVO userVO = UserHolder.getUser();
        if (userVO == null) {
            return ResponseDTO.error(LOGIN_STATE_INVALID, LOGIN_STATE_INVALID.getMsg());
        }
        // 获取用户昵称
        String userNickname = userMapper.getNickNameById(userVO.getId());
        // 获取留言是否存在
        String messageId = replyMessageForm.getMessageId();
        ProductMessageEntity messageEntity = productMessageMapper.selectById(messageId);
        if (messageEntity == null) {
            return ResponseDTO.error(MESSAGE_NOT_EXIST, MESSAGE_NOT_EXIST.getMsg());
        }
        // 查询父级回复的id
        Long parentId = Long.valueOf(replyMessageForm.getParentId());
        ProductMessageReplyEntity parentReply = null;

        if (parentId.equals(0L)) {
            parentId = 0L;
            // 直接回复留言
            if (replyMessageForm.getToUid() != null && !replyMessageForm.getToUid().isEmpty()) {
                return ResponseDTO.fail("直接回复留言时，不需要填写被回复人");
            }
        } else {
            // 回复某条回复时，需指明被回复人id
             parentReply = productMessageReplyMapper.selectById(parentId);
            if (parentReply == null) {
                return ResponseDTO.error(PARENT_REPLY_NOT_EXIST,PARENT_REPLY_NOT_EXIST.getMsg());
            }
            // 校验父级回复与评论的关联性
            if (!parentReply.getMessageId().equals(Long.valueOf(replyMessageForm.getMessageId()))) {
                return ResponseDTO.fail("父级回复与评论不匹配");
            }
            // 校验父级回复状态
            if (parentReply.getStatus() != NORMAL || parentReply.getIsDeleted() != 0) {
                return ResponseDTO.error(PARENT_REPLY_INVALID, PARENT_REPLY_INVALID.getMsg());
            }
            if (replyMessageForm.getToUid() == null) {
                replyMessageForm.setToUid(String.valueOf(parentReply.getFromUid()));
            }
            // 校验被回复人是否存在
            if (replyMessageForm.getToUid() != null) {
                User toUser = userMapper.selectById(replyMessageForm.getToUid());
                if (toUser == null) {
                    return ResponseDTO.fail("被回复用户不存在");
                }
            }
        }

        ProductMessageReplyEntity replyEntity = new ProductMessageReplyEntity();
        replyEntity.setMessageId(Long.valueOf(messageId))
                   .setParentId(parentId)
                   .setFromUid(userVO.getId())
                   .setFromName(userNickname)
                   .setFromAvatar(userVO.getAvatar())
                   .setContent(replyMessageForm.getContent())
                   .setStatus(NORMAL);

        // 只有楼中楼回复时才设置 toUid
        if (!parentId.equals(0L)) {
            String toUidStr = replyMessageForm.getToUid();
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

        int inserted = productMessageReplyMapper.insert(replyEntity);
        if(inserted == 0){
            return ResponseDTO.error(REPLY_MESSAGE_FAILED,REPLY_MESSAGE_FAILED.getMsg());
        }

        // 更新评价的回复数（只有直接回复评价时才增加回复数）
        if (parentId == 0L) {
            Long replyCount = messageEntity.getReplyCount();
            if (replyCount == null) {
                replyCount = 0L;
            }
            messageEntity.setReplyCount(replyCount + 1);
            int update = productMessageMapper.updateById(messageEntity);
            if (update <= 0) {
                return ResponseDTO.error(UPDATE_REPLY_COUNT_FAILED, UPDATE_REPLY_COUNT_FAILED.getMsg());
            }
        }

        return ResponseDTO.success("评论回复成功");
    }
}
