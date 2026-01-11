package com.scu.ipin.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.scu.ipin.bean.ResumeBasic;
import com.scu.ipin.dao.impl.ResumeBasicDAOImpl;
import com.scu.ipin.bean.Applicant;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.*;

@WebServlet("/ResumeApiServlet")
public class ResumeApiServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        Map<String, Object> result = new HashMap<>();
        try {
            HttpSession session = request.getSession(false);
            Applicant applicant = (session != null) ? (Applicant) session.getAttribute("applicant") : null;
            Object user = (session != null) ? session.getAttribute("user") : null;
            if (applicant == null && user == null) {
                result.put("success", false);
                result.put("message", "未登录或会话失效");
                new ObjectMapper().writeValue(response.getWriter(), result);
                return;
            }
            int applicantId = applicant != null ? applicant.getApplicantId() : -1;
            int page = 1;
            int pageSize = 5;
            try { page = Integer.parseInt(request.getParameter("page")); } catch (Exception ignored) {}
            try { pageSize = Integer.parseInt(request.getParameter("pageSize")); } catch (Exception ignored) {}

            ResumeBasicDAOImpl resumeDAO = new ResumeBasicDAOImpl();
            List<ResumeBasic> allResumes = applicant != null ? resumeDAO.findByApplicantId(applicantId) : new ArrayList<>();
            int total = allResumes.size();
            int totalPages = (int) Math.ceil((double) total / pageSize);
            int fromIndex = Math.max(0, (page - 1) * pageSize);
            int toIndex = Math.min(fromIndex + pageSize, total);
            List<ResumeBasic> pageList = fromIndex < toIndex ? allResumes.subList(fromIndex, toIndex) : new ArrayList<>();

            // 检查是否是获取单个简历
            String resumeIdStr = request.getParameter("resumeId");
            if (resumeIdStr != null) {
                // 获取单个简历
                int resumeId = Integer.parseInt(resumeIdStr);
                ResumeBasic resume = resumeDAO.findById(resumeId);
                if (resume != null) {
                    // 检查权限：求职者查看自己的简历，或企业用户查看任意简历（如需更细权限可补充）
                    boolean hasPermission = false;
                    if (applicant != null && resume.getApplicantId() == applicantId) {
                        hasPermission = true;
                    }
                    if (user != null && user.getClass().getSimpleName().equals("User")) {
                        hasPermission = true;
                    }
                    if (hasPermission) {
                        // 增加浏览量
                        resume.setViewCount(resume.getViewCount() + 1);
                        try {
                            resumeDAO.update(resume);
                        } catch (Exception e) {
                            // 忽略viewCount更新异常
                        }
                        Map<String, Object> resumeData = new HashMap<>();
                        resumeData.put("resumeId", resume.getResumeId());
                        resumeData.put("realname", resume.getRealname());
                        resumeData.put("email", resume.getEmail());
                        resumeData.put("phone", resume.getPhone());
                        resumeData.put("gender", resume.getGender());
                        resumeData.put("birthday", resume.getBirthday() != null ? resume.getBirthday().toString() : null);
                        resumeData.put("currentLocation", resume.getCurrentLocation());
                        resumeData.put("residentLocation", resume.getResidentLocation());
                        resumeData.put("intention", resume.getIntention());
                        resumeData.put("experienceSummary", resume.getExperienceSummary());
                        resumeData.put("viewCount", resume.getViewCount());
                        result.put("success", true);
                        result.put("data", resumeData);
                    } else {
                        result.put("success", false);
                        result.put("message", "简历不存在或无权限访问");
                    }
                } else {
                    result.put("success", false);
                    result.put("message", "简历不存在");
                }
            } else {
                // 获取简历列表
                // 构造前端需要的字段格式
                List<Map<String, Object>> pageListForFront = new ArrayList<>();
                for (ResumeBasic resume : pageList) {
                    Map<String, Object> map = new HashMap<>();
                    map.put("resumeId", resume.getResumeId());
                    map.put("realname", resume.getRealname()); // 真实姓名
                    map.put("name", resume.getRealname()); // 保持兼容性
                    map.put("title", resume.getRealname()); // 保持兼容性
                    map.put("intention", resume.getIntention()); // 求职意向
                    map.put("email", resume.getEmail()); // 邮箱
                    // 可根据需要补充其它字段
                    pageListForFront.add(map);
                    
                    // 调试输出
                    System.out.println("简历数据: resumeId=" + resume.getResumeId() + 
                                     ", realname=" + resume.getRealname() + 
                                     ", intention=" + resume.getIntention() + 
                                     ", email=" + resume.getEmail());
                }
                result.put("success", true);
                result.put("data", pageListForFront);
                result.put("total", total);
                result.put("totalPages", totalPages);
                result.put("page", page);
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }
        new ObjectMapper().writeValue(response.getWriter(), result);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        Map<String, Object> result = new HashMap<>();
        try {
            HttpSession session = request.getSession(false);
            System.out.println("POST请求 - Session: " + session);
            Applicant applicant = (session != null) ? (Applicant) session.getAttribute("applicant") : null;
            System.out.println("POST请求 - Applicant: " + applicant);
            
            if (applicant == null) {
                result.put("success", false);
                result.put("message", "未登录或会话失效");
                System.out.println("POST请求 - 未登录或会话失效");
                new ObjectMapper().writeValue(response.getWriter(), result);
                return;
            }
            
            int applicantId = applicant.getApplicantId();
            ResumeBasicDAOImpl resumeDAO = new ResumeBasicDAOImpl();
            
            // 获取表单数据
            String resumeIdStr = request.getParameter("resumeId");
            String phone = request.getParameter("phone");
            String gender = request.getParameter("gender");
            String currentLocation = request.getParameter("currentLocation");
            String residentLocation = request.getParameter("residentLocation");
            String intention = request.getParameter("intention");
            String experienceSummary = request.getParameter("experienceSummary");
            String birthday = request.getParameter("birthday");
            
            // 自动从申请人信息中获取realname和email
            String realname = applicant.getRealname();
            if (realname == null || realname.trim().isEmpty()) {
                realname = applicant.getName(); // 如果realname为空，使用name作为备选
            }
            String email = applicant.getEmail();
            
            System.out.println("POST请求 - 接收到的参数:");
            System.out.println("  resumeId: " + resumeIdStr);
            System.out.println("  realname (自动获取): " + realname);
            System.out.println("  email (自动获取): " + email);
            System.out.println("  phone: " + phone);
            System.out.println("  gender: " + gender);
            System.out.println("  currentLocation: " + currentLocation);
            System.out.println("  residentLocation: " + residentLocation);
            System.out.println("  intention: " + intention);
            System.out.println("  experienceSummary: " + experienceSummary);
            System.out.println("  birthday: " + birthday);
            
            // 打印所有请求参数
            System.out.println("所有请求参数:");
            java.util.Enumeration<String> paramNames = request.getParameterNames();
            while (paramNames.hasMoreElements()) {
                String paramName = paramNames.nextElement();
                String paramValue = request.getParameter(paramName);
                System.out.println("  " + paramName + ": " + paramValue);
            }
            

            

            
            if (resumeIdStr != null && !resumeIdStr.trim().isEmpty()) {
                // 更新现有简历
                int resumeId = Integer.parseInt(resumeIdStr);
                ResumeBasic existingResume = resumeDAO.findById(resumeId);
                if (existingResume != null && existingResume.getApplicantId() == applicantId) {
                    existingResume.setRealname(realname != null && !realname.trim().isEmpty() ? realname.trim() : "无");
                    existingResume.setEmail(email != null && !email.trim().isEmpty() ? email.trim() : "无");
                    existingResume.setPhone(phone != null && !phone.trim().isEmpty() ? phone.trim() : "无");
                    existingResume.setGender(gender != null && !gender.trim().isEmpty() ? gender.trim() : "其他");
                    existingResume.setCurrentLocation(currentLocation != null && !currentLocation.trim().isEmpty() ? currentLocation.trim() : "无");
                    existingResume.setResidentLocation(residentLocation != null && !residentLocation.trim().isEmpty() ? residentLocation.trim() : "无");
                    existingResume.setIntention(intention != null && !intention.trim().isEmpty() ? intention.trim() : "无");
                    existingResume.setExperienceSummary(experienceSummary != null && !experienceSummary.trim().isEmpty() ? experienceSummary.trim() : "无");
                    
                    // 处理生日字段
                    if (birthday != null && !birthday.trim().isEmpty()) {
                        try {
                            existingResume.setBirthday(java.sql.Date.valueOf(birthday));
                        } catch (Exception e) {
                            existingResume.setBirthday(null);
                        }
                    } else {
                        existingResume.setBirthday(null);
                    }
                    
                    boolean updateResult = resumeDAO.update(existingResume);
                    if (updateResult) {
                        result.put("success", true);
                        result.put("message", "简历更新成功");
                        result.put("resumeId", resumeId);
                    } else {
                        result.put("success", false);
                        result.put("message", "简历更新失败");
                    }
                } else {
                    result.put("success", false);
                    result.put("message", "简历不存在或无权限修改");
                }
            } else {
                // 创建新简历
                ResumeBasic resume = new ResumeBasic();
                resume.setApplicantId(applicantId);
                resume.setRealname(realname != null && !realname.trim().isEmpty() ? realname.trim() : "无");
                resume.setEmail(email != null && !email.trim().isEmpty() ? email.trim() : "无");
                resume.setPhone(phone != null && !phone.trim().isEmpty() ? phone.trim() : "无");
                resume.setGender(gender != null && !gender.trim().isEmpty() ? gender.trim() : "其他");
                resume.setCurrentLocation(currentLocation != null && !currentLocation.trim().isEmpty() ? currentLocation.trim() : "无");
                resume.setResidentLocation(residentLocation != null && !residentLocation.trim().isEmpty() ? residentLocation.trim() : "无");
                resume.setIntention(intention != null && !intention.trim().isEmpty() ? intention.trim() : "无");
                resume.setExperienceSummary(experienceSummary != null && !experienceSummary.trim().isEmpty() ? experienceSummary.trim() : "无");
                
                // 处理生日字段
                if (birthday != null && !birthday.trim().isEmpty()) {
                    try {
                        resume.setBirthday(java.sql.Date.valueOf(birthday));
                    } catch (Exception e) {
                        resume.setBirthday(null);
                    }
                } else {
                    resume.setBirthday(null);
                }
                
                resume.setViewCount(0);
                
                // 保存到数据库
                try {
                    System.out.println("开始保存简历，申请人ID: " + applicantId);
                    System.out.println("简历信息: " + resume.toString());
                    
                    int newResumeId = resumeDAO.insert(resume);
                    System.out.println("保存结果，新简历ID: " + newResumeId);
                    
                    if (newResumeId > 0) {
                        result.put("success", true);
                        result.put("message", "简历保存成功");
                        result.put("resumeId", newResumeId);
                        System.out.println("简历保存成功，ID: " + newResumeId);
                    } else {
                        result.put("success", false);
                        result.put("message", "简历保存失败");
                        System.out.println("简历保存失败，返回ID为0");
                    }
                } catch (SQLException e) {
                    result.put("success", false);
                    result.put("message", "简历保存失败: " + e.getMessage());
                    System.err.println("简历保存异常: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "保存失败: " + e.getMessage());
        }
        new ObjectMapper().writeValue(response.getWriter(), result);
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        Map<String, Object> result = new HashMap<>();
        try {
            HttpSession session = request.getSession(false);
            Applicant applicant = (session != null) ? (Applicant) session.getAttribute("applicant") : null;
            if (applicant == null) {
                result.put("success", false);
                result.put("message", "未登录或会话失效");
                new ObjectMapper().writeValue(response.getWriter(), result);
                return;
            }

            String resumeIdStr = request.getParameter("resumeId");
            if (resumeIdStr != null) {
                int resumeId = Integer.parseInt(resumeIdStr);
                ResumeBasicDAOImpl resumeDAO = new ResumeBasicDAOImpl();
                ResumeBasic resume = resumeDAO.findById(resumeId);
                if (resume != null && resume.getApplicantId() == applicant.getApplicantId()) {
                    boolean deleteResult = resumeDAO.delete(resumeId);
                    if (deleteResult) {
                        result.put("success", true);
                        result.put("message", "简历删除成功");
                    } else {
                        result.put("success", false);
                        result.put("message", "简历删除失败");
                    }
                } else {
                    result.put("success", false);
                    result.put("message", "简历不存在或无权限删除");
                }
            } else {
                result.put("success", false);
                result.put("message", "未提供简历ID");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "删除简历时发生错误: " + e.getMessage());
        }
        new ObjectMapper().writeValue(response.getWriter(), result);
    }
} 