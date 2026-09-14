-- 产品评价表（支持多级评价、删除、恢复、追加评价功能）
CREATE TABLE IF NOT EXISTS t_product_review (
    id              BIGINT         NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    order_id        BIGINT         NOT NULL COMMENT '订单ID',
    product_id      BIGINT         NULL COMMENT '产品ID',
    type_id         TINYINT        NOT NULL COMMENT '类型ID 1: 酒店 2: 景区',
    user_id         BIGINT         NOT NULL COMMENT '用户ID',
    parent_id       BIGINT         NULL COMMENT '父评价ID，用于追加评价，NULL表示主评价',
    rating          TINYINT        NOT NULL COMMENT '评分 1-5星',
    content         VARCHAR(1000)  NULL COMMENT '评价内容',
    images          VARCHAR(2000)  NULL COMMENT '评价图片，多个用逗号分隔',
    merchant_reply  VARCHAR(1000)  NULL COMMENT '商家回复',
    is_deleted      TINYINT(1)     NOT NULL DEFAULT 0 COMMENT '是否删除 0-正常 1-已删除',
    create_time     DATETIME       DEFAULT CURRENT_TIMESTAMP NULL COMMENT '创建时间',
    update_time     DATETIME       NULL COMMENT '更新时间',
    KEY idx_order_id (order_id),
    KEY idx_product_id (product_id),
    KEY idx_user_id (user_id),
    KEY idx_parent_id (parent_id),
    KEY idx_is_deleted (is_deleted),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='产品评价表';