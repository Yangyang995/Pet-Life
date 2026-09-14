package com.petlife.life.front.module.travel.domain.enums;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * 旅游酒店订单状态（与 t_product_order.status 一致）
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TravelOrderStatus {

    public static final int UNPAID = 0;
    public static final int PAID = 1;
    public static final int CANCELLED = 2;
    public static final int COMPLETED = 3;
}
