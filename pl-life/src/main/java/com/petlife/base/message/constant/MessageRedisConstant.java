package com.petlife.base.message.constant;

/**
 * <p>
 * MessageResdisConstant
 * </p>
 *
 * @author han
 * @since 2025/12/1
 */
public class MessageRedisConstant {

    //单播消息key
    public static final String UNICAST_MESSAGE_KEY = "unicast:msg:id:";

    //用户消息队列key
    public static final String USER_MESSAGE_QUEUE_KEY = "user:msg:queue:";
    //消息撤回key
    public static final String MESSAGE_RECALL_KEY = "msg:recall:";
    //广播消息key
    public static final String BROADCAST_MESSAGE_KEY = "broadcast:msg:id:";

    public static final String MESSAGE_QUEUE_KEY = "msg:list:";

    public static final String UNREAD_MESSAGE_COUNT_KEY = "msg:unread:count:";



}
