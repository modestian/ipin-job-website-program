package com.scu.ipin.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * 日期时间处理工具类
 */
public class DateUtil {
    // 常用日期格式
    public static final String PATTERN_YMD = "yyyy-MM-dd";
    public static final String PATTERN_YMD_HMS = "yyyy-MM-dd HH:mm:ss";
    public static final String PATTERN_HMS = "HH:mm:ss";

    private DateUtil() {} // 防止实例化

    /**
     * 将日期转换为指定格式的字符串
     * @param dateTime 日期对象
     * @param pattern 日期格式
     * @return 格式化后的日期字符串
     */
    public static String dateToString(LocalDateTime dateTime, String pattern) {
        if (dateTime == null || pattern == null || pattern.trim().isEmpty()) {
            return "";
        }
        return dateTime.format(DateTimeFormatter.ofPattern(pattern));
    }

    /**
     * 将字符串转换为日期对象
     * @param dateStr 日期字符串
     * @param pattern 日期格式
     * @return 日期对象
     */
    public static LocalDateTime stringToDateTime(String dateStr, String pattern) {
        if (dateStr == null || dateStr.trim().isEmpty() || pattern == null || pattern.trim().isEmpty()) {
            return null;
        }
        return LocalDateTime.parse(dateStr, DateTimeFormatter.ofPattern(pattern));
    }

    /**
     * 获取当前日期字符串（yyyy-MM-dd）
     * @return 当前日期字符串
     */
    public static String getCurrentDate() {
        return LocalDate.now().format(DateTimeFormatter.ofPattern(PATTERN_YMD));
    }

    /**
     * 获取当前时间字符串（yyyy-MM-dd HH:mm:ss）
     * @return 当前时间字符串
     */
    public static String getCurrentDateTime() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern(PATTERN_YMD_HMS));
    }
}
