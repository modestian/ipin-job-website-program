package com.scu.ipin.dao.impl;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.scu.ipin.bean.ApplicantProfile;
import com.scu.ipin.dao.ApplicantProfileDAO;

public class ApplicantProfileDAOImpl implements ApplicantProfileDAO {

    private Connection connection;

    public ApplicantProfileDAOImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public int insert(ApplicantProfile profile) {
        String sql = "INSERT INTO tb_applicant_profile (applicant_id, intended_position, expected_salary, preferred_city, employment_type, availability, self_intro, avatar) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, profile.getApplicantId());
            pstmt.setString(2, profile.getIntendedPosition());
            pstmt.setString(3, profile.getExpectedSalary());
            pstmt.setString(4, profile.getPreferredCity());
            pstmt.setString(5, profile.getEmploymentType());
            pstmt.setString(6, profile.getAvailability());
            pstmt.setString(7, profile.getSelfIntro());
            pstmt.setString(8, profile.getAvatar());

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
    public int deleteById(Integer profileId) {
        String sql = "DELETE FROM tb_applicant_profile WHERE profile_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, profileId);
            return pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int deleteByApplicantId(Integer applicantId) {
        String sql = "DELETE FROM tb_applicant_profile WHERE applicant_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, applicantId);
            return pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int update(ApplicantProfile profile) {
        String sql = "UPDATE tb_applicant_profile SET intended_position = ?, expected_salary = ?, preferred_city = ?, employment_type = ?, availability = ?, self_intro = ?, avatar = ? WHERE profile_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, profile.getIntendedPosition());
            pstmt.setString(2, profile.getExpectedSalary());
            pstmt.setString(3, profile.getPreferredCity());
            pstmt.setString(4, profile.getEmploymentType());
            pstmt.setString(5, profile.getAvailability());
            pstmt.setString(6, profile.getSelfIntro());
            pstmt.setString(7, profile.getAvatar());
            pstmt.setInt(8, profile.getProfileId());

            return pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public ApplicantProfile findById(Integer profileId) {
        String sql = "SELECT * FROM tb_applicant_profile WHERE profile_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, profileId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToApplicantProfile(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public ApplicantProfile findByApplicantId(Integer applicantId) {
        String sql = "SELECT * FROM tb_applicant_profile WHERE applicant_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, applicantId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToApplicantProfile(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<ApplicantProfile> findByIntendedPosition(String intendedPosition) {
        String sql = "SELECT * FROM tb_applicant_profile WHERE intended_position LIKE ?";
        List<ApplicantProfile> profiles = new ArrayList<>();
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, "%" + intendedPosition + "%");
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    profiles.add(mapResultSetToApplicantProfile(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return profiles;
    }

    @Override
    public List<ApplicantProfile> findByPreferredCity(String preferredCity) {
        String sql = "SELECT * FROM tb_applicant_profile WHERE preferred_city LIKE ?";
        List<ApplicantProfile> profiles = new ArrayList<>();
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, "%" + preferredCity + "%");
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    profiles.add(mapResultSetToApplicantProfile(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return profiles;
    }

    @Override
    public List<ApplicantProfile> findByEmploymentType(String employmentType) {
        String sql = "SELECT * FROM tb_applicant_profile WHERE employment_type = ?";
        List<ApplicantProfile> profiles = new ArrayList<>();
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, employmentType);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    profiles.add(mapResultSetToApplicantProfile(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return profiles;
    }

    @Override
    public List<ApplicantProfile> findAll() {
        String sql = "SELECT * FROM tb_applicant_profile ORDER BY profile_id";
        List<ApplicantProfile> profiles = new ArrayList<>();
        try (PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                profiles.add(mapResultSetToApplicantProfile(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return profiles;
    }

    // 辅助方法：将ResultSet映射为ApplicantProfile对象
    private ApplicantProfile mapResultSetToApplicantProfile(ResultSet rs) throws SQLException {
        ApplicantProfile profile = new ApplicantProfile();
        profile.setProfileId(rs.getInt("profile_id"));
        profile.setApplicantId(rs.getInt("applicant_id"));
        profile.setIntendedPosition(rs.getString("intended_position"));
        profile.setExpectedSalary(rs.getString("expected_salary"));
        profile.setPreferredCity(rs.getString("preferred_city"));
        profile.setEmploymentType(rs.getString("employment_type"));
        profile.setAvailability(rs.getString("availability"));
        profile.setSelfIntro(rs.getString("self_intro"));
        profile.setAvatar(rs.getString("avatar"));
        return profile;
    }
}
