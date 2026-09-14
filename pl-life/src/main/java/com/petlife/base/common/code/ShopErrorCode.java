package com.petlife.base.common.code;

import lombok.AllArgsConstructor;
import lombok.Getter;


/*
* 电商错误码类
* */
@Getter
@AllArgsConstructor
public enum ShopErrorCode implements ErrorCode{



/*
* 商铺模块 60000-60999
* */
    SHOP_NOT_EXIST(60000, "店铺不存在"),
    SHOP_STATUS_ERROR(60001, "店铺状态异常"),
    SHOP_NOT_EXIST_OR_USER_NOT_MATCH(60002, "店铺不存在或用户不匹配"),
    SHOP_APPLY_FAILED(60003, "店铺申请失败"),
    SHOP_INFO_UPDATE_FAILED(60004, "店铺信息更新失败"),
    SHOP_DELETE_FAILED(60005, "店铺删除失败"),
    USER_HAS_SHOP(60006, "用户已拥有店铺，不可再申请店铺"),
    USER_HAS_SHOP_ADD_APPLY(60007, "用户已提交店铺添加申请，不可再进行申请"),
    BUSINESS_LICENSE_NOT_EMPTY(60008, "企业店铺的运营执照不能为空"),
    USER_HAS_SHOP_UPDATE_APPLY(60009, "用户已提交店铺信息更新申请，不可再进行申请"),
    SHOP_INFO_UPDATE_APPLY_FAILED(60010, "店铺信息更新申请失败"),
    SHOP_CLOSE_FAILED(60011, "店铺关闭失败"),
    SHOP_FREEZE_DAYS_ERROR(60012, "自定义冻结天数必须大于0"),
    SHOP_FREEZE_FAILED(60013, "店铺冻结失败"),
    SHOP_FREEZE_INSERT_FAILED(60014, "店铺冻结记录插入失败"),
    SHOP_UNFREEZE_FAILED(60015, "店铺解冻失败"),
    SHOP_UNFREEZE_INSERT_FAILED(60016, "店铺解冻记录插入失败"),
    SHOP_OPEN_FAILED (60016, "店铺开启失败"),


/*
* 商品模块 61000-61999
* */
    PRODUCT_ADD_FAILED(61000, "商品添加失败"),
    PRODUCT_NOT_EXIST(61001, "商品不存在"),
    PRODUCT_UPDATE_FAILED(61002, "商品更新失败"),
    PRODUCT_ERROR_STATUS(61003, "商品状态异常"),
    PRODUCT_REMOVE_FAILED(61004, "商品删除失败"),
    NO_PRODUCTS_TO_REMOVE(61005, "没有可删除的商品"),
    PRODUCT_NOT_BELONG_TO_SHOP(61006, "商品不属于该店铺"),
    PRODUCT_SHELVES_UPDATE_FAILED(61007, "商品上下架更新失败"),
    PRODUCT_STATUS_CHANGE_NOT_ALLOWED(61008, "商品状态变更不允许"),
    PRODUCT_SHELVES_UPDATE_FAILED_BATCH(61009, "批量商品上下架更新失败"),
    USER_HAS_PRODUCT_UPDATE_APPLY(61010, "用户已提交该商品信息更新申请，不可再进行申请"),
    PRODUCT_UNBAN_FAILED(61011, "商品解封失败"),
    PRODUCT_BAN_FAILED(61012, "商品封禁失败"),

/*
* sku模块 62000-62999
* */
    SKU_ADD_FAILED(62000, "SKU添加失败"),
    SKU_UPDATE_FAILED(62001, "SKU更新失败"),
    SKU_ERROR_STATUS(62002, "sku状态异常"),
    SKU_SN_REPEAT(62003, "SKU编号重复"),
    SKU_NOT_FOUND(62004, "SKU不存在"),
    SKU_SHELVES_UPDATE_FAILED(62005,"sku上下架更新失败"),
    SKU_SHELVES_UPDATE_FAILED_BATCH(62006,"批量sku上下架更新失败"),
    SKU_DELETE_FAILED(62007,"sku删除失败"),
    USER_HAS_SKU_UPDATE_APPLY(62008,"用户已提交该sku信息更新申请，不可再进行申请"),
    SKU_STOCK_NOT_ENOUGH(62009,"库存不足"),



/*
* 商品类型  64000-64499
* */
    TYPE_NOT_EXIST(64000, "商品类型不存在"),


/*
* 购物车 64500-65000
* */
    OVER_MAX_CART(64500,"购物车中的商品数量不能超过99"),
    OVER_MAX_CART_ITEM(64501,"单个商品在购物车中的购买数量不能超过99"),
    GET_CART_LIST_FAILED(64502,"获取购物车列表失败"),
    GET_CART_ITEM_FAILED(64503,"获取购物车商品失败"),
    CART_ITEM_INVALID(64504,"购物车商品已失效"),
    QUANTITY_INVALID(64505,"购买数量无效"),
    UPDATE_CART_QUANTITY_FAILED(64506,"更新购物车商品数量失败"),
    PRICE_CHANGED(64507,"商品价格已改变"),
    REMOVE_CART_ITEM_FAILED(64508,"移除购物车商品失败"),
    NO_CART_ITEM_TO_REMOVE(64509,"没有可删除的购物车项目"),
    NO_ITEM_IN_YOUR_CART(64510,"您的购物车中没有任何物品"),
    CLEAR_CART_FAILED(64511,"清空购物车失败"),
    CART_ITEM_HAS_BEEN_DELETED(64512,"该条目已经被删除"),
    SELECT_CART_ITEM_FAILED(64513,"选择购物车项目失败"),
    SELECT_ALL_CART_ITEMS_FAILED(64514,"全选购物车项目失败"),
    UNSELECT_CART_ITEM_FAILED(64515,"取消选择购物车项目失败"),
    UNSELECT_ALL_CART_ITEMS_FAILED(64516,"取消选择所有购物车项目失败"),

