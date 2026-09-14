-- 与线上一致：t_product_order（酒店/景区订单共用）
CREATE TABLE IF NOT EXISTS t_product_order (
    id              BIGINT         NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    product_id      BIGINT         NULL COMMENT '产品id：酒店存房型ID；景区存 t_product.id',
    user_id         BIGINT         NULL COMMENT '用户id',
    order_no        VARCHAR(255)   NOT NULL COMMENT '订单编号',
    product_count   INT            NOT NULL COMMENT '购买数量/房间数量',
    person_num      INT            NULL COMMENT '人数',
    user_note       VARCHAR(255)   NULL COMMENT '用户备注',
    check_in_time   DATETIME       NULL COMMENT '入住/开始时间',
    check_out_time  DATETIME       NULL COMMENT '离店/结束时间',
    has_pet         TINYINT(1)     NULL COMMENT '是否携带宠物',
    total_amount    DECIMAL(10, 2) NULL COMMENT '金额',
    discount_amount DECIMAL(10, 2) NULL COMMENT '优惠金额',
    actual_amount   DECIMAL(10, 2) NULL COMMENT '实付金额',
    status          TINYINT        NULL COMMENT '0待支付 1已支付 2已取消 3已完成',
    expire_time     DATETIME       NULL COMMENT '过期时间',
    pay_time        DATETIME       NULL COMMENT '支付时间',
    create_time     DATETIME       DEFAULT CURRENT_TIMESTAMP NULL COMMENT '创建时间',
    update_time     DATETIME       NULL COMMENT '更新时间',
    UNIQUE KEY uk_order_no (order_no),
    KEY idx_user_status (user_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
