package com.scu.ipin.dao;

import com.scu.ipin.bean.JobApply;

import java.util.List;

public interface JobApplyDAO {
    boolean addJobApply(JobApply jobApply);
    void updateJobApply(JobApply jobApply);
    void deleteJobApply(int applyId);
    JobApply getJobApplyById(int applyId);
    List<JobApply> getJobApplyByJobId(int jobId);
    List<JobApply> getJobApplyByApplicantId(int applicantId);
    List<JobApply> getAllJobApplies();
    
    // 新增分页和搜索方法
    List<JobApply> findByApplicantIdWithPagination(int applicantId, int offset, int limit) throws Exception;
    int countByApplicantId(int applicantId) throws Exception;
    List<JobApply> findByApplicantIdAndSearch(int applicantId, String searchPattern, int offset, int limit) throws Exception;
    int countByApplicantIdAndSearch(int applicantId, String searchPattern) throws Exception;
    
    // 新增企业端需要的方法
    List<JobApply> findByCompanyIdWithPagination(int companyId, int offset, int limit) throws Exception;
    int countByCompanyId(int companyId) throws Exception;
    List<JobApply> findByCompanyIdAndSearch(int companyId, String searchPattern, int offset, int limit) throws Exception;
    int countByCompanyIdAndSearch(int companyId, String searchPattern) throws Exception;
    
    // 新增基础方法
    JobApply findById(int applyId) throws Exception;
    boolean update(JobApply jobApply) throws Exception;
}
