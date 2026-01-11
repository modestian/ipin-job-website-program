package com.scu.ipin.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.scu.ipin.bean.JobApply;
import com.scu.ipin.bean.Job;
import com.scu.ipin.dao.impl.JobApplyDAOImpl;
import com.scu.ipin.dao.impl.JobDAOImpl;
import com.scu.ipin.dao.impl.ApplicantDAOImpl;
import com.scu.ipin.bean.Applicant;
import com.scu.ipin.dao.impl.CompanyDAOImpl;
import com.scu.ipin.bean.Company;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.*;

@WebServlet("/AdminApplicationApiServlet")
public class AdminApplicationApiServlet extends HttpServlet {
    private JobApplyDAOImpl jobApplyDAO;
    private JobDAOImpl jobDAO;
    private ApplicantDAOImpl applicantDAO;
    private CompanyDAOImpl companyDAO;
    private ObjectMapper objectMapper;

    @Override
    public void init() throws ServletException {
        jobApplyDAO = new JobApplyDAOImpl();
        jobDAO = new JobDAOImpl();
        applicantDAO = new ApplicantDAOImpl();
        companyDAO = new CompanyDAOImpl();
        objectMapper = new ObjectMapper();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        try {
            String applyIdStr = request.getParameter("applyId");
            if (applyIdStr != null) {
                int applyId = Integer.parseInt(applyIdStr);
                JobApply jobApply = jobApplyDAO.getJobApplyById(applyId);
                Map<String, Object> result = new HashMap<>();
                if (jobApply != null) {
                    Map<String, Object> data = jobApplyToMap(jobApply);
                    result.put("success", true);
                    result.put("data", data);
                } else {
                    result.put("success", false);
                    result.put("message", "未找到该申请");
                }
                response.getWriter().write(objectMapper.writeValueAsString(result));
                return;
            }
            // 分页参数
            String pageStr = request.getParameter("page");
            String pageSizeStr = request.getParameter("pageSize");
            String searchTerm = request.getParameter("search");
            int page = pageStr != null ? Integer.parseInt(pageStr) : 1;
            int pageSize = pageSizeStr != null ? Integer.parseInt(pageSizeStr) : 10;
            int offset = (page - 1) * pageSize;
            List<JobApply> applies = jobApplyDAO.getAllJobApplies();
            // 搜索
            if (searchTerm != null && !searchTerm.trim().isEmpty()) {
                String lower = searchTerm.toLowerCase();
                applies = filterApplies(applies, lower);
            }
            int total = applies.size();
            int endIndex = Math.min(offset + pageSize, applies.size());
            List<JobApply> pageList = offset < applies.size() ? applies.subList(offset, endIndex) : new ArrayList<>();
            List<Map<String, Object>> dataList = new ArrayList<>();
            for (JobApply apply : pageList) {
                dataList.add(jobApplyToMap(apply));
            }
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", dataList);
            result.put("total", total);
            result.put("page", page);
            result.put("pageSize", pageSize);
            result.put("totalPages", (int) Math.ceil((double) total / pageSize));
            response.getWriter().write(objectMapper.writeValueAsString(result));
        } catch (Exception e) {
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("success", false);
            errorResult.put("message", "查询失败: " + e.getMessage());
            response.getWriter().write(objectMapper.writeValueAsString(errorResult));
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        Map<String, Object> result = new HashMap<>();
        try {
            String applyIdStr = request.getParameter("applyId");
            if (applyIdStr == null) {
                result.put("success", false);
                result.put("message", "缺少applyId参数");
            } else {
                int applyId = Integer.parseInt(applyIdStr);
                jobApplyDAO.deleteJobApply(applyId);
                result.put("success", true);
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "删除失败: " + e.getMessage());
        }
        response.getWriter().write(objectMapper.writeValueAsString(result));
    }

    private Map<String, Object> jobApplyToMap(JobApply apply) {
        Map<String, Object> map = new HashMap<>();
        map.put("applyId", apply.getApplyId());
        map.put("jobId", apply.getJobId());
        map.put("applicantId", apply.getApplicantId());
        map.put("resumeId", apply.getResumeId());
        map.put("applyDate", apply.getApplyDate());
        map.put("applyState", apply.getApplyState());
        // 查询职位名称
        String jobName = "-";
        Integer companyId = null;
        String companyName = "-";
        try {
            Job job = jobDAO.findById(apply.getJobId());
            if (job != null) {
                jobName = job.getName();
                companyId = job.getCompanyId();
            }
        } catch (Exception ignored) {}
        map.put("jobName", jobName);
        // 查询企业名称
        try {
            if (companyId != null) {
                Company company = companyDAO.findById(companyId);
                if (company != null && company.getName() != null) {
                    companyName = company.getName();
                }
            }
        } catch (Exception ignored) {}
        map.put("companyName", companyName);
        // 查询申请人姓名
        String applicantName = "-";
        try {
            Applicant applicant = applicantDAO.findById(apply.getApplicantId());
            if (applicant != null && applicant.getRealname() != null && !applicant.getRealname().isEmpty()) {
                applicantName = applicant.getRealname();
            } else if (applicant != null && applicant.getName() != null) {
                applicantName = applicant.getName();
            }
        } catch (Exception ignored) {}
        map.put("applicantName", applicantName);
        map.put("handleDate", apply.getHandleDate());
        map.put("comment", apply.getComment());
        return map;
    }

    private List<JobApply> filterApplies(List<JobApply> applies, String search) {
        List<JobApply> filtered = new ArrayList<>();
        for (JobApply apply : applies) {
            String jobName = "";
            try {
                Job job = jobDAO.findById(apply.getJobId());
                if (job != null) jobName = job.getName();
            } catch (Exception ignored) {}
            if (String.valueOf(apply.getApplyId()).contains(search)
                    || String.valueOf(apply.getApplicantId()).contains(search)
                    || jobName.toLowerCase().contains(search)) {
                filtered.add(apply);
            }
        }
        return filtered;
    }
} 