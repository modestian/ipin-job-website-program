package com.scu.ipin.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.scu.ipin.dao.impl.ApplicantDAOImpl;
import com.scu.ipin.dao.impl.ApplicantProfileDAOImpl;
import com.scu.ipin.dao.impl.ResumeBasicDAOImpl;
import com.scu.ipin.bean.Applicant;
import com.scu.ipin.bean.ApplicantProfile;
import com.scu.ipin.bean.ResumeBasic;
import com.scu.ipin.util.JsonResponseUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/AdminApplicantApiServlet")
public class AdminApplicantApiServlet extends HttpServlet {
    private ApplicantDAOImpl applicantDAO;
    private ApplicantProfileDAOImpl applicantProfileDAO;
    private ResumeBasicDAOImpl resumeBasicDAO;
    private ObjectMapper objectMapper;

    @Override
    public void init() throws ServletException {
        applicantDAO = new ApplicantDAOImpl();
        try {
            applicantProfileDAO = new ApplicantProfileDAOImpl(com.scu.ipin.util.DBUtils.getConnection());
        } catch (SQLException e) {
            throw new ServletException("无法初始化ApplicantProfileDAO", e);
        }
        resumeBasicDAO = new ResumeBasicDAOImpl();
        objectMapper = new ObjectMapper();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        
        try {
            // 检查是否是查询单个求职者详情
            String applicantId = request.getParameter("applicantId");
            if (applicantId != null) {
                // 查询单个求职者详情
                try {
                    int id = Integer.parseInt(applicantId);
                    Applicant applicant = applicantDAO.findById(id);
                    
                    if (applicant != null) {
                        // 获取求职者档案信息
                        ApplicantProfile profile = applicantProfileDAO.findByApplicantId(id);
                        
                        // 获取简历基本信息
                        List<ResumeBasic> resumes = resumeBasicDAO.findByApplicantId(id);
                        
                        // 合并数据
                        Map<String, Object> applicantData = new HashMap<>();
                        applicantData.put("applicantId", applicant.getApplicantId());
                        applicantData.put("name", applicant.getName());
                        applicantData.put("email", applicant.getEmail());
                        applicantData.put("realname", applicant.getRealname());
                        applicantData.put("state", applicant.getState());
                        
                        // 添加档案信息
                        if (profile != null) {
                            applicantData.put("intendedPosition", profile.getIntendedPosition());
                            applicantData.put("expectedSalary", profile.getExpectedSalary());
                            applicantData.put("preferredCity", profile.getPreferredCity());
                            applicantData.put("employmentType", profile.getEmploymentType());
                            applicantData.put("availability", profile.getAvailability());
                            applicantData.put("selfIntro", profile.getSelfIntro());
                            applicantData.put("avatar", profile.getAvatar());
                        }
                        
                        // 添加简历信息
                        if (resumes != null && !resumes.isEmpty()) {
                            ResumeBasic resume = resumes.get(0); // 取第一个简历
                            applicantData.put("resumeId", resume.getResumeId());
                            applicantData.put("gender", resume.getGender());
                            applicantData.put("birthday", resume.getBirthday());
                            applicantData.put("currentLocation", resume.getCurrentLocation());
                            applicantData.put("residentLocation", resume.getResidentLocation());
                            applicantData.put("intention", resume.getIntention());
                            applicantData.put("experienceSummary", resume.getExperienceSummary());
                        }
                        
                        Map<String, Object> result = new HashMap<>();
                        result.put("success", true);
                        result.put("data", applicantData);
                        response.getWriter().write(objectMapper.writeValueAsString(result));
                    } else {
                        Map<String, Object> errorResult = new HashMap<>();
                        errorResult.put("success", false);
                        errorResult.put("message", "未找到指定的求职者");
                        response.getWriter().write(objectMapper.writeValueAsString(errorResult));
                    }
                } catch (NumberFormatException e) {
                    Map<String, Object> errorResult = new HashMap<>();
                    errorResult.put("success", false);
                    errorResult.put("message", "求职者ID格式错误");
                    response.getWriter().write(objectMapper.writeValueAsString(errorResult));
                }
                return;
            }
            
            // 原有的分页查询逻辑
            String pageStr = request.getParameter("page");
            String pageSizeStr = request.getParameter("pageSize");
            String searchTerm = request.getParameter("search");
            
            int page = pageStr != null ? Integer.parseInt(pageStr) : 1;
            int pageSize = pageSizeStr != null ? Integer.parseInt(pageSizeStr) : 5;
            int offset = (page - 1) * pageSize;
            
            List<Applicant> applicants;
            int total;
            
            if (searchTerm != null && !searchTerm.trim().isEmpty()) {
                applicants = applicantDAO.findByNameOrRealnameLike(searchTerm);
                total = applicants.size();
                int endIndex = Math.min(offset + pageSize, applicants.size());
                applicants = applicants.subList(offset, endIndex);
            } else {
                applicants = applicantDAO.findByPage(offset, pageSize);
                total = applicantDAO.count();
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", applicants);
            result.put("total", total);
            result.put("page", page);
            result.put("pageSize", pageSize);
            result.put("totalPages", (int) Math.ceil((double) total / pageSize));
            
            String jsonResponse = objectMapper.writeValueAsString(result);
            response.getWriter().write(jsonResponse);
            
        } catch (NumberFormatException e) {
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("success", false);
            errorResult.put("message", "参数格式错误");
            response.getWriter().write(objectMapper.writeValueAsString(errorResult));
        } catch (Exception e) {
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("success", false);
            errorResult.put("message", "系统错误: " + e.getMessage());
            response.getWriter().write(objectMapper.writeValueAsString(errorResult));
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        
        try {
            String applicantIdStr = request.getParameter("applicantId");
            if (applicantIdStr == null) {
                JsonResponseUtil.writeError(response, 400, "缺少求职者ID参数");
                return;
            }
            
            int applicantId;
            try {
                applicantId = Integer.parseInt(applicantIdStr);
            } catch (NumberFormatException e) {
                Map<String, Object> errorResult = new HashMap<>();
                errorResult.put("success", false);
                errorResult.put("message", "求职者ID格式错误");
                response.getWriter().write(objectMapper.writeValueAsString(errorResult));
                return;
            }
            boolean success = applicantDAO.delete(applicantId);
            Map<String, Object> result = new HashMap<>();
            result.put("success", success);
            result.put("message", success ? "删除成功" : "删除失败");
            response.getWriter().write(objectMapper.writeValueAsString(result));
        } catch (Exception e) {
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("success", false);
            errorResult.put("message", "系统错误: " + e.getMessage());
            response.getWriter().write(objectMapper.writeValueAsString(errorResult));
        }
    }
} 