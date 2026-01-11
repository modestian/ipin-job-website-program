package com.scu.ipin.dao;

import com.scu.ipin.bean.Job;

import java.sql.SQLException;
import java.util.List;

public interface JobDAO {
    // 插入新职位，返回生成的ID
    int insert(Job job) throws SQLException;

    // 根据ID删除职位，返回是否成功
    boolean delete(int jobId) throws SQLException;

    // 更新职位信息，返回是否成功
    boolean update(Job job) throws SQLException;

    // 根据ID查找职位
    Job findById(int jobId) throws SQLException;

    // 根据公司ID查询职位列表
    List<Job> findByCompanyId(int companyId) throws SQLException;

    // 查询所有职位列表
    List<Job> findAll() throws SQLException;

    // 分页查询职位，offset起始位置，limit条数
    List<Job> findByPage(int offset, int limit) throws SQLException;

    // 查询职位总数
    int count() throws SQLException;

    // 根据名称搜索职位
    List<Job> findByName(String name) throws SQLException;

    // 根据状态查询职位
    List<Job> findByState(String state) throws SQLException;
    
    // 新增企业端需要的方法
    List<Job> findByCompanyIdWithPagination(int companyId, int offset, int limit) throws SQLException;
    int countByCompanyId(int companyId) throws SQLException;
    List<Job> findByCompanyIdAndSearch(int companyId, String searchPattern, int offset, int limit) throws SQLException;
    int countByCompanyIdAndSearch(int companyId, String searchPattern) throws SQLException;
}
