package com.scu.ipin.dao.impl;

import com.scu.ipin.bean.Job;
import com.scu.ipin.dao.JobDAO;
import com.scu.ipin.util.DBUtils;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JobDAOImpl implements JobDAO {

    // 移除成员变量 connection

    // 无参构造器（用于Servlet等生产环境）
    public JobDAOImpl() {
        // 无需初始化 connection
    }

    // 带参构造器（用于测试环境）
    public JobDAOImpl(Connection connection) {
        // 兼容测试环境，建议废弃
    }

    @Override
    public int insert(Job job) throws SQLException {
        String sql = "INSERT INTO tb_job (company_id, name, hiring_num, salary, location, description, deadline, state, type) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = DBUtils.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, job.getCompanyId());
            pstmt.setString(2, job.getName());
            pstmt.setInt(3, job.getHiringNum());
            pstmt.setString(4, job.getSalary());
            pstmt.setString(5, job.getLocation());
            pstmt.setString(6, job.getDescription());
            // 处理日期，允许为null
            if (job.getDeadline() != null) {
                pstmt.setDate(7, new java.sql.Date(job.getDeadline().getTime()));
            } else {
                pstmt.setNull(7, Types.DATE);
            }
            pstmt.setString(8, job.getState() != null ? job.getState() : "开放");
            pstmt.setString(9, job.getType());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows == 0) return 0;

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }
        }
        return 0;
    }

    @Override
    public boolean delete(int jobId) throws SQLException {
        String sql = "DELETE FROM tb_job WHERE job_id = ?";
        try (Connection connection = DBUtils.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, jobId);
            return pstmt.executeUpdate() > 0;
        }
    }

    @Override
    public boolean update(Job job) throws SQLException {
        String sql = "UPDATE tb_job SET company_id = ?, name = ?, hiring_num = ?, salary = ?, location = ?, description = ?, deadline = ?, state = ?, type = ? WHERE job_id = ?";
        try (Connection connection = DBUtils.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, job.getCompanyId());
            pstmt.setString(2, job.getName());
            pstmt.setInt(3, job.getHiringNum());
            pstmt.setString(4, job.getSalary());
            pstmt.setString(5, job.getLocation());
            pstmt.setString(6, job.getDescription());
            // 处理日期，允许为null
            if (job.getDeadline() != null) {
                pstmt.setDate(7, new java.sql.Date(job.getDeadline().getTime()));
            } else {
                pstmt.setNull(7, Types.DATE);
            }
            pstmt.setString(8, job.getState());
            pstmt.setString(9, job.getType());
            pstmt.setInt(10, job.getJobId());

            return pstmt.executeUpdate() > 0;
        }
    }

    @Override
    public Job findById(int jobId) throws SQLException {
        String sql = "SELECT * FROM tb_job WHERE job_id = ?";
        try (Connection connection = DBUtils.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, jobId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToJob(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Job> findByCompanyId(int companyId) throws SQLException {
        String sql = "SELECT * FROM tb_job WHERE company_id = ?";
        List<Job> jobs = new ArrayList<>();
        try (Connection connection = DBUtils.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, companyId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    jobs.add(mapResultSetToJob(rs));
                }
            }
        }
        return jobs;
    }

    @Override
    public List<Job> findAll() throws SQLException {
        String sql = "SELECT * FROM tb_job ORDER BY job_id";
        List<Job> jobs = new ArrayList<>();
        try (Connection connection = DBUtils.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                jobs.add(mapResultSetToJob(rs));
            }
        }
        return jobs;
    }

    @Override
    public List<Job> findByPage(int offset, int limit) throws SQLException {
        String sql = "SELECT * FROM tb_job ORDER BY job_id LIMIT ? OFFSET ?";
        List<Job> jobs = new ArrayList<>();
        try (Connection connection = DBUtils.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, limit);
            pstmt.setInt(2, offset);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    jobs.add(mapResultSetToJob(rs));
                }
            }
        }
        return jobs;
    }

    @Override
    public int count() throws SQLException {
        String sql = "SELECT COUNT(*) FROM tb_job";
        try (Connection connection = DBUtils.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    @Override
    public List<Job> findByName(String name) throws SQLException {
        String sql = "SELECT * FROM tb_job WHERE name LIKE ?";
        List<Job> jobs = new ArrayList<>();
        try (Connection connection = DBUtils.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, "%" + name + "%");
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    jobs.add(mapResultSetToJob(rs));
                }
            }
        }
        return jobs;
    }

    @Override
    public List<Job> findByState(String state) throws SQLException {
        String sql = "SELECT * FROM tb_job WHERE state = ?";
        List<Job> jobs = new ArrayList<>();
        try (Connection connection = DBUtils.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, state);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    jobs.add(mapResultSetToJob(rs));
                }
            }
        }
        return jobs;
    }

    private Job mapResultSetToJob(ResultSet rs) throws SQLException {
        Job job = new Job();
        job.setJobId(rs.getInt("job_id"));
        job.setCompanyId(rs.getInt("company_id"));
        job.setName(rs.getString("name"));
        job.setHiringNum(rs.getInt("hiring_num"));
        job.setSalary(rs.getString("salary"));
        job.setLocation(rs.getString("location"));
        job.setDescription(rs.getString("description"));
        // 处理日期字段，允许为null
        java.sql.Date sqlDate = rs.getDate("deadline");
        if (sqlDate != null) {
            job.setDeadline(new java.util.Date(sqlDate.getTime()));
        } else {
            job.setDeadline(null);
        }
        job.setState(rs.getString("state"));
        job.setType(rs.getString("type")); // 新增：职位类型
        return job;
    }

    @Override
    public List<Job> findByCompanyIdWithPagination(int companyId, int offset, int limit) throws SQLException {
        String sql = "SELECT * FROM tb_job WHERE company_id = ? ORDER BY job_id DESC LIMIT ? OFFSET ?";
        List<Job> jobs = new ArrayList<>();
        try (Connection connection = DBUtils.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, companyId);
            pstmt.setInt(2, limit);
            pstmt.setInt(3, offset);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    jobs.add(mapResultSetToJob(rs));
                }
            }
        }
        return jobs;
    }

    @Override
    public int countByCompanyId(int companyId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM tb_job WHERE company_id = ?";
        try (Connection connection = DBUtils.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, companyId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    @Override
    public List<Job> findByCompanyIdAndSearch(int companyId, String searchPattern, int offset, int limit) throws SQLException {
        String sql = "SELECT * FROM tb_job WHERE company_id = ? AND (name LIKE ? OR location LIKE ? OR description LIKE ?) ORDER BY job_id DESC LIMIT ? OFFSET ?";
        List<Job> jobs = new ArrayList<>();
        try (Connection connection = DBUtils.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {
            String pattern = "%" + searchPattern + "%";
            pstmt.setInt(1, companyId);
            pstmt.setString(2, pattern);
            pstmt.setString(3, pattern);
            pstmt.setString(4, pattern);
            pstmt.setInt(5, limit);
            pstmt.setInt(6, offset);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    jobs.add(mapResultSetToJob(rs));
                }
            }
        }
        return jobs;
    }

    @Override
    public int countByCompanyIdAndSearch(int companyId, String searchPattern) throws SQLException {
        String sql = "SELECT COUNT(*) FROM tb_job WHERE company_id = ? AND (name LIKE ? OR location LIKE ? OR description LIKE ?)";
        try (Connection connection = DBUtils.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {
            String pattern = "%" + searchPattern + "%";
            pstmt.setInt(1, companyId);
            pstmt.setString(2, pattern);
            pstmt.setString(3, pattern);
            pstmt.setString(4, pattern);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }
}