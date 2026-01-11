package com.scu.ipin.util;

import java.io.*;
import java.nio.charset.StandardCharsets;

/**
 * IO操作工具类
 */
public class IOUtil {
    // 私有构造方法，防止实例化
    private IOUtil() {}

    /**
     * 读取文件内容（UTF-8编码）
     * @param filePath 文件路径
     * @return 文件内容
     * @throws IOException IO异常
     */
    public static String readFile(String filePath) throws IOException {
        if (filePath == null || filePath.trim().isEmpty()) {
            return "";
        }
        File file = new File(filePath);
        if (!file.exists() || !file.isFile()) {
            return "";
        }
        StringBuilder content = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                content.append(line).append("\n");
            }
        }
        return content.toString();
    }

    /**
     * 写入内容到文件（UTF-8编码）
     * @param filePath 文件路径
     * @param content 要写入的内容
     * @param append 是否追加模式
     * @throws IOException IO异常
     */
    public static void writeFile(String filePath, String content, boolean append) throws IOException {
        if (filePath == null || filePath.trim().isEmpty()) {
            return;
        }
        File file = new File(filePath);
        // 确保父目录存在
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(file, append), StandardCharsets.UTF_8))) {
            if (content != null) {
                bw.write(content);
            }
        }
    }

    /**
     * 复制文件（8K缓冲区）
     * @param sourcePath 源文件路径
     * @param destPath 目标文件路径
     * @throws IOException IO异常
     */
    public static void copyFile(String sourcePath, String destPath) throws IOException {
        if (sourcePath == null || sourcePath.trim().isEmpty() || destPath == null || destPath.trim().isEmpty()) {
            return;
        }
        File sourceFile = new File(sourcePath);
        File destFile = new File(destPath);
        if (!sourceFile.exists() || !sourceFile.isFile()) {
            return;
        }
        // 确保目标文件父目录存在
        File parent = destFile.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try (InputStream in = new FileInputStream(sourceFile);
             OutputStream out = new FileOutputStream(destFile)) {
            byte[] buffer = new byte[8192]; // 8K缓冲区
            int length;
            while ((length = in.read(buffer)) > 0) {
                out.write(buffer, 0, length);
            }
        }
    }
}
