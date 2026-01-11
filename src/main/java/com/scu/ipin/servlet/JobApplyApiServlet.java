package com.scu.ipin.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.scu.ipin.bean.JobApply;
import com.scu.ipin.bean.Applicant;
import com.scu.ipin.dao.JobApplyDAO;
import com.scu.ipin.dao.impl.JobApplyDAOImpl;
import com.scu.ipin.util.JsonResponseUtil;
import com.scu.ipin.dao.JobDAO;
import com.scu.ipin.dao.impl.JobDAOImpl;
import com.scu.ipin.bean.Job;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/JobApplyApiServlet")
public class JobApplyApiServlet extends HttpServlet {
    private final JobApplyDAO jobApplyDAO = new JobApplyDAOImpl();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final JobDAO jobDAO = new JobDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        Map<String, Object> result = new HashMap<>();

        try {
            // 获取当前登录用户的applicant_id
            HttpSession session = request.getSession(false);
            Applicant applicant = (session != null) ? (Applicant) session.getAttribute("applicant") : null;
            if (applicant == null) {
                JsonResponseUtil.writeError(response, 401, "用户未登录");
                return;
            }
            int applicantId = applicant.getApplicantId();

            // 获取分页参数
            int page = 1;
            int pageSize = 10;
            try {
                String pageStr = request.getParameter("page");
                String pageSizeStr = request.getParameter("pageSize");
                if (pageStr != null && !pageStr.trim().isEmpty()) {
                    page = Integer.parseInt(pageStr);
                }
                if (pageSizeStr != null && !pageSizeStr.trim().isEmpty()) {
                    pageSize = Integer.parseInt(pageSizeStr);
                }
            } catch (NumberFormatException e) {
                JsonResponseUtil.writeError(response, 400, "分页参数格式错误");
                return;
            }

            // 获取搜索参数
            String search = request.getParameter("search");
            
            List<JobApply> pageList;
            int total;
            int totalPages;

            if (search != null && !search.trim().isEmpty()) {
                // 带搜索的分页查询
                int offset = (page - 1) * pageSize;
                pageList = jobApplyDAO.findByApplicantIdAndSearch(applicantId, search.trim(), offset, pageSize);
                total = jobApplyDAO.countByApplicantIdAndSearch(applicantId, search.trim());
            } else {
                // 普通分页查询
                int offset = (page - 1) * pageSize;
                pageList = jobApplyDAO.findByApplicantIdWithPagination(applicantId, offset, pageSize);
                total = jobApplyDAO.countByApplicantId(applicantId);
            }

            totalPages = (int) Math.ceil((double) total / pageSize);

            // 构造前端需要的字段格式
            List<Map<String, Object>> pageListForFront = new java.util.ArrayList<>();
            for (JobApply jobApply : pageList) {
                Map<String, Object> map = new HashMap<>();
                map.put("applyId", jobApply.getApplyId());
                map.put("jobId", jobApply.getJobId());
                map.put("jobName", getJobNameById(jobApply.getJobId())); // 获取职位名称
                map.put("applyDate", jobApply.getApplyDate());
                map.put("applyState", jobApply.getApplyState());
                map.put("applyStateText", getApplyStateText(jobApply.getApplyState()));
                map.put("isActive", jobApply.isActive());
                map.put("handleDate", jobApply.getHandleDate());
                map.put("comment", jobApply.getComment());
                pageListForFront.add(map);
            }

            result.put("success", true);
            result.put("data", pageListForFront);
            result.put("total", total);
            result.put("totalPages", totalPages);
            result.put("page", page);

        } catch (Exception e) {
            JsonResponseUtil.writeError(response, 500, "查询失败: " + e.getMessage());
            return;
        }

        JsonResponseUtil.writeSuccess(response, result);
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        Map<String, Object> result = new HashMap<>();

