package com.scu.ipin.dao;

import com.scu.ipin.bean.Company;
import java.sql.SQLException;
import java.util.List;

public interface CompanyDAO {
    // 新增企业，返回自增主键ID
    int insert(Company company) throws SQLException;

    // 根据企业ID查询企业信息
    Company findById(int id) throws SQLException;

    // 根据用户ID查询企业信息（一个用户对应一个企业）
    Company findByUserId(int userId) throws SQLException;

    // 更新企业信息，返回受影响的行数
    boolean update(Company company) throws SQLException;

    // 根据企业ID删除企业，返回是否成功
    boolean delete(int id) throws SQLException;

    // 查询所有企业
    List<Company> findAll() throws SQLException;

    // 分页查询企业，offset起始位置，limit查询条数
    List<Company> findByPage(int offset, int limit) throws SQLException;

    // 查询企业数量
    int count() throws SQLException;

    // 根据企业名称模糊查询，返回匹配企业列表
    List<Company> findByNameLike(String namePattern) throws SQLException;

    List<Company> findByMultipleFields(String keyword) throws SQLException;

    /**
     * 增加企业浏览次数
     * @param companyId 企业ID
     * @return 是否更新成功
     * @throws SQLException SQL异常
     */
    boolean incrementViewCount(int companyId) throws SQLException;

}
