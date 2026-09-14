package com.petlife.base.common.util;

import cn.hutool.core.util.StrUtil;

/**
 * <p>
 * RegexUtils 正则校验工具类
 * 提供手机号、邮箱、验证码等格式校验方法
 * </p>
 *
 * @author han
 * @since 2025/7/21
 */
public class RegexUtils {
    /**
     * 是否是无效手机格式
     * @param phone 要校验的手机号
     * @return true:符合，false：不符合
     */
    public static boolean isPhoneInvalid(String phone){
        return mismatch(phone, RegexPatterns.PHONE_REGEX);
    }
    /**
     * 是否是无效邮箱格式
     * @param email 要校验的邮箱
     * @return true:符合，false：不符合
     */
    public static boolean isEmailInvalid(String email){
        return mismatch(email, RegexPatterns.EMAIL_REGEX);
    }

    /**
     * 是否是无效验证码格式
     * @param code 要校验的验证码
     * @return true:符合，false：不符合
     */
    public static boolean isCodeInvalid(String code){
        return mismatch(code, RegexPatterns.VERIFY_CODE_REGEX);
    }

    /**
     * 校验账号格式是否正确
     * @param account 要校验的账号
     * @return true:符合，false：不符合
     */
     public static boolean isAccountInvalid(String account){
         return mismatch(account,RegexPatterns.ACCOUNT_REGEX);
     }

    /**
     * 校验身份证号格式是否正确
     * @param idCard 要校验的身份证号
     * @return true:符合，false：不符合
     */
      public static boolean isIdCardInvalid(String idCard){
          return mismatch(idCard,RegexPatterns.ID_CARD_REGEX);
      }


    // 校验是否不符合正则格式
    private static boolean mismatch(String str, String regex){
        if (StrUtil.isBlank(str)) {
            return true;
        }
        return !str.matches(regex);
    }
}
