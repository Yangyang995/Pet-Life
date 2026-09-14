package com.petlife.base.common.util;

import java.util.regex.Pattern;

/**
 * <p>
 * PasswordValidator
 * </p>
 *
 * @author han
 * @since 2025/7/23
 */
/*
* 密码验证器
* */
public class PasswordValidator {

        /**
         * 验证密码是否符合格式要求
         * @param password 待验证的密码
         * @param minLength 最小长度
         * @param maxLength 最大长度
         * @param requireUppercase 是否需要包含大写字母
         * @param requireLowercase 是否需要包含小写字母
         * @param requireDigit 是否需要包含数字
         * @param requireSpecialChar 是否需要包含特殊字符
         * @return 验证结果，包含是否通过及错误信息
         */
        public static ValidationResult validate(String password, int minLength, int maxLength,
                                                boolean requireUppercase, boolean requireLowercase,
                                                boolean requireDigit, boolean requireSpecialChar) {
            if (password == null || password.isEmpty()) {
                return new ValidationResult(false, "密码不能为空");
            }

            // 长度验证
            if (password.length() < minLength) {
                return new ValidationResult(false, "密码长度不能少于" + minLength + "位");
            }
            if (password.length() > maxLength) {
                return new ValidationResult(false, "密码长度不能超过" + maxLength + "位");
            }

            // 字符类型验证
            if (requireUppercase && !containsUppercase(password)) {
                return new ValidationResult(false, "密码必须包含大写字母");
            }

            if (requireLowercase && !containsLowercase(password)) {
                return new ValidationResult(false, "密码必须包含小写字母");
            }

            if (requireDigit && !containsDigit(password)) {
                return new ValidationResult(false, "密码必须包含数字");
            }

            if (requireSpecialChar && !containsSpecialChar(password)) {
                return new ValidationResult(false, "密码必须包含特殊字符");
            }

            return new ValidationResult(true, null);
        }

        private static boolean containsUppercase(String password) {
            return Pattern.compile("[A-Z]").matcher(password).find();
        }

        private static boolean containsLowercase(String password) {
            return Pattern.compile("[a-z]").matcher(password).find();
        }

        private static boolean containsDigit(String password) {
            return Pattern.compile("\\d").matcher(password).find();
        }

        private static boolean containsSpecialChar(String password) {
            // 定义特殊字符范围：!@#$%^&*()-_=+[]{}|;:'",.<>/?
            return Pattern.compile("[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?]").matcher(password).find();
        }

        /**
         * 验证结果类
         */
        public static class ValidationResult {
            private final boolean isValid;
            private final String errorMessage;

            public ValidationResult(boolean isValid, String errorMessage) {
                this.isValid = isValid;
                this.errorMessage = errorMessage;
            }

            public boolean isValid() {
                return isValid;
            }

            public String getErrorMessage() {
                return errorMessage;
            }

        }
}
