package com.scu.ipin.dao.impl;

import com.scu.ipin.bean.ResumeBasic;
import com.scu.ipin.dao.ResumeBasicDAO;
import com.scu.ipin.util.DBUtils;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ResumeBasicDAOImpl implements ResumeBasicDAO {

    // 无参构造器（用于Servlet等生产环境）
    public ResumeBasicDAOImpl() {
    }

    // 带参构造器（用于测试环境）
    public ResumeBasicDAOImpl(Connection connection) {
        // 测试环境使用传入的连接
    }

    @Override
    public int insert(ResumeBasic resume) throws SQLException {
        String sql = "INSERT INTO tb_resume_basic (applicant_id, realname, gender, birthday, current_location, resident_location, phone, email, intention, experience_summary, avatar, view_count) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        System.out.println("执行SQL: " + sql);
        System.out.println("参数详情:");
        System.out.println("  applicant_id=" + resume.getApplicantId());
        System.out.println("  realname=" + resume.getRealname());
        System.out.println("  gender=" + resume.getGender());
        System.out.println("  birthday=" + resume.getBirthday());
        System.out.println("  currentLocation=" + resume.getCurrentLocation());
        System.out.println("  residentLocation=" + resume.getResidentLocation());
        System.out.println("  phone=" + resume.getPhone());
        System.out.println("  email=" + resume.getEmail());
        System.out.println("  intention=" + resume.getIntention());
        System.out.println("  experienceSummary=" + resume.getExperienceSummary());
        System.out.println("  avatar=" + resume.getAvatar());
        System.out.println("  viewCount=" + resume.getViewCount());
        
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, resume.getApplicantId());
            ps.setString(2, resume.getRealname());
            ps.setString(3, resume.getGender());
            if (resume.getBirthday() != null) {
                ps.setDate(4, new java.sql.Date(resume.getBirthday().getTime()));
            } else {
                ps.setNull(4, Types.DATE);
            }
            ps.setString(5, resume.getCurrentLocation());
            ps.setString(6, resume.getResidentLocation());
            ps.setString(7, resume.getPhone());
            ps.setString(8, resume.getEmail());
            ps.setString(9, resume.getIntention());
            ps.setString(10, resume.getExperienceSummary());
            ps.setString(11, resume.getAvatar());
            ps.setInt(12, resume.getViewCount());

            int affectedRows = ps.executeUpdate();
            System.out.println("影响行数: " + affectedRows);
            
            if (affectedRows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        int generatedId = rs.getInt(1);
                        System.out.println("生成的ID: " + generatedId);
                        return generatedId;
                    } else {
                        System.out.println("没有获取到生成的ID");
                    }
                }
            } else {
                System.out.println("插入失败，影响行数为0");
            }
        }
        return 0;
    }

    @Override
    public ResumeBasic findById(int resumeId) throws SQLException {
        String sql = "SELECT * FROM tb_resume_basic WHERE resume_id = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, resumeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToResumeBasic(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<ResumeBasic> findByApplicantId(int applicantId) throws SQLException {
        String sql = "SELECT * FROM tb_resume_basic WHERE applicant_id = ?";
        List<ResumeBasic> list = new ArrayList<>();
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, applicantId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToResumeBasic(rs));
                }
            }
        }
        return list;
    }

    @Override
    public boolean update(ResumeBasic resume) throws SQLException {
        String sql = "UPDATE tb_resume_basic SET realname=?, gender=?, birthday=?, current_location=?, resident_location=?, phone=?, email=?, intention=?, experience_summary=?, avatar=?, view_count=? WHERE resume_id=?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, resume.getRealname());
            ps.setString(2, resume.getGender());
            if (resume.getBirthday() != null) {
                ps.setDate(3, new java.sql.Date(resume.getBirthday().getTime()));
            } else {
                ps.setNull(3, Types.DATE);
            }
            ps.setString(4, resume.getCurrentLocation());
            ps.setString(5, resume.getResidentLocation());
            ps.setString(6, resume.getPhone());
            ps.setString(7, resume.getEmail());
            ps.setString(8, resume.getIntention());
            ps.setString(9, resume.getExperienceSummary());
            ps.setString(10, resume.getAvatar());
            ps.setInt(11, resume.getViewCount());
            ps.setInt(12, resume.getResumeId());

            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int resumeId) throws SQLException {
        String sql = "DELETE FROM tb_resume_basic WHERE resume_id = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, resumeId);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public List<ResumeBasic> findAll() throws SQLException {
        String sql = "SELECT * FROM tb_resume_basic ORDER BY resume_id";
        List<ResumeBasic> list = new ArrayList<>();
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToResumeBasic(rs));
            }
        }
        return list;
    }

    @Override
    public List<ResumeBasic> findByPage(int offset, int limit) throws SQLException {
        String sql = "SELECT * FROM tb_resume_basic ORDER BY resume_id LIMIT ? OFFSET ?";
        List<ResumeBasic> list = new ArrayList<>();
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ps.setInt(2, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToResumeBasic(rs));
                }
            }
        }
        return list;
    }

    @Override
    public int count() throws SQLException {
        String sql = "SELECT COUNT(*) FROM tb_resume_basic";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    @Override
    public List<ResumeBasic> findByNameOrIntentionLike(String searchPattern) throws SQLException {
        String sql = "SELECT * FROM tb_resume_basic WHERE realname LIKE ? OR intention LIKE ? ORDER BY resume_id";
        List<ResumeBasic> list = new ArrayList<>();
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String pattern = "%" + searchPattern + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToResumeBasic(rs));
                }
            }
        }
        return list;
    }

    private ResumeBasic mapResultSetToResumeBasic(ResultSet rs) throws SQLException {
        ResumeBasic resume = new ResumeBasic();
        resume.setResumeId(rs.getInt("resume_id"));
        resume.setApplicantId(rs.getInt("applicant_id"));
        resume.setRealname(rs.getString("realname"));
        resume.setGender(rs.getString("gender"));
        resume.setBirthday(rs.getDate("birthday"));
        resume.setCurrentLocation(rs.getString("current_location"));
        resume.setResidentLocation(rs.getString("resident_location"));
        resume.setPhone(rs.getString("phone"));
        resume.setEmail(rs.getString("email"));
        resume.setIntention(rs.getString("intention"));
        resume.setExperienceSummary(rs.getString("experience_summary"));
        resume.setAvatar(rs.getString("avatar"));
        resume.setViewCount(rs.getInt("view_count"));
        return resume;
    }
}
