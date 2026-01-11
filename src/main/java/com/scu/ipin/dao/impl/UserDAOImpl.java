package com.scu.ipin.dao.impl;

import com.scu.ipin.bean.User;
import com.scu.ipin.dao.UserDAO;
import com.scu.ipin.util.DBUtils; // 添加DBUtils导入

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAOImpl implements UserDAO {

    private final Connection connection;

    // 无参构造器（用于Servlet等生产环境）
    public UserDAOImpl() {
        try {
            this.connection = DBUtils.getConnection(); // 使用DBUtils获取连接
        } catch (SQLException e) {
            throw new RuntimeException("无法获取数据库连接", e);
        }
    }

    // 添加关闭连接的方法
    public void closeConnection() {
        if (this.connection != null) {
            try {
                this.connection.close();
            } catch (SQLException e) {
                System.err.println("关闭数据库连接失败: " + e.getMessage());
            }
        }
    }

    // 带参构造器（用于测试环境）
    public UserDAOImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public int insert(User user) throws SQLException {
        String sql = "INSERT INTO tb_users (name, email, password, realname, role, state) VALUES (?, ?, ?, ?, ?, ?)";
        PreparedStatement pstmt = null;
        ResultSet generatedKeys = null;
        
        try {
            pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            pstmt.setString(1, user.getName());
            pstmt.setString(2, user.getEmail());
            pstmt.setString(3, user.getPassword());
            pstmt.setString(4, user.getRealname());
            pstmt.setString(5, user.getRole());
            pstmt.setString(6, user.getState() != null ? user.getState() : "启用");

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows == 0) return 0;

            generatedKeys = pstmt.getGeneratedKeys();
            if (generatedKeys.next()) {
                return generatedKeys.getInt(1);
            }
        } finally {
            // 确保资源被正确关闭
            if (generatedKeys != null) {
                try {
                    generatedKeys.close();
                } catch (SQLException e) {
                    System.err.println("关闭ResultSet失败: " + e.getMessage());
                }
            }
            if (pstmt != null) {
                try {
                    pstmt.close();
                } catch (SQLException e) {
                    System.err.println("关闭PreparedStatement失败: " + e.getMessage());
                }
            }
        }
        return 0;
    }

    @Override
    public boolean delete(int userId) throws SQLException {
        String sql = "DELETE FROM tb_users WHERE user_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            return pstmt.executeUpdate() > 0;
        }
    }

    @Override
    public boolean update(User user) throws SQLException {
        String sql = "UPDATE tb_users SET name = ?, email = ?, password = ?, realname = ?, role = ?, state = ? WHERE user_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, user.getName());
            pstmt.setString(2, user.getEmail());
            pstmt.setString(3, user.getPassword());
            pstmt.setString(4, user.getRealname());
            pstmt.setString(5, user.getRole());
            pstmt.setString(6, user.getState());
            pstmt.setInt(7, user.getUserId());

            return pstmt.executeUpdate() > 0;
        }
    }

    @Override
    public User findById(int userId) throws SQLException {
        String sql = "SELECT * FROM tb_users WHERE user_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
            }
        }
        return null;
    }

    @Override
    public User findByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM tb_users WHERE email = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, email);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<User> findByName(String name) throws SQLException {
        String sql = "SELECT * FROM tb_users WHERE name = ?";
        List<User> users = new ArrayList<>();
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, name);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    users.add(mapResultSetToUser(rs));
                }
            }
        }
        return users;
    }

    @Override
    public List<User> findByRole(String role) throws SQLException {
        String sql = "SELECT * FROM tb_users WHERE role = ?";
        List<User> users = new ArrayList<>();
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, role);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    users.add(mapResultSetToUser(rs));
                }
            }
        }
        return users;
    }

    @Override
    public List<User> findByState(String state) throws SQLException {
        String sql = "SELECT * FROM tb_users WHERE state = ?";
        List<User> users = new ArrayList<>();
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, state);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    users.add(mapResultSetToUser(rs));
                }
            }
        }
        return users;
    }

    @Override
    public List<User> findAll() throws SQLException {
        String sql = "SELECT * FROM tb_users ORDER BY user_id";
        List<User> users = new ArrayList<>();
        try (PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
        }
        return users;
    }

    @Override
    public List<User> findByPage(int offset, int limit) throws SQLException {
        String sql = "SELECT * FROM tb_users ORDER BY user_id LIMIT ? OFFSET ?";
        List<User> users = new ArrayList<>();
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, limit);
            pstmt.setInt(2, offset);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    users.add(mapResultSetToUser(rs));
                }
            }
        }
        return users;
    }

    @Override
    public int count() throws SQLException {
        String sql = "SELECT COUNT(*) FROM tb_users";
        try (PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    @Override
    public User validateLogin(String email, String password) throws SQLException {
        String sql = "SELECT * FROM tb_users WHERE email = ? AND password = ? AND state = '启用'";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, email);
            pstmt.setString(2, password);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
            }
        }
        return null;
    }

    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setName(rs.getString("name"));
        user.setEmail(rs.getString("email"));
        user.setPassword(rs.getString("password"));
        user.setRealname(rs.getString("realname"));
        user.setRole(rs.getString("role"));
        user.setState(rs.getString("state"));
        return user;
    }
}
