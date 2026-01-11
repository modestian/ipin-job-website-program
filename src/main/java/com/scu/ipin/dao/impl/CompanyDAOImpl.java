package com.scu.ipin.dao.impl;

import com.scu.ipin.bean.Company;
import com.scu.ipin.dao.CompanyDAO;
import com.scu.ipin.util.DBUtils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public  class CompanyDAOImpl implements CompanyDAO {

    private final Connection connection;

    // 无参构造器（用于Servlet等生产环境）
    public CompanyDAOImpl() {
        try {
            this.connection = DBUtils.getConnection();
        } catch (SQLException e) {
            throw new RuntimeException("无法获取数据库连接", e);
        }
    }

    // 带参构造器（用于测试环境）
    public CompanyDAOImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public int insert(Company company) throws SQLException {
        String sql = "INSERT INTO tb_company (user_id, name, area, size, type, brief, company_img, view_count) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, company.getUserId());
            pstmt.setString(2, company.getName());
            pstmt.setString(3, company.getArea());
            pstmt.setString(4, company.getSize());
            pstmt.setString(5, company.getType());
            pstmt.setString(6, company.getBrief());
            pstmt.setString(7, company.getCompanyImg());
            pstmt.setInt(8, company.getViewCount());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
        }
        return 0;
    }

    @Override
    public Company findById(int id) throws SQLException {
        String sql = "SELECT * FROM tb_company WHERE company_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToCompany(rs);
                }
            }
        }
        return null;
    }

    @Override
    public Company findByUserId(int userId) throws SQLException {
        String sql = "SELECT * FROM tb_company WHERE user_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToCompany(rs);
                }
            }
        }
        return null;
    }

    @Override
    public boolean update(Company company) throws SQLException {
        String sql = "UPDATE tb_company SET user_id = ?, name = ?, area = ?, size = ?, type = ?, brief = ?, company_img = ?, view_count = ? " +
                "WHERE company_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, company.getUserId());
            pstmt.setString(2, company.getName());
            pstmt.setString(3, company.getArea());
            pstmt.setString(4, company.getSize());
            pstmt.setString(5, company.getType());
            pstmt.setString(6, company.getBrief());
            pstmt.setString(7, company.getCompanyImg());
            pstmt.setInt(8, company.getViewCount());
            pstmt.setInt(9, company.getCompanyId());

            return pstmt.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM tb_company WHERE company_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        }
    }

    @Override
    public List<Company> findAll() throws SQLException {
        String sql = "SELECT * FROM tb_company ORDER BY company_id";
        List<Company> list = new ArrayList<>();
        try (PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToCompany(rs));
            }
        }
        return list;
    }

    @Override
    public List<Company> findByPage(int offset, int limit) throws SQLException {
        String sql = "SELECT * FROM tb_company ORDER BY company_id LIMIT ? OFFSET ?";
        List<Company> list = new ArrayList<>();
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, limit);
            pstmt.setInt(2, offset);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToCompany(rs));
                }
            }
        }
        return list;
    }

    @Override
    public int count() throws SQLException {
        String sql = "SELECT COUNT(*) FROM tb_company";
        try (PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    @Override
    public List<Company> findByNameLike(String namePattern) throws SQLException {
        String sql = "SELECT * FROM tb_company WHERE name LIKE ? ORDER BY company_id";
        List<Company> list = new ArrayList<>();
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, "%" + namePattern + "%");
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToCompany(rs));
                }
            }
        }
        return list;
    }

    private Company mapResultSetToCompany(ResultSet rs) throws SQLException {
        Company company = new Company();
        company.setCompanyId(rs.getInt("company_id"));
        company.setUserId(rs.getInt("user_id"));
        company.setName(rs.getString("name"));
        company.setArea(rs.getString("area"));
        company.setSize(rs.getString("size"));
        company.setType(rs.getString("type"));
        company.setBrief(rs.getString("brief"));
        company.setCompanyImg(rs.getString("company_img"));
        int viewCount = rs.getInt("view_count");
        company.setViewCount(viewCount);

        return company;
    }

    @Override
    public List<Company> findByMultipleFields(String keyword) throws SQLException {
        String sql = "SELECT * FROM tb_company WHERE " +
                "name LIKE ? OR " +
                "area LIKE ? OR " +
                "type LIKE ? OR " +
                "brief LIKE ? " +
                "ORDER BY company_id";

        List<Company> companies = new ArrayList<>();
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            pstmt.setString(1, pattern);
            pstmt.setString(2, pattern);
            pstmt.setString(3, pattern);
            pstmt.setString(4, pattern);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    companies.add(mapResultSetToCompany(rs));
                }
            }
        }
        return companies;
    }

    /**
     * 增加企业浏览次数
     * @param companyId 企业ID
     * @return 是否更新成功
     * @throws SQLException SQL异常
     */
    public boolean incrementViewCount(int companyId) throws SQLException {
        String sql = "UPDATE tb_company SET view_count = view_count + 1 WHERE company_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, companyId);
            return pstmt.executeUpdate() > 0;
        }
    }
}

