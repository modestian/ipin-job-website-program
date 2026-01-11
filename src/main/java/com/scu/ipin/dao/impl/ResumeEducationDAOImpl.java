package com.scu.ipin.dao.impl;

import com.scu.ipin.bean.ResumeEducation;
import com.scu.ipin.dao.ResumeEducationDAO;
import com.scu.ipin.util.DBUtils;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ResumeEducationDAOImpl implements ResumeEducationDAO {

    @Override
    public boolean addEducation(ResumeEducation education) {
        String sql = "INSERT INTO tb_resume_education (resume_id, school, major, degree, start_date, end_date) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, education.getResumeId());
            ps.setString(2, education.getSchool());
            ps.setString(3, education.getMajor());
            ps.setString(4, education.getDegree());
            if (education.getStartDate() != null) {
                ps.setDate(5, new java.sql.Date(education.getStartDate().getTime()));
            } else {
                ps.setNull(5, Types.DATE);
            }
            if (education.getEndDate() != null) {
                ps.setDate(6, new java.sql.Date(education.getEndDate().getTime()));
            } else {
                ps.setNull(6, Types.DATE);
            }

            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public ResumeEducation getEducationById(int eduId) {
        String sql = "SELECT * FROM tb_resume_education WHERE edu_id = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, eduId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToEducation(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<ResumeEducation> getEducationsByResumeId(int resumeId) {
        String sql = "SELECT * FROM tb_resume_education WHERE resume_id = ?";
        List<ResumeEducation> list = new ArrayList<>();
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, resumeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToEducation(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public boolean updateEducation(ResumeEducation education) {
        String sql = "UPDATE tb_resume_education SET school=?, major=?, degree=?, start_date=?, end_date=? WHERE edu_id=?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, education.getSchool());
            ps.setString(2, education.getMajor());
            ps.setString(3, education.getDegree());
            if (education.getStartDate() != null) {
                ps.setDate(4, new java.sql.Date(education.getStartDate().getTime()));
            } else {
                ps.setNull(4, Types.DATE);
            }
            if (education.getEndDate() != null) {
                ps.setDate(5, new java.sql.Date(education.getEndDate().getTime()));
            } else {
                ps.setNull(5, Types.DATE);
            }
            ps.setInt(6, education.getEduId());

            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean deleteEducation(int eduId) {
        String sql = "DELETE FROM tb_resume_education WHERE edu_id = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, eduId);
            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private ResumeEducation mapResultSetToEducation(ResultSet rs) throws SQLException {
        ResumeEducation edu = new ResumeEducation();
        edu.setEduId(rs.getInt("edu_id"));
        edu.setResumeId(rs.getInt("resume_id"));
        edu.setSchool(rs.getString("school"));
        edu.setMajor(rs.getString("major"));
        edu.setDegree(rs.getString("degree"));
        edu.setStartDate(rs.getDate("start_date"));
        edu.setEndDate(rs.getDate("end_date"));
        return edu;
    }

    @Override
    public boolean deleteByResumeId(int resumeId) {
        String sql = "DELETE FROM tb_resume_education WHERE resume_id = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, resumeId);
            int rows = ps.executeUpdate();
            return rows >= 0; // 即使没有删除任何记录也返回true
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
