package com.scu.ipin.dao;

import java.util.List;
import com.scu.ipin.bean.ApplicantProfile;

public interface ApplicantProfileDAO {

    /**
     * 新增求职者个人信息
     * @param profile 个人信息
     * @return 新增成功返回生成的ID，失败返回0
     */
    int insert(ApplicantProfile profile);

    /**
     * 根据ID删除求职者个人信息
     * @param profileId 个人信息ID
     * @return 删除成功返回1，失败返回0
     */
    int deleteById(Integer profileId);

    /**
     * 根据求职者ID删除个人信息
     * @param applicantId 求职者ID
     * @return 删除成功返回1，失败返回0
     */
    int deleteByApplicantId(Integer applicantId);

    /**
     * 更新求职者个人信息
     * @param profile 个人信息
     * @return 更新成功返回1，失败返回0
     */
    int update(ApplicantProfile profile);

    /**
     * 根据ID查询求职者个人信息
     * @param profileId 个人信息ID
     * @return 个人信息，不存在返回null
     */
    ApplicantProfile findById(Integer profileId);

    /**
     * 根据求职者ID查询个人信息
     * @param applicantId 求职者ID
     * @return 个人信息，不存在返回null
     */
    ApplicantProfile findByApplicantId(Integer applicantId);

    /**
     * 根据意向职位查询个人信息
     * @param intendedPosition 意向职位
     * @return 个人信息列表
     */
    List<ApplicantProfile> findByIntendedPosition(String intendedPosition);

    /**
     * 根据意向城市查询个人信息
     * @param preferredCity 意向城市
     * @return 个人信息列表
     */
    List<ApplicantProfile> findByPreferredCity(String preferredCity);

    /**
     * 根据就业类型查询个人信息
     * @param employmentType 就业类型
     * @return 个人信息列表
     */
    List<ApplicantProfile> findByEmploymentType(String employmentType);

    /**
     * 查询所有求职者个人信息
     * @return 个人信息列表
     */
    List<ApplicantProfile> findAll();
}
