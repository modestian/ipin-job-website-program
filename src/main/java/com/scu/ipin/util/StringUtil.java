package com.scu.ipin.util;

import java.util.regex.Pattern;

/**
 * 字符串处理工具类
 */
public class StringUtil {
    // 预编译HTML标签Pattern
    private static final Pattern HTML_TAG_PATTERN = Pattern.compile("<[^>]+>");

    // 私有构造方法，防止实例化
    private StringUtil() {}

    /**
     * 判断字符串是否为空
     * @param str 待判断字符串
     * @return 为空返回true，否则返回false
     */
    public static boolean isEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }

    /**
     * 判断字符串是否不为空
     * @param str 待判断字符串
     * @return 不为空返回true，否则返回false
     */
    public static boolean isNotEmpty(String str) {
        return !isEmpty(str);
    }

    /**
     * 检查字符串是否匹配正则表达式
     * @param str 待检查字符串
     * @param regex 正则表达式
     * @return 匹配返回true，否则返回false
     */
    public static boolean matches(String str, String regex) {
        return isNotEmpty(str) && isNotEmpty(regex) && Pattern.matches(regex, str);
    }

    /**
     * 过滤HTML标签
     * @param html 包含HTML标签的字符串
     * @return 过滤后的字符串
     */
    public static String filterHtmlTags(String html) {
        if (isEmpty(html)) {
            return "";
        }
        return HTML_TAG_PATTERN.matcher(html).replaceAll("");
    }
}
