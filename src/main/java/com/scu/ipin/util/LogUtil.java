package com.scu.ipin.util;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 日志工具类，用于记录系统运行日志
 */
public class LogUtil {
    private static final String LOG_DIR = "logs/";
    private static final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    private static final SimpleDateFormat fileSdf = new SimpleDateFormat("yyyy-MM-dd");

    // 私有构造方法，防止实例化
    private LogUtil() {}

    /**
     * 记录信息日志
     * @param message 日志信息
     */
    public static void info(String message) {
        writeLog("INFO", message);
    }

    /**
     * 记录调试日志
     * @param message 调试信息
     */
    public static void debug(String message) {
        writeLog("DEBUG", message);
    }

    /**
     * 记录警告日志
     * @param message 警告信息
     */
    public static void warn(String message) {
        writeLog("WARN", message);
    }

    /**
     * 记录错误日志
     * @param message 错误信息
     * @param e 异常对象
     */
    public static void error(String message, Exception e) {
        StringBuilder sb = new StringBuilder();
        sb.append(message).append("\n");
        if (e != null) {
            sb.append(getStackTrace(e));
        }
        writeLog("ERROR", sb.toString());
    }

    /**
     * 获取异常堆栈信息为字符串
     * @param e 异常对象
     * @return 堆栈字符串
     */
    public static String getStackTrace(Throwable e) {
        if (e == null) return "";
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        e.printStackTrace(pw);
        return sw.toString();
    }

    /**
     * 写入日志到文件
     * @param level 日志级别
     * @param message 日志内容
     */
    private static void writeLog(String level, String message) {
        if (StringUtil.isEmpty(message)) {
            return;
        }
        try {
            // 日志文件名格式：yyyy-MM-dd.log
            String fileName = fileSdf.format(new Date()) + ".log";
            String filePath = LOG_DIR + fileName;
            // 确保日志目录存在
            File dir = new File(LOG_DIR);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            // 日志内容格式：[时间] [级别] 内容
            String logContent = "[" + sdf.format(new Date()) + "] [" + level + "] " + message + "\n";
            IOUtil.writeFile(filePath, logContent, true);
        } catch (IOException e) {
            // 日志写入失败时输出到控制台
            System.err.println("[LogUtil] 日志写入失败: " + e.getMessage());
        }
    }
}
