package com.scu.ipin.dao.impl;

import com.scu.ipin.bean.ResumeExperience;
import com.scu.ipin.dao.ResumeExperienceDAO;
import com.scu.ipin.util.DBUtils;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ResumeExperienceDAOImpl implements ResumeExperienceDAO {

    @Override
    public boolean addExperience(ResumeExperience experience) {
        String sql = "INSERT INTO tb_resume_experience (resume_id, title, company, description, start_date, end_date) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, experience.getResumeId());
            stmt.setString(2, experience.getTitle());
            stmt.setString(3, experience.getCompany());
            stmt.setString(4, experience.getDescription());
            stmt.setDate(5, experience.getStartDate());
            stmt.setDate(6, experience.getEndDate());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public List<ResumeExperience> getExperiencesByResumeId(int resumeId) {
        List<ResumeExperience> list = new ArrayList<>();
        String sql = "SELECT * FROM tb_resume_experience WHERE resume_id = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, resumeId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                ResumeExperience exp = new ResumeExperience();
                exp.setExpId(rs.getInt("exp_id"));
                exp.setResumeId(rs.getInt("resume_id"));
                exp.setTitle(rs.getString("title"));
                exp.setCompany(rs.getString("company"));
                exp.setDescription(rs.getString("description"));
                exp.setStartDate(rs.getDate("start_date"));
                exp.setEndDate(rs.getDate("end_date"));
                list.add(exp);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public boolean updateExperience(ResumeExperience experience) {
        String sql = "UPDATE tb_resume_experience SET title = ?, company = ?, description = ?, start_date = ?, end_date = ? WHERE exp_id = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, experience.getTitle());
            stmt.setString(2, experience.getCompany());
            stmt.setString(3, experience.getDescription());
            stmt.setDate(4, experience.getStartDate());
            stmt.setDate(5, experience.getEndDate());
            stmt.setInt(6, experience.getExpId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean deleteExperience(int expId) {
        String sql = "DELETE FROM tb_resume_experience WHERE exp_id = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, expId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean deleteByResumeId(int resumeId) {
        String sql = "DELETE FROM tb_resume_experience WHERE resume_id = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, resumeId);
            return stmt.executeUpdate() >= 0; // 即使没有删除任何记录也返回true
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