    /*
    * 商品评论/商品订单评论 65500-65999
    * */
    STAR_SCORE_INVALID(65500, "星星评分无效"),
    COMMENT_CONTENT_IS_EMPTY(65001,"评价正文不能为空"),
    COMMENT_PUBLISH_FAILED(65002,"评价发布失败"),
    COMMENT_NOT_EXIST(65003,"评价不存在"),
    COMMENT_STATUS_INVALID(65004,"评价状态异常"),
    COMMENT_APPEND_FAILED(65005,"追评发布失败"),
    MY_COMMENT_STATUS_IS_EMPTY(65006,"我的评价状态不能为空"),
    INVALID_COMMENT_STATUS(65007,"无效的评价状态"),
    UPDATE_COMMENT_FAILED(65008,"评价更新失败"),
    DELETE_COMMENT_FAILED(65009,"评价删除失败"),

    LIKE_COMMENT_FAILED(65010,"评价点赞失败"),
    HAVE_LIKED_COMMENT(65011,"您已点赞过此评价"),
    CANCEL_LIKE_COMMENT_FAILED(65012,"取消点赞评价失败"),
    HAVE_NOT_LIKED_COMMENT(65013,"您还未点赞"),



    REPLY_COMMENT_FAILED(65014,"评价回复失败"),
    UPDATE_REPLY_COUNT_FAILED(65015,"更新回复数失败"),
    REPLY_RECORD_NOT_EXIST(65016,"回复记录不存在"),
    ONLY_SHOP_CAN_DELETE_REPLY(65017,"只能删除商家回复"),
    DELETE_REPLY_FAILED(65018,"回复删除失败"),
    REPLY_CONTENT_EMPTY(65019,"回复内容不能为空"),
    PARENT_REPLY_NOT_EXIST(65020,"父级回复不存在"),
    PARENT_REPLY_INVALID(65021,"父级回复已失效"),

    ORDER_ITEM_COMMENTED(65022,"您已对该订单项评价过"),
    LIKE_TYPE_EMPTY(65023,"点赞类型不能为空"),
    LIKE_TYPE_INVALID(65024,"点赞类型无效"),
    COMMENT_REPLY_NOT_EXIST(65025,"评价回复(评论)不存在"),
    LIKE_REPLY_STATUS_INVALID(65026,"该回复状态不允许点赞"),
    HAVE_LIKED_REPLY(65027,"您已点赞过此回复"),
    LIKE_REPLY_FAILED(65028,"回复点赞失败"),
    ONLY_SHOP_CAN_VIEW_COMMENT_LIST(65029,"只有商家才能查看店铺评价列表"),

    PRODUCT_COMMENT_PUBLISH_FAILED(65030,"商品评论发布失败"),
    USER_NO_PERMISSION_TO_DELETE_MESSAGE(65031,"用户无权限删除此留言"),
    HAS_REPLY_MESSAGE(65032,"已有回复的留言不能删除"),
    MESSAGE_DELETE_FAILED(65033,"留言删除失败"),
    MESSAGE_NOT_EXIST(65034,"留言不存在"),
    REPLY_MESSAGE_FAILED(65035,"留言回复失败"),
    MESSAGE_HAS_DELETED(65036,"留言已被删除，不能回复"),
    MESSAGE_REPLY_NOT_EXIST(65037,"留言回复不存在"),


    /*
    * 商品订单   66000-66399
    * */
    ORDER_ITEM_NOT_EXIST(66000, "订单项不存在"),
    ORDER_ITEM_CREATE_FAILED(66001, "订单项创建失败"),


