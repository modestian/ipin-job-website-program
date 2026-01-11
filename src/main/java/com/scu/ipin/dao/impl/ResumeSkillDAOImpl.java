package com.scu.ipin.dao.impl;

import com.scu.ipin.bean.ResumeSkill;
import com.scu.ipin.dao.ResumeSkillDAO;
import com.scu.ipin.util.DBUtils;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ResumeSkillDAOImpl implements ResumeSkillDAO {

    @Override
    public boolean addSkill(ResumeSkill skill) {
        String sql = "INSERT INTO tb_resume_skills (resume_id, skill_name, level) VALUES (?, ?, ?)";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, skill.getResumeId());
            stmt.setString(2, skill.getSkillName());
            stmt.setString(3, skill.getLevel());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public List<ResumeSkill> getSkillsByResumeId(int resumeId) {
        List<ResumeSkill> list = new ArrayList<>();
        String sql = "SELECT * FROM tb_resume_skills WHERE resume_id = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, resumeId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                ResumeSkill skill = new ResumeSkill();
                skill.setSkillId(rs.getInt("skill_id"));
                skill.setResumeId(rs.getInt("resume_id"));
                skill.setSkillName(rs.getString("skill_name"));
                skill.setLevel(rs.getString("level"));
                list.add(skill);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public boolean updateSkill(ResumeSkill skill) {
        String sql = "UPDATE tb_resume_skills SET skill_name = ?, level = ? WHERE skill_id = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, skill.getSkillName());
            stmt.setString(2, skill.getLevel());
            stmt.setInt(3, skill.getSkillId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean deleteSkill(int skillId) {
        String sql = "DELETE FROM tb_resume_skills WHERE skill_id = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, skillId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean deleteByResumeId(int resumeId) {
        String sql = "DELETE FROM tb_resume_skills WHERE resume_id = ?";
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
