package com.scu.ipin.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.scu.ipin.bean.ResumeEducation;
import com.scu.ipin.bean.Applicant;
import com.scu.ipin.dao.ResumeEducationDAO;
import com.scu.ipin.dao.impl.ResumeEducationDAOImpl;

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

@WebServlet("/ResumeEducationApiServlet")
public class ResumeEducationApiServlet extends HttpServlet {
    private final ResumeEducationDAO educationDAO = new ResumeEducationDAOImpl();
    private final ObjectMapper objectMapper = new ObjectMapper();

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
                objectMapper.writeValue(response.getWriter(), result);
                return;
            }

            String resumeIdStr = request.getParameter("resumeId");
            if (resumeIdStr == null) {
                result.put("success", false);
                result.put("message", "缺少简历ID参数");
                objectMapper.writeValue(response.getWriter(), result);
                return;
            }

            int resumeId = Integer.parseInt(resumeIdStr);
            List<ResumeEducation> educations = educationDAO.getEducationsByResumeId(resumeId);
            
            // 转换为前端需要的格式
            List<Map<String, Object>> educationList = new java.util.ArrayList<>();
            for (ResumeEducation edu : educations) {
                Map<String, Object> eduMap = new HashMap<>();
                eduMap.put("educationId", edu.getEduId());
                eduMap.put("resumeId", edu.getResumeId());
                eduMap.put("school", edu.getSchool());
                eduMap.put("major", edu.getMajor());
                eduMap.put("degree", edu.getDegree());
                eduMap.put("startDate", edu.getStartDate() != null ? edu.getStartDate().toString() : null);
                eduMap.put("endDate", edu.getEndDate() != null ? edu.getEndDate().toString() : null);
                educationList.add(eduMap);
            }

            result.put("success", true);
            result.put("data", educationList);
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取教育经历失败: " + e.getMessage());
        }
        
        objectMapper.writeValue(response.getWriter(), result);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        Map<String, Object> result = new HashMap<>();
        
        try {
            HttpSession session = request.getSession(false);
            Applicant applicant = (session != null) ? (Applicant) session.getAttribute("applicant") : null;
            if (applicant == null) {
                result.put("success", false);
                result.put("message", "未登录或会话失效");
                objectMapper.writeValue(response.getWriter(), result);
                return;
            }

            String resumeIdStr = request.getParameter("resumeId");
            String educationsJson = request.getParameter("educations");
            
            if (resumeIdStr == null || educationsJson == null) {
                result.put("success", false);
                result.put("message", "缺少必要参数");
                objectMapper.writeValue(response.getWriter(), result);
                return;
            }

            int resumeId = Integer.parseInt(resumeIdStr);
            
            // 解析JSON数据
            List<Map<String, Object>> educationsList = objectMapper.readValue(educationsJson, 
                objectMapper.getTypeFactory().constructCollectionType(List.class, Map.class));
            
            // 去重处理
            java.util.Set<String> uniqueEduSet = new java.util.HashSet<>();
            java.util.List<Map<String, Object>> dedupedEducationsList = new java.util.ArrayList<>();
            for (Map<String, Object> eduMap : educationsList) {
                String key = eduMap.get("school") + "|" + eduMap.get("major") + "|" + eduMap.get("degree") + "|" + eduMap.get("startDate") + "|" + eduMap.get("endDate");
                if (!uniqueEduSet.contains(key)) {
                    uniqueEduSet.add(key);
                    dedupedEducationsList.add(eduMap);
                }
            }
            // 先删除该简历的所有教育经历
            educationDAO.deleteByResumeId(resumeId);
            
            // 添加新的教育经历
            boolean success = true;
            for (Map<String, Object> eduMap : dedupedEducationsList) {
                ResumeEducation education = new ResumeEducation();
                education.setResumeId(resumeId);
                education.setSchool((String) eduMap.get("school"));
                education.setMajor((String) eduMap.get("major"));
                education.setDegree((String) eduMap.get("degree"));
                
                // 处理日期
                String startDateStr = (String) eduMap.get("startDate");
                String endDateStr = (String) eduMap.get("endDate");
                
                if (startDateStr != null && !startDateStr.isEmpty()) {
                    education.setStartDate(java.sql.Date.valueOf(startDateStr));
                }
                if (endDateStr != null && !endDateStr.isEmpty()) {
                    education.setEndDate(java.sql.Date.valueOf(endDateStr));
                }
                
                if (!educationDAO.addEducation(education)) {
                    success = false;
                    break;
                }
            }
            
            result.put("success", success);
            result.put("message", success ? "教育经历保存成功" : "教育经历保存失败");
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "保存教育经历失败: " + e.getMessage());
        }
        
        objectMapper.writeValue(response.getWriter(), result);
    }
} 