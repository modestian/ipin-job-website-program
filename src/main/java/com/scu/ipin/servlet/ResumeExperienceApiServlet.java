package com.scu.ipin.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.scu.ipin.bean.ResumeExperience;
import com.scu.ipin.bean.Applicant;
import com.scu.ipin.dao.ResumeExperienceDAO;
import com.scu.ipin.dao.impl.ResumeExperienceDAOImpl;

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

@WebServlet("/ResumeExperienceApiServlet")
public class ResumeExperienceApiServlet extends HttpServlet {
    private final ResumeExperienceDAO experienceDAO = new ResumeExperienceDAOImpl();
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
            List<ResumeExperience> experiences = experienceDAO.getExperiencesByResumeId(resumeId);
            
            // 转换为前端需要的格式
            List<Map<String, Object>> experienceList = new java.util.ArrayList<>();
            for (ResumeExperience exp : experiences) {
                Map<String, Object> expMap = new HashMap<>();
                expMap.put("expId", exp.getExpId());
                expMap.put("resumeId", exp.getResumeId());
                expMap.put("title", exp.getTitle());
                expMap.put("company", exp.getCompany());
                expMap.put("description", exp.getDescription());
                expMap.put("startDate", exp.getStartDate() != null ? exp.getStartDate().toString() : null);
                expMap.put("endDate", exp.getEndDate() != null ? exp.getEndDate().toString() : null);
                experienceList.add(expMap);
            }

            result.put("success", true);
            result.put("data", experienceList);
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取工作经历失败: " + e.getMessage());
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
            String experiencesJson = request.getParameter("experiences");
            
            if (resumeIdStr == null || experiencesJson == null) {
                result.put("success", false);
                result.put("message", "缺少必要参数");
                objectMapper.writeValue(response.getWriter(), result);
                return;
            }

            int resumeId = Integer.parseInt(resumeIdStr);
            
            // 解析JSON数据
            List<Map<String, Object>> experiencesList = objectMapper.readValue(experiencesJson, 
                objectMapper.getTypeFactory().constructCollectionType(List.class, Map.class));
            
            // 去重处理
            java.util.Set<String> uniqueExpSet = new java.util.HashSet<>();
            java.util.List<Map<String, Object>> dedupedExperiencesList = new java.util.ArrayList<>();
            for (Map<String, Object> expMap : experiencesList) {
                String key = expMap.get("title") + "|" + expMap.get("company") + "|" + expMap.get("description") + "|" + expMap.get("startDate") + "|" + expMap.get("endDate");
                if (!uniqueExpSet.contains(key)) {
                    uniqueExpSet.add(key);
                    dedupedExperiencesList.add(expMap);
                }
            }
            // 先删除该简历的所有工作经历
            experienceDAO.deleteByResumeId(resumeId);
            
            // 添加新的工作经历
            boolean success = true;
            for (Map<String, Object> expMap : dedupedExperiencesList) {
                ResumeExperience experience = new ResumeExperience();
                experience.setResumeId(resumeId);
                experience.setTitle((String) expMap.get("title"));
                experience.setCompany((String) expMap.get("company"));
                experience.setDescription((String) expMap.get("description"));
                
                // 处理日期
                String startDateStr = (String) expMap.get("startDate");
                String endDateStr = (String) expMap.get("endDate");
                
                if (startDateStr != null && !startDateStr.isEmpty()) {
                    experience.setStartDate(java.sql.Date.valueOf(startDateStr));
                }
                if (endDateStr != null && !endDateStr.isEmpty()) {
                    experience.setEndDate(java.sql.Date.valueOf(endDateStr));
                }
                
                if (!experienceDAO.addExperience(experience)) {
                    success = false;
                    break;
                }
            }
            
            result.put("success", success);
            result.put("message", success ? "工作经历保存成功" : "工作经历保存失败");
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "保存工作经历失败: " + e.getMessage());
        }
        
        objectMapper.writeValue(response.getWriter(), result);
    }
} 