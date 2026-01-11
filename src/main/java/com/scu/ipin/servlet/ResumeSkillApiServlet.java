package com.scu.ipin.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.scu.ipin.bean.ResumeSkill;
import com.scu.ipin.bean.Applicant;
import com.scu.ipin.dao.ResumeSkillDAO;
import com.scu.ipin.dao.impl.ResumeSkillDAOImpl;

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

@WebServlet("/ResumeSkillApiServlet")
public class ResumeSkillApiServlet extends HttpServlet {
    private final ResumeSkillDAO skillDAO = new ResumeSkillDAOImpl();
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
            List<ResumeSkill> skills = skillDAO.getSkillsByResumeId(resumeId);
            
            // 转换为前端需要的格式
            List<Map<String, Object>> skillList = new java.util.ArrayList<>();
            for (ResumeSkill skill : skills) {
                Map<String, Object> skillMap = new HashMap<>();
                skillMap.put("skillId", skill.getSkillId());
                skillMap.put("resumeId", skill.getResumeId());
                skillMap.put("skillName", skill.getSkillName());
                skillMap.put("level", skill.getLevel());
                skillList.add(skillMap);
            }

            result.put("success", true);
            result.put("data", skillList);
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取技能信息失败: " + e.getMessage());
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
            String skillsJson = request.getParameter("skills");
            
            if (resumeIdStr == null || skillsJson == null) {
                result.put("success", false);
                result.put("message", "缺少必要参数");
                objectMapper.writeValue(response.getWriter(), result);
                return;
            }

            int resumeId = Integer.parseInt(resumeIdStr);
            
            // 解析JSON数据
            List<Map<String, Object>> skillsList = objectMapper.readValue(skillsJson, 
                objectMapper.getTypeFactory().constructCollectionType(List.class, Map.class));
            
            // 去重处理
            java.util.Set<String> uniqueSkillSet = new java.util.HashSet<>();
            java.util.List<Map<String, Object>> dedupedSkillsList = new java.util.ArrayList<>();
            for (Map<String, Object> skillMap : skillsList) {
                String key = skillMap.get("skillName") + "|" + skillMap.get("level");
                if (!uniqueSkillSet.contains(key)) {
                    uniqueSkillSet.add(key);
                    dedupedSkillsList.add(skillMap);
                }
            }
            // 先删除该简历的所有技能
            skillDAO.deleteByResumeId(resumeId);
            
            // 添加新的技能
            boolean success = true;
            for (Map<String, Object> skillMap : dedupedSkillsList) {
                ResumeSkill skill = new ResumeSkill();
                skill.setResumeId(resumeId);
                skill.setSkillName((String) skillMap.get("skillName"));
                skill.setLevel((String) skillMap.get("level"));
                
                if (!skillDAO.addSkill(skill)) {
                    success = false;
                    break;
                }
            }
            
            result.put("success", success);
            result.put("message", success ? "技能信息保存成功" : "技能信息保存失败");
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "保存技能信息失败: " + e.getMessage());
        }
        
        objectMapper.writeValue(response.getWriter(), result);
    }
} 