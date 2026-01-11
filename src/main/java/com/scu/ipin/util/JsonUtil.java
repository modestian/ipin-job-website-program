package com.scu.ipin.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;

/**
 * JSON工具类，用于Java对象与JSON字符串的相互转换
 */
public class JsonUtil {
    // 创建Jackson的ObjectMapper实例（线程安全）
    private static final ObjectMapper objectMapper = new ObjectMapper();

    // 私有构造方法，防止实例化
    private JsonUtil() {}

    /**
     * 将Java对象转换为JSON字符串
     * @param obj 要转换的Java对象
     * @return JSON格式字符串，转换失败返回null
     */
    public static String toJsonQuietly(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 将Java对象转换为JSON字符串
     * @param obj 要转换的Java对象
     * @return JSON格式字符串
     * @throws JsonProcessingException 转换异常
     */
    public static String toJson(Object obj) throws JsonProcessingException {
        return objectMapper.writeValueAsString(obj);
    }

    /**
     * 将JSON字符串转换为指定类型的Java对象
     * @param json JSON字符串
     * @param clazz 目标对象类型
     * @return 转换后的Java对象，转换失败返回null
     */
    public static <T> T fromJsonQuietly(String json, Class<T> clazz) {
        try {
            return objectMapper.readValue(json, clazz);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 将JSON字符串转换为指定类型的Java对象
     * @param json JSON字符串
     * @param clazz 目标对象类型
     * @return 转换后的Java对象
     * @throws IOException 转换异常
     */
    public static <T> T fromJson(String json, Class<T> clazz) throws IOException {
        return objectMapper.readValue(json, clazz);
    }

    /**
     * 获取ObjectMapper实例（用于复杂JSON处理）
     * @return ObjectMapper实例
     */
    public static ObjectMapper getObjectMapper() {
        return objectMapper;
    }
}
