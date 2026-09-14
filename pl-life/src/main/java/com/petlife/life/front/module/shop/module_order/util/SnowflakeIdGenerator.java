package com.petlife.life.front.module.shop.module_order.util;

/**
 * <p>
 * SnowflakeIdGenerator
 * </p>
 *  雪花算法工具类 → 生成电商唯一订单号
 * @author han
 * @Date 2026/4/2 14:33
 */
public class SnowflakeIdGenerator {

    // 起始时间戳 2025-01-01 00:00:00
    // 用于计算时间戳的偏移量
    private static final long START_TIMESTAMP = 1735689600000L;

    // 机器ID 5位（最多31台机器）
    private static final long WORKER_ID_BITS = 5L;
    private static final long MAX_WORKER_ID = ~(-1L << WORKER_ID_BITS);

    // 数据中心ID 5位 （最多31个数据中心）
    private static final long DATA_CENTER_ID_BITS = 5L;
    private static final long MAX_DATA_CENTER_ID = ~(-1L << DATA_CENTER_ID_BITS);

    // 序列号 12位 同一毫秒内可生成4096个ID
    private static final long SEQUENCE_BITS = 12L;

    // 移位偏移量
    private static final long WORKER_ID_SHIFT = SEQUENCE_BITS;
    private static final long DATA_CENTER_ID_SHIFT = SEQUENCE_BITS + WORKER_ID_BITS;
    private static final long TIMESTAMP_SHIFT = SEQUENCE_BITS + WORKER_ID_BITS + DATA_CENTER_ID_BITS;

    // 序列号掩码：0xFFF (4095)，用于保证序列号不超过 12 位
    private static final long SEQUENCE_MASK = ~(-1L << SEQUENCE_BITS);

    private final long workerId;
    private final long dataCenterId;
    private long lastTimestamp = -1L;
    private long sequence = 0L;

    public SnowflakeIdGenerator() {
        this(1, 1);   // 默认：数据中心 ID=1, 机器 ID=1
    }

    //初始化机器 ID 和数据中心 ID，确保在分布式环境中每台机器的 ID 唯一
    public SnowflakeIdGenerator(long workerId, long dataCenterId) {
        if (workerId > MAX_WORKER_ID || workerId < 0) {
            throw new IllegalArgumentException("机器ID错误");
        }
        if (dataCenterId > MAX_DATA_CENTER_ID || dataCenterId < 0) {
            throw new IllegalArgumentException("数据中心ID错误");
        }
        this.workerId = workerId;
        this.dataCenterId = dataCenterId;
    }

    // 生成唯一ID
    public synchronized long nextId() {
        long timestamp = System.currentTimeMillis();
        // ① 检查时间回拨（服务器时间被调慢）
        if (timestamp < lastTimestamp) {
            throw new RuntimeException("时间回拨，无法生成ID");
        }
        // ② 同一毫秒内的处理
        if (timestamp == lastTimestamp) {
            // 序列号自增，并用掩码保证不超出 12 位
            sequence = (sequence + 1) & SEQUENCE_MASK;
            // 如果序列号溢出（超过 4095），等待下一毫秒
            if (sequence == 0) {
                timestamp = tilNextMillis(lastTimestamp);
            }
        } else {
            // 不同毫秒，重置序列号为 0
            sequence = 0L;
        }

        lastTimestamp = timestamp;
        // ③ 拼接生成最终 ID
        return ((timestamp - START_TIMESTAMP) << TIMESTAMP_SHIFT)
                | (dataCenterId << DATA_CENTER_ID_SHIFT)
                | (workerId << WORKER_ID_SHIFT)
                | sequence;
    }

    // 等待下一毫秒，确保时间戳不回拨
    // 当同一毫秒内生成的 ID 超过 4096 个时，阻塞等待直到下一毫秒
    private long tilNextMillis(long lastTimestamp) {
        long timestamp = System.currentTimeMillis();
        while (timestamp <= lastTimestamp) {
            timestamp = System.currentTimeMillis();
        }
        return timestamp;
    }

    // 单例
    private static final SnowflakeIdGenerator INSTANCE = new SnowflakeIdGenerator();

    // 获取订单编号
    public static String getOrderNo() {
        return String.valueOf(INSTANCE.nextId());
    }

    /**
     * 生成指定快递公司前缀的24位快递单号
     *
     * @param companyPrefix 快递公司前缀（如：SF-顺丰、YTO-圆通、ZTO-中通等）
     * @return 24位快递单号
     */
    public static String getDeliverySn(String companyPrefix) {
        if (companyPrefix == null || companyPrefix.isEmpty()) {
            companyPrefix = "SF"; // 默认顺丰
        }

        // 计算需要生成的随机数位数
        String timestamp = java.time.LocalDateTime.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));

        int prefixLength = companyPrefix.length();
        int timestampLength = timestamp.length();
        int remainingLength = 24 - prefixLength - timestampLength;

        // 生成随机数部分
        StringBuilder randomPart = new StringBuilder();
        for (int i = 0; i < remainingLength; i++) {
            randomPart.append((int) (Math.random() * 10));
        }

        return companyPrefix + timestamp + randomPart.toString();
    }

}
