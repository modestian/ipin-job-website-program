package com.scu.ipin.dao.impl;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.scu.ipin.bean.Applicant;
import com.scu.ipin.dao.ApplicantDAO;
import com.scu.ipin.util.DBUtils;


public class ApplicantDAOImpl implements ApplicantDAO {

    private Connection connection;

    public ApplicantDAOImpl() {
        try {
            this.connection = DBUtils.getConnection();
        } catch (SQLException e) {
            throw new RuntimeException("无法获取数据库连接", e);
        }
    }

    public ApplicantDAOImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public int insert(Applicant applicant) {
        String sql = "INSERT INTO tb_applicant (name, email, password, realname, state) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, applicant.getName());
            pstmt.setString(2, applicant.getEmail());
            pstmt.setString(3, applicant.getPassword());
            pstmt.setString(4, applicant.getRealname());
            pstmt.setString(5, applicant.getState() != null ? applicant.getState() : "启用");

            int result = pstmt.executeUpdate();
            if (result > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int deleteById(Integer applicantId) {
        String sql = "DELETE FROM tb_applicant WHERE applicant_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, applicantId);
            return pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int update(Applicant applicant) {
        String sql = "UPDATE tb_applicant SET name = ?, email = ?, password = ?, realname = ?, state = ? WHERE applicant_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, applicant.getName());
            pstmt.setString(2, applicant.getEmail());
            pstmt.setString(3, applicant.getPassword());
            pstmt.setString(4, applicant.getRealname());
            pstmt.setString(5, applicant.getState());
            pstmt.setInt(6, applicant.getApplicantId());

            return pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public Applicant findById(Integer applicantId) {
        String sql = "SELECT * FROM tb_applicant WHERE applicant_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, applicantId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToApplicant(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public Applicant findByEmail(String email) {
        String sql = "SELECT * FROM tb_applicant WHERE email = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, email);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToApplicant(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Applicant> findAll() {
        String sql = "SELECT * FROM tb_applicant ORDER BY applicant_id";
        List<Applicant> applicants = new ArrayList<>();
        try (PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                applicants.add(mapResultSetToApplicant(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return applicants;
    }

    @Override
    public List<Applicant> findByState(String state) {
        String sql = "SELECT * FROM tb_applicant WHERE state = ? ORDER BY applicant_id";
        List<Applicant> applicants = new ArrayList<>();
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, state);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    applicants.add(mapResultSetToApplicant(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return applicants;
    }

    @Override
    public List<Applicant> findByPage(int offset, int limit) {
        String sql = "SELECT * FROM tb_applicant ORDER BY applicant_id LIMIT ? OFFSET ?";
        List<Applicant> applicants = new ArrayList<>();
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, limit);
            pstmt.setInt(2, offset);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    applicants.add(mapResultSetToApplicant(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return applicants;
    }

    @Override
    public int count() {
        String sql = "SELECT COUNT(*) FROM tb_applicant";
        try (PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public Applicant validateLogin(String email, String password) {
        String sql = "SELECT * FROM tb_applicant WHERE email = ? AND password = ? AND state = '启用'";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, email);
            pstmt.setString(2, password);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToApplicant(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // 模糊查询姓名或邮箱
    public List<Applicant> findByNameOrEmailLike(String searchTerm) {
        String sql = "SELECT * FROM tb_applicant WHERE name LIKE ? OR email LIKE ? ORDER BY applicant_id";
        List<Applicant> applicants = new ArrayList<>();
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            String pattern = "%" + searchTerm + "%";
            pstmt.setString(1, pattern);
            pstmt.setString(2, pattern);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    applicants.add(mapResultSetToApplicant(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return applicants;
    }

    // 模糊查询用户名或真实姓名
    public List<Applicant> findByNameOrRealnameLike(String searchTerm) {
        String sql = "SELECT * FROM tb_applicant WHERE name LIKE ? OR realname LIKE ? ORDER BY applicant_id";
        List<Applicant> applicants = new ArrayList<>();
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            String pattern = "%" + searchTerm + "%";
            pstmt.setString(1, pattern);
            pstmt.setString(2, pattern);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    applicants.add(mapResultSetToApplicant(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return applicants;
    }

    // 兼容servlet的删除方法
    public boolean delete(int applicantId) {
        String sql = "DELETE FROM tb_applicant WHERE applicant_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, applicantId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // 新增：根据用户名查找所有同名用户
    public List<Applicant> findByName(String name) {
        String sql = "SELECT * FROM tb_applicant WHERE name = ?";
        List<Applicant> applicants = new ArrayList<>();
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, name);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    applicants.add(mapResultSetToApplicant(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return applicants;
    }

    // 新增：关闭数据库连接
    public void closeConnection() {
        if (this.connection != null) {
            try {
                this.connection.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public Connection getConnection() {
        return this.connection;
    }

    // 辅助方法：将ResultSet映射为Applicant对象
    private Applicant mapResultSetToApplicant(ResultSet rs) throws SQLException {
        Applicant applicant = new Applicant();
        applicant.setApplicantId(rs.getInt("applicant_id"));
        applicant.setName(rs.getString("name"));
        applicant.setEmail(rs.getString("email"));
        applicant.setPassword(rs.getString("password"));
        applicant.setRealname(rs.getString("realname"));
        applicant.setState(rs.getString("state"));
        return applicant;
    }
}
