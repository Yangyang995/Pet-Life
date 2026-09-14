package com.petlife.life.front.module.shop.module_market.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

/**
 * <p>
 * CouponCodeGenerator
 * </p>
 * 优惠券编号生成器
 * @author han
 * @Date 2026/3/28
 */
public class CouponCodeGenerator {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    /**
     * 生成优惠券编号
     * 格式：CPN + yyyyMMdd + 6位随机数 + 4位校验码
     * 示例：CPN20260328123456ABCD
     */
    public static String generateCouponCode() {
        // 前缀
        String prefix = "CPN";

        // 日期部分（8位）
        String dateStr = LocalDateTime.now().format(DATE_FORMATTER);

        // 随机数部分（6位）
        int randomNum = ThreadLocalRandom.current().nextInt(100000, 999999);
        String randomStr = String.format("%06d", randomNum);

        // 生成校验码（4位）
        String checkCode = generateCheckCode(prefix + dateStr + randomStr);

        return prefix + dateStr + randomStr + checkCode;
    }

    /**
     * 生成校验码（简单哈希算法）
     */
    private static String generateCheckCode(String source) {
        int hash = source.hashCode();
        // 取绝对值后转为16进制，取前4位
        String hex = Integer.toHexString(Math.abs(hash)).toUpperCase();
        return hex.length() >= 4 ? hex.substring(0, 4) : String.format("%04d", Math.abs(hash) % 10000);
    }
}
