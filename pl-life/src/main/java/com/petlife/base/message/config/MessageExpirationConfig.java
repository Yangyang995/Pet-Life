package com.petlife.base.message.config;

import com.petlife.base.message.constant.MessageTypeEnum;

/**
 * <p>
 * MessageExpirationConfig
 * </p>
 * 消息通知过期时间
 * @author han
 * @Date 2026/3/20 19:43
 */
public class MessageExpirationConfig {
    /*
    * 系统通知：普通/紧急-15days 重要-30days
    * 个人通知：60days
    * 活动通知：7days
    * 其他通知(缴费、安全、违法通知)：永久
    * */
    public static final int NORMAL_MESSAGE_EXPIRE_DAYS = 15; //普通/紧急 系统通知

    public static final int IMPORTANT_MESSAGE_EXPIRE_DAYS = 30; //重要系统通知

    public static final int PERSONAL_MESSAGE_EXPIRE_DAYS = 60; //个人通知

    public static final int IMPORTANT_PERSONAL_MESSAGE_EXPIRE_DAYS = 90; //重要个人通知

    public static final int ACTIVITY_MESSAGE_EXPIRE_DAYS = 7;  //活动通知

    public static final int IMPORTANT_ACTIVITY_MESSAGE_EXPIRE_DAYS = 30; //重要活动通知

    // 根据消息优先级设置过期时间
    public static int getMessageExpireDays(MessageTypeEnum messageType, Integer priority) {
        //其他通知 永久保存
        if (messageType == MessageTypeEnum.OTHER_NOTICE) {
            return -1; //永久
        }
        //系统通知
        else if(messageType == MessageTypeEnum.SYSTEM_NOTICE) {
            if(priority == 0 || priority == 2) return NORMAL_MESSAGE_EXPIRE_DAYS;
            else return IMPORTANT_MESSAGE_EXPIRE_DAYS;
        }
        //个人通知
        else if(messageType == MessageTypeEnum.PERSONAL_NOTICE) {
            if(priority == 0 || priority == 2) return PERSONAL_MESSAGE_EXPIRE_DAYS;
            else return IMPORTANT_PERSONAL_MESSAGE_EXPIRE_DAYS;
        }
        //活动通知
        else {
            if(priority == 0 || priority == 2) return ACTIVITY_MESSAGE_EXPIRE_DAYS;
            else return IMPORTANT_ACTIVITY_MESSAGE_EXPIRE_DAYS;
        }
    }
}
