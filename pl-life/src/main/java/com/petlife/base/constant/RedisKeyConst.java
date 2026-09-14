package com.petlife.base.constant;

/**
 * redis key 常量类
 * <p>
 * <p>

 */
public class RedisKeyConst {

    public static final String LOGIN_CODE_KEY = "login:code:";
    public static final Long LOGIN_CODE_TTL = 2L;
    public static final String LOGIN_USER_KEY = "login:token:";
    public static final Long LOGIN_USER_TTL = 60L;
    public static final String FOSTER_COUPON_KEY = "foster:coupon:";



    /*
     * token黑名单常量
     * */
    public static final String TOKEN_BLACKLIST_KEY = "token:blacklist:";

    /*
     * 产品评价缓存常量
     * */
    public static final String PRODUCT_REVIEW_KEY = "product:review:";
    public static final String PRODUCT_REVIEW_STATS_KEY = "product:review:stats:";
    public static final Long PRODUCT_REVIEW_TTL = 30L;



    //  点赞缓存key
    //给业务点赞的用户集合缓存记录key
    public static final String LIKE_BIZ_KEY_PREFIX = "likes:set:biz:";
    /* 业务点赞数量缓存记录key */
    public static final String  LIKES_COUNT_KEY_PREFIX = "likes:count:biz:";
}