    ORDER_NOT_EXIST(66200, "订单不存在"),
    PURCHASE_TYPE_EMPTY(66201,"购买类型不能为空"),
    CART_ITEMS_EMPTY(66202,"购物车商品不能为空"),
    PURCHASE_TYPE_INVALID(66203,"购买类型无效"),
    CART_ITEMS_NOT_EXIST(66204,"购物车中不存在商品"),
    QUANTITY_EXCEEDS_STOCK(66205,"购买数量超过库存"),
    ORDER_CREATE_FAILED(66206,"订单创建失败"),
    PAYMENT_FAILED(66207,"支付失败，请重试"),
    ORDER_STATUS_UPDATE_FAILED(66208,"订单状态更新失败"),
    BALANCE_NOT_ENOUGH(66209,"余额不足"),
    BALANCE_DEDUCT_FAILED(66210,"余额扣减失败，请重试"),
    ORDER_QUERY_FAILED(66211,"订单查询失败"),
    ORDER_CANCEL_FAILED(66212,"订单取消失败，请重试"),
    NO_CANCELABLE_ORDER(66213,"没有可取消的订单或取消失败"),
    ORDER_STATUS_ERROR(66214,"订单状态异常"),
    ORDER_DELIVERY_FAILED(66215,"订单发货失败"),
    ORDER_RECEIVE_FAILED(66216,"确认收货失败，请重试"),
    ORDER_STATUS_NOT_ALLOW_REFUNDING(66217,"订单状态不允许退款"),
    CREATE_REFUND_FAILED(66218,"创建退款单失败"),
    REFUND_NOT_EXIST (66219,"退款单不存在"),


    /*
    * 用户收货地址 66400-66499
    * */
    DETAIL_ADDRESS_EMPTY(66400, "详细地址不能为空"),
    OVER_MAX_ADDRESS(66401, "最多可以添加 50 个收货地址"),
    ADDRESS_ADD_FAILED(66402, "地址添加失败"),
    ADDRESS_NOT_EXIST(66403, "地址不存在"),
    ADDRESS_DELETE_FAILED(66404, "地址删除失败"),
    ADDRESS_UPDATE_FAILED(66405, "地址修改失败"),
    DEFAULT_ADDRESS_NOT_EXIST(66406, "默认地址不存在"),
    DEFAULT_ADDRESS_ALREADY_SET(66407, "当前地址已是默认地址(不能重复设置默认地址)"),
    DEFAULT_ADDRESS_SET_FAILED(66408, "设置默认地址失败"),
    DEFAULT_ADDRESS_CANCEL_FAILED(66409, "取消默认地址失败"),
    NO_DEFAULT_ADDRESS(66410, "您当前还没有默认地址"),

    /*
    * 商铺优惠券 66500-66599
    * */
    CREATE_COUPON_FAILED(66500, "创建优惠券失败"),
    COUPON_NOT_EXIST(66501, "优惠券不存在"),
    COUPON_NO_PERMISSION_TO_UPDATE(66502, "无权限修改该优惠券"),
    COUPON_UPDATE_FAILED(66503, "优惠券更新失败"),
    COUPON_EXPIRED(66504, "优惠券已过期，无法启用"),
    COUPON_NOT_YET_EFFECTIVE(66505, "优惠券未到生效时间，未到生效时间"),
    COUPON_NOT_ENOUGH_COUNT(66506, "优惠券已领完，无法启用"),
    COUPON_STATUS_UPDATE_FAILED(66507, "优惠券状态更新失败"),
    COUPON_NO_PERMISSION_TO_DELETE(66508, "无权限删除该优惠券"),
    COUPON_DELETE_FAILED(66509, "优惠券删除失败"),
    COUPON_DELETED(66510, "优惠券已下架，无法领取"),
    COUPON_NOT_ENABLED(66511, "优惠券已禁用，无法领取"),
    COUPON_NOT_YET_EFFECTIVE_YET(66512, "优惠券未到生效时间，暂时无法领取"),
    COUPON_EXPIRED_YET(66513, "优惠券已过期，无法领取"),
    COUPON_NOT_ENOUGH_COUNT_YET(66514, "优惠券已领完，无法领取"),
    COUPON_RECEIVE_FAILED(66515, "领取优惠券失败，请稍后重试"),


    /*
     * 电商后台 63000-63999
     * */
    AUDIT_RECORD_NOT_EXIT(63001, "审核记录不存在"),
    AUDIT_TYPE_MISMATCH(63002, "审核类型不匹配"),


    ;
    private final int code;
    private final String msg;
    private final String level;

    ShopErrorCode(int code, String msg) {
        this.code = code;
        this.msg = msg;
        this.level = LEVEL_SHOP;
    }
    @Override
    public String getLevel() {
        return level;
    }
    @Override
    public int getCode() {
        return code;
    }
    @Override
    public String getMsg() {
        return msg;
    }

}





