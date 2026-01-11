package com.scu.ipin.dao;

import com.scu.ipin.bean.ResumeBasic;
import java.sql.SQLException;
import java.util.List;

public interface ResumeBasicDAO {
    // 新增简历，返回自增主键ID
    int insert(ResumeBasic resume) throws SQLException;

    // 根据简历ID查询简历信息
    ResumeBasic findById(int resumeId) throws SQLException;

    // 根据申请人ID查询简历信息
    List<ResumeBasic> findByApplicantId(int applicantId) throws SQLException;

    // 更新简历信息，返回是否成功
    boolean update(ResumeBasic resume) throws SQLException;

    // 根据简历ID删除简历，返回是否成功
    boolean delete(int resumeId) throws SQLException;

    // 查询所有简历
    List<ResumeBasic> findAll() throws SQLException;

    // 分页查询简历，offset起始位置，limit查询条数
    List<ResumeBasic> findByPage(int offset, int limit) throws SQLException;

    // 查询简历数量
    int count() throws SQLException;

    // 根据姓名或意向模糊查询，返回匹配简历列表
    List<ResumeBasic> findByNameOrIntentionLike(String searchPattern) throws SQLException;
}
