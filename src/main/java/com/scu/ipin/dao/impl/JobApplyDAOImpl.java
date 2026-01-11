package com.scu.ipin.dao.impl;

import com.scu.ipin.bean.JobApply;
import com.scu.ipin.dao.JobApplyDAO;
import com.scu.ipin.util.DBUtils;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JobApplyDAOImpl implements JobApplyDAO {

    @Override
    public boolean addJobApply(JobApply jobApply) {
        String sql = "INSERT INTO tb_jobapply(job_id, applicant_id, resume_id, apply_state, is_active, handle_date, comment) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, jobApply.getJobId());
            ps.setInt(2, jobApply.getApplicantId());
            ps.setInt(3, jobApply.getResumeId());
            ps.setInt(4, jobApply.getApplyState());
            ps.setBoolean(5, jobApply.isActive());
            if (jobApply.getHandleDate() != null) {
                ps.setTimestamp(6, jobApply.getHandleDate());
            } else {
                ps.setNull(6, Types.TIMESTAMP);
            }
            ps.setString(7, jobApply.getComment());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    jobApply.setApplyId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public void updateJobApply(JobApply jobApply) {
        String sql = "UPDATE tb_jobapply SET job_id=?, applicant_id=?, resume_id=?, apply_state=?, is_active=?, handle_date=?, comment=? WHERE apply_id=?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, jobApply.getJobId());
            ps.setInt(2, jobApply.getApplicantId());
            ps.setInt(3, jobApply.getResumeId());
            ps.setInt(4, jobApply.getApplyState());
            ps.setBoolean(5, jobApply.isActive());
            if (jobApply.getHandleDate() != null) {
                ps.setTimestamp(6, jobApply.getHandleDate());
            } else {
                ps.setNull(6, Types.TIMESTAMP);
            }
            ps.setString(7, jobApply.getComment());
            ps.setInt(8, jobApply.getApplyId());

            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void deleteJobApply(int applyId) {
        String sql = "DELETE FROM tb_jobapply WHERE apply_id=?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, applyId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public JobApply getJobApplyById(int applyId) {
        String sql = "SELECT * FROM tb_jobapply WHERE apply_id=?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, applyId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return mapResultSetToJobApply(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<JobApply> getJobApplyByJobId(int jobId) {
        String sql = "SELECT * FROM tb_jobapply WHERE job_id=?";
        List<JobApply> list = new ArrayList<>();
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, jobId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(mapResultSetToJobApply(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<JobApply> getJobApplyByApplicantId(int applicantId) {
        String sql = "SELECT * FROM tb_jobapply WHERE applicant_id=?";
        List<JobApply> list = new ArrayList<>();
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, applicantId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(mapResultSetToJobApply(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<JobApply> getAllJobApplies() {
        String sql = "SELECT * FROM tb_jobapply";
        List<JobApply> list = new ArrayList<>();
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapResultSetToJobApply(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private JobApply mapResultSetToJobApply(ResultSet rs) throws SQLException {
        JobApply jobApply = new JobApply();
        jobApply.setApplyId(rs.getInt("apply_id"));
        jobApply.setJobId(rs.getInt("job_id"));
        jobApply.setApplicantId(rs.getInt("applicant_id"));
        jobApply.setResumeId(rs.getInt("resume_id"));
        jobApply.setApplyDate(rs.getTimestamp("apply_date"));
        jobApply.setApplyState(rs.getInt("apply_state"));
        jobApply.setActive(rs.getBoolean("is_active"));
        jobApply.setHandleDate(rs.getTimestamp("handle_date"));
        jobApply.setComment(rs.getString("comment"));
        return jobApply;
    }

    @Override
    public List<JobApply> findByApplicantIdWithPagination(int applicantId, int offset, int limit) throws Exception {
        String sql = "SELECT * FROM tb_jobapply WHERE applicant_id = ? " +
                    "ORDER BY apply_date DESC LIMIT ? OFFSET ?";
        List<JobApply> list = new ArrayList<>();
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, applicantId);
            ps.setInt(2, limit);
            ps.setInt(3, offset);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                JobApply jobApply = mapResultSetToJobApply(rs);
                // 这里可以扩展JobApply类来包含job_name字段，或者使用Map返回
                list.add(jobApply);
            }
        }
        return list;
    }

    @Override
    public int countByApplicantId(int applicantId) throws Exception {
        String sql = "SELECT COUNT(*) FROM tb_jobapply WHERE applicant_id = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, applicantId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    @Override
    public List<JobApply> findByApplicantIdAndSearch(int applicantId, String searchPattern, int offset, int limit) throws Exception {
        String sql = "SELECT ja.* FROM tb_jobapply ja " +
                    "LEFT JOIN tb_job j ON ja.job_id = j.job_id " +
                    "WHERE ja.applicant_id = ? AND (ja.apply_id LIKE ? OR j.name LIKE ? OR ja.apply_state LIKE ?) " +
                    "ORDER BY ja.apply_date DESC LIMIT ? OFFSET ?";
        List<JobApply> list = new ArrayList<>();
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String pattern = "%" + searchPattern + "%";
            ps.setInt(1, applicantId);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);
            ps.setInt(5, limit);
            ps.setInt(6, offset);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                JobApply jobApply = mapResultSetToJobApply(rs);
                list.add(jobApply);
            }
        }
        return list;
    }

    @Override
    public int countByApplicantIdAndSearch(int applicantId, String searchPattern) throws Exception {
        String sql = "SELECT COUNT(*) FROM tb_jobapply ja " +
                    "LEFT JOIN tb_job j ON ja.job_id = j.job_id " +
                    "WHERE ja.applicant_id = ? AND (ja.apply_id LIKE ? OR j.name LIKE ? OR ja.apply_state LIKE ?)";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String pattern = "%" + searchPattern + "%";
            ps.setInt(1, applicantId);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    @Override
    public List<JobApply> findByCompanyIdWithPagination(int companyId, int offset, int limit) throws Exception {
        String sql = "SELECT ja.* FROM tb_jobapply ja " +
                    "LEFT JOIN tb_job j ON ja.job_id = j.job_id " +
                    "WHERE j.company_id = ? " +
                    "ORDER BY ja.apply_date DESC LIMIT ? OFFSET ?";
        List<JobApply> list = new ArrayList<>();
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, companyId);
            ps.setInt(2, limit);
            ps.setInt(3, offset);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                JobApply jobApply = mapResultSetToJobApply(rs);
                list.add(jobApply);
            }
        }
        return list;
    }

    @Override
    public int countByCompanyId(int companyId) throws Exception {
        String sql = "SELECT COUNT(*) FROM tb_jobapply ja " +
                    "LEFT JOIN tb_job j ON ja.job_id = j.job_id " +
                    "WHERE j.company_id = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, companyId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    @Override
    public List<JobApply> findByCompanyIdAndSearch(int companyId, String searchPattern, int offset, int limit) throws Exception {
        String sql = "SELECT ja.* FROM tb_jobapply ja " +
                    "LEFT JOIN tb_job j ON ja.job_id = j.job_id " +
                    "LEFT JOIN tb_applicant a ON ja.applicant_id = a.applicant_id " +
                    "WHERE j.company_id = ? AND (ja.apply_id LIKE ? OR j.name LIKE ? OR a.name LIKE ? OR ja.apply_state LIKE ?) " +
                    "ORDER BY ja.apply_date DESC LIMIT ? OFFSET ?";
        List<JobApply> list = new ArrayList<>();
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String pattern = "%" + searchPattern + "%";
            ps.setInt(1, companyId);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);
            ps.setString(5, pattern);
            ps.setInt(6, limit);
            ps.setInt(7, offset);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                JobApply jobApply = mapResultSetToJobApply(rs);
                list.add(jobApply);
            }
        }
        return list;
    }

    @Override
    public int countByCompanyIdAndSearch(int companyId, String searchPattern) throws Exception {
        String sql = "SELECT COUNT(*) FROM tb_jobapply ja " +
                    "LEFT JOIN tb_job j ON ja.job_id = j.job_id " +
                    "LEFT JOIN tb_applicant a ON ja.applicant_id = a.applicant_id " +
                    "WHERE j.company_id = ? AND (ja.apply_id LIKE ? OR j.name LIKE ? OR a.name LIKE ? OR ja.apply_state LIKE ?)";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String pattern = "%" + searchPattern + "%";
            ps.setInt(1, companyId);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);
            ps.setString(5, pattern);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    @Override
    public JobApply findById(int applyId) throws Exception {
        String sql = "SELECT * FROM tb_jobapply WHERE apply_id = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, applyId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapResultSetToJobApply(rs);
            }
        }
        return null;
    }

    @Override
    public boolean update(JobApply jobApply) throws Exception {
        String sql = "UPDATE tb_jobapply SET apply_state = ?, handle_date = NOW() WHERE apply_id = ?";
        System.out.println("执行SQL更新: " + sql);
        System.out.println("申请ID: " + jobApply.getApplyId() + ", 新状态: " + jobApply.getApplyState());
        
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, jobApply.getApplyState());
            ps.setInt(2, jobApply.getApplyId());
            int affectedRows = ps.executeUpdate();
            System.out.println("影响行数: " + affectedRows);
            return affectedRows > 0;
        }
    }
}