        try {
            String applyIdStr = request.getParameter("applyId");
            if (applyIdStr == null || applyIdStr.trim().isEmpty()) {
                JsonResponseUtil.writeError(response, 400, "申请ID不能为空");
                return;
            }

            int applyId = Integer.parseInt(applyIdStr);
            
            // 验证当前用户是否有权限删除此申请
            HttpSession session = request.getSession(false);
            Applicant applicant = (session != null) ? (Applicant) session.getAttribute("applicant") : null;
            if (applicant == null) {
                JsonResponseUtil.writeError(response, 401, "用户未登录");
                return;
            }
            int applicantId = applicant.getApplicantId();

            JobApply jobApply = jobApplyDAO.getJobApplyById(applyId);
            if (jobApply == null || jobApply.getApplicantId() != applicantId) {
                JsonResponseUtil.writeError(response, 403, "无权删除此申请");
                return;
            }

            // 只有待处理(0)或拒绝(2)状态可以撤销，其他状态禁止撤销
            if (jobApply.getApplyState() != 0 && jobApply.getApplyState() != 2) {
                JsonResponseUtil.writeError(response, 403, "该申请已通过或已撤销，不能撤销或删除");
                return;
            }

            jobApplyDAO.deleteJobApply(applyId);
            // 兼容前端code判断
            result.put("code", 200);
            result.put("success", true);
            result.put("message", "删除成功");
            JsonResponseUtil.writeSuccess(response, result);

        } catch (NumberFormatException e) {
            JsonResponseUtil.writeError(response, 400, "申请ID格式错误");
        } catch (Exception e) {
            JsonResponseUtil.writeError(response, 500, "删除失败: " + e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        Map<String, Object> result = new HashMap<>();
        try {
            // 获取当前登录用户applicant_id
            HttpSession session = request.getSession(false);
            Applicant applicant = (session != null) ? (Applicant) session.getAttribute("applicant") : null;
            if (applicant == null) {
                JsonResponseUtil.writeError(response, 401, "用户未登录");
                return;
            }
            int applicantId = applicant.getApplicantId();

            // 获取jobId参数
            String jobIdStr = request.getParameter("jobId");
            if (jobIdStr == null || jobIdStr.trim().isEmpty()) {
                JsonResponseUtil.writeError(response, 400, "缺少职位ID");
                return;
            }
            int jobId = Integer.parseInt(jobIdStr);

            // 校验职位状态
            Job job = null;
            try {
                job = jobDAO.findById(jobId);
            } catch (Exception e) {
                JsonResponseUtil.writeError(response, 500, "查询职位信息失败: " + e.getMessage());
                return;
            }
            if (job == null) {
                JsonResponseUtil.writeError(response, 404, "职位不存在");
                return;
            }
            if (!"开放".equals(job.getState())) {
                JsonResponseUtil.writeError(response, 403, "该职位已关闭，无法申请");
                return;
            }

            // 获取resumeId参数
            String resumeIdStr = request.getParameter("resumeId");
            if (resumeIdStr == null || resumeIdStr.trim().isEmpty()) {
                JsonResponseUtil.writeError(response, 400, "缺少简历ID");
                return;
            }
            int resumeId = Integer.parseInt(resumeIdStr);

            // 检查是否已申请过该职位
            List<JobApply> existList = jobApplyDAO.getJobApplyByApplicantId(applicantId);
            boolean alreadyApplied = false;
            for (JobApply ja : existList) {
                if (ja.getJobId() == jobId && ja.isActive()) {
                    alreadyApplied = true;
                    break;
                }
            }
            if (alreadyApplied) {
                JsonResponseUtil.writeError(response, 409, "您已申请过该职位");
                return;
            }

            // 新建JobApply对象
            JobApply jobApply = new JobApply();
            jobApply.setJobId(jobId);
            jobApply.setApplicantId(applicantId);
            jobApply.setResumeId(resumeId);
            jobApply.setApplyState(0); // 0=待处理
            jobApply.setActive(true);
            jobApply.setHandleDate(null);
            jobApply.setComment("应聘职位");

            // 插入数据库
            boolean success = jobApplyDAO.addJobApply(jobApply);
            if (success) {
                result.put("success", true);
                result.put("message", "申请成功");
            } else {
                JsonResponseUtil.writeError(response, 500, "数据库写入失败");
                return;
            }
        } catch (Exception e) {
            JsonResponseUtil.writeError(response, 500, "申请失败: " + e.getMessage());
            return;
        }
        JsonResponseUtil.writeSuccess(response, result);
    }

    // 根据职位ID获取职位名称
    private String getJobNameById(int jobId) {
        try {
            String sql = "SELECT name FROM tb_job WHERE job_id = ?";
            try (java.sql.Connection conn = com.scu.ipin.util.DBUtils.getConnection();
                 java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, jobId);
                try (java.sql.ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getString("name");
                    }
                }
            }
            return "未知职位";
        } catch (Exception e) {
            return "未知职位";
        }
    }

    // 根据申请状态获取状态文本
    private String getApplyStateText(int applyState) {
        switch (applyState) {
            case 0:
                return "待处理";
            case 1:
                return "已通过";
            case 2:
                return "已拒绝";
            default:
                return "未知状态";
        }
    }
} 