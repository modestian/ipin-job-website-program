package com.scu.ipin.util;

import java.sql.*;

public class DBUtils {

    private static final String URL = "jdbc:mysql://localhost:3306/ipin?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf8";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "123456";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            // 安全：不打印堆栈，防止敏感信息泄露
            System.err.println("MySQL 驱动加载失败，请联系管理员。");
        }
    }

    /**
     * 获取数据库连接对象
     * 使用配置好的 URL、用户名、密码，通过 DriverManager 获取连接
     * @return Connection 数据库连接对象
     * @throws SQLException 如果连接失败会抛出该异常
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }

    /**
     * 关闭数据库资源：连接、语句、结果集
     * 依次判断每个对象是否为 null，若不为 null 则关闭
     * 常用于查询操作后关闭资源
     * @param conn 数据库连接
     * @param stmt Statement 或 PreparedStatement 对象
     * @param rs   ResultSet 结果集对象
     */
    public static void close(Connection conn, Statement stmt, ResultSet rs) {
        try { if (rs != null) rs.close(); } catch (Exception e) { System.err.println("关闭ResultSet异常，请联系管理员。"); }
        try { if (stmt != null) stmt.close(); } catch (Exception e) { System.err.println("关闭Statement异常，请联系管理员。"); }
        try { if (conn != null) conn.close(); } catch (Exception e) { System.err.println("关闭Connection异常，请联系管理员。"); }
    }

    /**
     * 重载方法，关闭连接和语句对象（无结果集时使用）
     * 实际调用上面的 close 方法，传入 rs 为 null
     * @param conn 数据库连接
     * @param stmt Statement 或 PreparedStatement 对象
     */
    public static void close(Connection conn, Statement stmt) {
        close(conn, stmt, null);
    }

}


