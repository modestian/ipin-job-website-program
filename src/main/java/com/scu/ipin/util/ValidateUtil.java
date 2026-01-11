package com.scu.ipin.util;

import java.util.regex.Pattern;

/**
 * 数据验证工具类，用于验证常见数据格式
 */
public class ValidateUtil {
    // 邮箱正则Pattern
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[a-zA-Z0-9_-]+@[a-zA-Z0-9_-]+(\\.[a-zA-Z0-9_-]+)+$");
    // 手机号正则Pattern（简单匹配）
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");
    // 身份证号正则Pattern（18位）
    private static final Pattern ID_CARD_PATTERN = Pattern.compile("^[1-9]\\d{5}(18|19|20)\\d{2}((0[1-9])|(1[0-2]))(([0-2][1-9])|10|20|30|31)\\d{3}[0-9Xx]$");

    // 私有构造方法，防止实例化
    private ValidateUtil() {}

    /**
     * 验证邮箱格式
     * @param email 邮箱地址
     * @return 格式正确返回true，否则返回false
     */
    public static boolean isEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email).matches();
    }

    /**
     * 验证手机号格式
     * @param phone 手机号
     * @return 格式正确返回true，否则返回false
     */
    public static boolean isPhone(String phone) {
        return phone != null && PHONE_PATTERN.matcher(phone).matches();
    }

    /**
     * 验证身份证号格式
     * @param idCard 身份证号
     * @return 格式正确返回true，否则返回false
     */
    public static boolean isIdCard(String idCard) {
        return idCard != null && ID_CARD_PATTERN.matcher(idCard).matches();
    }

    /**
     * 验证字符串长度是否在指定范围内（包含边界）
     * @param str 待验证字符串
     * @param min 最小长度
     * @param max 最大长度
     * @return 在范围内返回true，否则返回false
     */
    public static boolean checkLength(String str, int min, int max) {
        if (str == null) {
            return false;
        }
        int realMin = Math.min(min, max);
        int realMax = Math.max(min, max);
        int length = str.length();
        return length >= realMin && length <= realMax;
    }
}
