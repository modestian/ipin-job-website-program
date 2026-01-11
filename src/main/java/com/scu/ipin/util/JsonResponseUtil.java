package com.scu.ipin.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import java.io.PrintWriter;
import javax.servlet.http.HttpServletResponse;
import java.util.HashMap;
import java.util.Map;

/**
 * JSON响应封装工具类，用于统一API响应格式
 */
public class JsonResponseUtil {

    // 私有构造方法，防止实例化
    private JsonResponseUtil() {}

    /**
     * 构建成功响应
     * @param data 响应数据
     * @return 封装后的响应对象
     */
    public static JsonResponse success(Object data) {
        return new JsonResponse(200, "操作成功", data);
    }

    /**
     * 构建成功响应（无数据）
     * @return 封装后的响应对象
     */
    public static JsonResponse success() {
        return success(null);
    }

    /**
     * 构建成功响应（自定义消息）
     * @param message 响应消息
     * @param data 响应数据
     * @return 封装后的响应对象
     */
    public static JsonResponse success(String message, Object data) {
        return new JsonResponse(200, message, data);
    }

    /**
     * 构建错误响应
     * @param code 错误码
     * @param message 错误消息
     * @return 封装后的响应对象
     */
    public static JsonResponse error(int code, String message) {
        return new JsonResponse(code, message, null);
    }

    /**
     * 构建错误响应（默认500错误码）
     * @param message 错误消息
     * @return 封装后的响应对象
     */
    public static JsonResponse error(String message) {
        return error(500, message);
    }

    /**
     * 直接向客户端输出JSON响应
     * @param response HttpServletResponse对象
     * @param jsonResponse 封装的响应对象
     */
    public static void writeResponse(HttpServletResponse response, JsonResponse jsonResponse) {
        try {
            // 设置响应类型和编码
            response.setContentType("application/json;charset=UTF-8");
            response.setCharacterEncoding("UTF-8");

            // 获取输出流
            PrintWriter out = response.getWriter();

            // 构造带success字段的Map
            Map<String, Object> result = new HashMap<>();
            result.put("success", jsonResponse.getCode() == 200);
            result.put("code", jsonResponse.getCode());
            result.put("message", jsonResponse.getMessage());
            result.put("data", jsonResponse.getData());
            result.put("timestamp", jsonResponse.getTimestamp());

            // 转换为JSON并输出
            out.write(JsonUtil.toJson(result));
            out.flush();
            out.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 快捷输出成功响应
     * @param response HttpServletResponse对象
     * @param data 响应数据
     */
    public static void writeSuccess(HttpServletResponse response, Object data) {
        writeResponse(response, success(data));
    }

    /**
     * 快捷输出错误响应
     * @param response HttpServletResponse对象
     * @param code 错误码
     * @param message 错误消息
     */
    public static void writeError(HttpServletResponse response, int code, String message) {
        writeResponse(response, error(code, message));
    }

    /**
     * JSON响应实体类
     */
    public static class JsonResponse {
        private int code;          // 状态码：200表示成功，其他表示错误
        private String message;    // 响应消息
        private Object data;       // 响应数据
        private long timestamp;    // 响应时间戳

        public JsonResponse(int code, String message, Object data) {
            this.code = code;
            this.message = message;
            this.data = data;
            this.timestamp = System.currentTimeMillis();
        }

        // Getter和Setter方法
        public int getCode() {
            return code;
        }

        public void setCode(int code) {
            this.code = code;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public Object getData() {
            return data;
        }

        public void setData(Object data) {
            this.data = data;
        }

        public long getTimestamp() {
            return timestamp;
        }

        public void setTimestamp(long timestamp) {
            this.timestamp = timestamp;
        }
    }
}
