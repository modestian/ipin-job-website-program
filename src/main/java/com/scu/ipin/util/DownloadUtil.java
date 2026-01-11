package com.scu.ipin.util;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 文件下载工具类，封装Web项目中的文件下载功能
 */
public class DownloadUtil {

    // 私有构造方法，防止实例化
    private DownloadUtil() {}

    /**
     * 下载服务器本地文件
     * @param response HttpServletResponse对象
     * @param filePath 服务器上的文件路径
     * @param fileName 下载时显示的文件名（可为null，默认使用原文件名）
     * @throws IOException 处理过程中的IO异常
     */
    public static void downloadLocalFile(HttpServletResponse response, String filePath, String fileName) throws IOException {
        File file = new File(filePath);
        if (!file.exists() || !file.isFile()) {
            throw new FileNotFoundException("文件不存在: " + filePath);
        }
        if (fileName == null || fileName.trim().isEmpty()) {
            fileName = file.getName();
        }
        try (InputStream in = new FileInputStream(file);
             OutputStream out = response.getOutputStream()) {
            setDownloadResponseHeader(response, fileName, file.length());
            byte[] buffer = new byte[8192]; // 8K缓冲区
            int len;
            while ((len = in.read(buffer)) > 0) {
                out.write(buffer, 0, len);
            }
            out.flush();
        }
    }

    /**
     * 从输入流下载文件（适用于动态生成的内容或网络文件）
     * @param response HttpServletResponse对象
     * @param inputStream 输入流
     * @param fileName 下载时显示的文件名
     * @param contentLength 文件大小（字节数，未知可传-1）
     * @throws IOException 处理过程中的IO异常
     */
    public static void downloadFromStream(HttpServletResponse response, InputStream inputStream,
                                          String fileName, long contentLength) throws IOException {
        if (inputStream == null) throw new IllegalArgumentException("输入流不能为null");
        if (fileName == null || fileName.trim().isEmpty()) throw new IllegalArgumentException("文件名不能为null或空");
        OutputStream out = response.getOutputStream();
        setDownloadResponseHeader(response, fileName, contentLength);
        byte[] buffer = new byte[8192];
        int len;
        while ((len = inputStream.read(buffer)) > 0) {
            out.write(buffer, 0, len);
        }
        out.flush();
        // 不关闭 inputStream，由调用方负责
    }

    /**
     * 设置下载响应头
     * @param response HttpServletResponse对象
     * @param fileName 下载文件名
     * @param contentLength 文件大小
     * @throws UnsupportedEncodingException 编码异常
     */
    private static void setDownloadResponseHeader(HttpServletResponse response, String fileName, long contentLength)
            throws UnsupportedEncodingException {
        String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8.name()).replaceAll("\\+", "%20");
        response.setContentType("application/octet-stream");
        // 兼容性设置
        response.setHeader("Content-Disposition",
                "attachment; filename=\"" + encodedFileName + "\"; filename*=UTF-8''" + encodedFileName);
        if (contentLength > 0) {
            response.setContentLengthLong(contentLength);
        }
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);
    }

    /**
     * 获取文件的MIME类型（简单实现）
     * @param fileName 文件名
     * @return MIME类型字符串
     */
    public static String getMimeType(String fileName) {
        if (StringUtil.isEmpty(fileName)) {
            return "application/octet-stream";
        }

        String ext = fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
        switch (ext) {
            case "txt": return "text/plain";
            case "pdf": return "application/pdf";
            case "doc": return "application/msword";
            case "docx": return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
            case "xls": return "application/vnd.ms-excel";
            case "xlsx": return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
            case "jpg": case "jpeg": return "image/jpeg";
            case "png": return "image/png";
            case "gif": return "image/gif";
            case "zip": return "application/zip";
            case "rar": return "application/x-rar-compressed";
            default: return "application/octet-stream";
        }
    }
}
