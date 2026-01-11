package com.scu.ipin.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * SHA-256加密工具类
 */
public class SHA256Util {

    /**
     * 对字符串进行SHA-256加密
     * @param str 待加密字符串
     * @return 加密后的字符串
     */
    public static String sha256Encrypt(String str) {
        if (StringUtil.isEmpty(str)) {
            return "";
        }

        try {
            // 创建SHA-256加密对象
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            // 进行加密操作
            byte[] bytes = md.digest(str.getBytes());

            // 将字节数组转换为十六进制字符串
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                String hex = Integer.toHexString(0xFF & b);
                if (hex.length() == 1) {
                    sb.append('0');
                }
                sb.append(hex);
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            // 防止异常泄露敏感信息
            System.err.println("加密算法不可用，请联系管理员。");
            return "";
        }
    }
}
