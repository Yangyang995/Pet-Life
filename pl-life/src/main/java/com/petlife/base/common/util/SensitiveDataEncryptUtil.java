package com.petlife.base.common.util;

import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.symmetric.SM4;

import java.io.UnsupportedEncodingException;

/**
 * 敏感信息加密解密工具类（基于国密SM4算法）
 * 适用于身份证号、手机号、姓名等敏感信息的加密存储与解密展示
 */
public class SensitiveDataEncryptUtil {

    // ************************ 注意事项 ************************
    // 1. 密钥必须为16位字符串，生产环境请勿硬编码！
    // 2. 建议从配置中心/密钥管理系统读取，且定期更换
    // 3. 示例密钥仅用于测试，实际使用时请生成随机16位密钥并严格保密
    private static final String SM4_KEY = "abcdef1234567890"; // 替换为你的16位密钥

    // 初始化SM4加密器（线程安全，全局单例）
    private static final SM4 sm4;

    static {
        try {
            sm4 = new SM4(SM4_KEY.getBytes(CharsetUtil.UTF_8));
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 加密敏感信息（可逆，SM4算法）
     * @param plainText 明文（如身份证号、手机号）
     * @return 加密后的16进制字符串，null/空返回null
     */
    public static String encrypt(String plainText) {
        if (StrUtil.isBlank(plainText)) {
            return null;
        }
        try {
            return sm4.encryptHex(plainText);
        } catch (Exception e) {
            throw new RuntimeException("敏感信息加密失败", e);
        }
    }

    /**
     * 解密敏感信息
     * @param cipherText 加密后的16进制字符串
     * @return 明文，null/空返回null
     */
    public static String decrypt(String cipherText) {
        if (StrUtil.isBlank(cipherText)) {
            return null;
        }
        try {
            return sm4.decryptStr(cipherText);
        } catch (Exception e) {
            throw new RuntimeException("敏感信息解密失败", e);
        }
    }

    /**
     * 身份证号脱敏（411402********6117）
     * @param idCard 身份证号（18位）
     * @return 脱敏后的字符串，非18位返回原字符串
     */
    public static String maskIdCard(String idCard) {
        if (StrUtil.isBlank(idCard) || idCard.length() != 18) {
            return idCard;
        }
        return idCard.replaceAll("(\\d{6})\\d{8}(\\d{4})", "$1********$2");
    }

    /**
     * 手机号脱敏（138****8888）
     * @param phone 手机号（11位）
     * @return 脱敏后的字符串，非11位返回原字符串
     */
    public static String maskPhone(String phone) {
        if (StrUtil.isBlank(phone) || phone.length() != 11) {
            return phone;
        }
        return phone.replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2");
    }

    /**
     * 姓名脱敏（张*三 / 李*）
     * @param realName 真实姓名
     * @return 脱敏后的字符串
     */
    public static String maskRealName(String realName) {
        if (StrUtil.isBlank(realName)) {
            return realName;
        }
        int length = realName.length();
        if (length == 1) {
            return realName;
        } else if (length == 2) {
            return realName.replaceAll("(.)(.)", "$1*");
        } else {
            // 超过2个字，中间全部替换为*
            return realName.replaceAll("(.)(.*)(.)", "$1" + StrUtil.repeat("*", length - 2) + "$3");
        }
    }
}