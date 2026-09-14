package com.petlife.base.common.code;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum MessageErrorCode implements ErrorCode {

/*
* 站内消息 31000
* */
    MESSAGE_NOT_EXIST(31000, "消息不存在"),
    MESSAGE_SEND_FAILED(31001, "消息发送失败"),
    MESSAGE_SEND_ERROR(31002, "消息发送错误"),
    MESSAGE_SEND_TIMEOUT(31003, "消息发送超时"),
    BATCH_MESSAGE_SEND_FAILED(31004,"批量发送消息失败"),
    GET_USER_MESSAGES_FAILED(31005,"获取用户消息失败"),
    MARK_AS_READ_FAILED(31006,"标记消息为已读失败"),
    GET_UNREAD_COUNT_FAILED(31007,"获取未读消息数量失败"),
    MESSAGE_DELETE_FAILED(31008,"删除消息失败"),
    MESSAGE_HAS_BEEN_DELETED(31009,"消息已删除"),
    MARK_ALL_AS_READ_FAILED(31010,"标记所有消息为已读失败"),
    MESSAGE_HAS_BEEN_READ(31011,"消息已读"),
    SEND_BROADCAST_MESSAGE_FAILED(31012,"发送广播消息失败"),
    ADMIN_RECALL_FAILED(31013,"管理员撤回消息失败"),
    MESSAGE_TIMEOUT_RECALL_FAILED(31014,"消息超时撤回失败"),




    ;
    private final int code;
    private final String msg;
    private final String level;

    MessageErrorCode(int code, String msg) {
        this.code = code;
        this.msg = msg;
        this.level = LEVEL_MESSAGE;
    }
}
