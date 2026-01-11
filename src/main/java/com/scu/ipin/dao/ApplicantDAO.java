package com.scu.ipin.dao;

import java.util.List;
import com.scu.ipin.bean.Applicant;

public interface ApplicantDAO {

    /**
     * 新增求职者账号
     * @param applicant 求职者信息
     * @return 新增成功返回生成的ID，失败返回0
     */
    int insert(Applicant applicant);

    /**
     * 根据ID删除求职者账号
     * @param applicantId 求职者ID
     * @return 删除成功返回1，失败返回0
     */
    int deleteById(Integer applicantId);

    /**
     * 更新求职者账号信息
     * @param applicant 求职者信息
     * @return 更新成功返回1，失败返回0
     */
    int update(Applicant applicant);

    /**
     * 根据ID查询求职者账号
     * @param applicantId 求职者ID
     * @return 求职者信息，不存在返回null
     */
    Applicant findById(Integer applicantId);

    /**
     * 根据邮箱查询求职者账号
     * @param email 邮箱
     * @return 求职者信息，不存在返回null
     */
    Applicant findByEmail(String email);

    /**
     * 根据用户名查询求职者账号
     * @param name 用户名
     * @return 求职者信息列表
     */
    List<Applicant> findByName(String name);

    /**
     * 查询所有求职者账号
     * @return 求职者列表
     */
    List<Applicant> findAll();

    /**
     * 根据状态查询求职者账号
     * @param state 状态（启用/禁用）
     * @return 求职者列表
     */
    List<Applicant> findByState(String state);

    /**
     * 分页查询求职者账号
     * @param offset 偏移量
     * @param limit 每页数量
     * @return 求职者列表
     */
    List<Applicant> findByPage(int offset, int limit);

    /**
     * 统计求职者总数
     * @return 求职者总数
     */
    int count();

    /**
     * 验证登录
     * @param email 邮箱
     * @param password 密码
     * @return 验证成功返回求职者信息，失败返回null
     */
    Applicant validateLogin(String email, String password);
}
