-- 景区可售卖/可预约服务项（关联 t_product.id，分类为「景点」）
CREATE TABLE IF NOT EXISTS t_scenic_service (
    id            BIGINT        NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    product_id    BIGINT        NOT NULL COMMENT '景区产品ID -> t_product.id',
    service_code  VARCHAR(64)   NOT NULL COMMENT '服务编码，如同门票/讲解/停车',
    service_name  VARCHAR(128)  NOT NULL COMMENT '服务名称',
    description   VARCHAR(512)  NULL,
    price         DECIMAL(10, 2) NOT NULL DEFAULT 0 COMMENT '标价',
    unit          TINYINT       NULL COMMENT '1次 2人 3天等',
    status        TINYINT       NOT NULL DEFAULT 1 COMMENT '1上架 -1下架',
    sort_order    INT           NOT NULL DEFAULT 0,
    create_time   DATETIME      DEFAULT CURRENT_TIMESTAMP,
    update_time   DATETIME      NULL ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_product_code (product_id, service_code),
    KEY idx_product (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='景区可提供服务';
