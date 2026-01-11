package com.scu.ipin.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.scu.ipin.bean.Applicant;
import com.scu.ipin.bean.ApplicantProfile;
import com.scu.ipin.dao.impl.ApplicantProfileDAOImpl;
import com.scu.ipin.util.DBUtils;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.Connection;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/ApplicantProfileApiServlet")
public class ApplicantProfileApiServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        Map<String, Object> result = new HashMap<>();
        try (Connection conn = DBUtils.getConnection()) {
            HttpSession session = request.getSession(false);
            Applicant applicant = (session != null) ? (Applicant) session.getAttribute("applicant") : null;
            if (applicant == null) {
                result.put("success", false);
                result.put("message", "未登录或会话失效");
            } else {
                int applicantId = applicant.getApplicantId();
                // 查询 tb_applicant_profile
                ApplicantProfileDAOImpl profileDAO = new ApplicantProfileDAOImpl(conn);
                ApplicantProfile profile = profileDAO.findByApplicantId(applicantId);
                if (profile != null) {
                    result.put("success", true);
                    result.put("data", profile);
                } else {
                    result.put("success", false);
                    result.put("message", "未找到个人信息");
                }
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取个人信息失败: " + e.getMessage());
        }
        new ObjectMapper().writeValue(response.getWriter(), result);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        Map<String, Object> result = new HashMap<>();
        try (Connection conn = DBUtils.getConnection()) {
            HttpSession session = request.getSession(false);
            Applicant applicant = (session != null) ? (Applicant) session.getAttribute("applicant") : null;
            if (applicant == null) {
                result.put("success", false);
                result.put("message", "未登录或会话失效");
            } else {
                ObjectMapper mapper = new ObjectMapper();
                ApplicantProfile profile = mapper.readValue(request.getReader(), ApplicantProfile.class);
                // 强制设置applicantId为当前登录用户
                profile.setApplicantId(applicant.getApplicantId());
                ApplicantProfileDAOImpl profileDAO = new ApplicantProfileDAOImpl(conn);
                // 判断是更新还是插入
                ApplicantProfile oldProfile = profileDAO.findByApplicantId(applicant.getApplicantId());
                boolean success;
                if (oldProfile != null) {
                    // 更新
                    profile.setProfileId(oldProfile.getProfileId());
                    // 头像处理：如果前端传了avatar（非空字符串），则用新头像，否则保留原头像
                    if (profile.getAvatar() == null || profile.getAvatar().isEmpty()) {
                        profile.setAvatar(oldProfile.getAvatar());
                    }
                    success = profileDAO.update(profile) > 0;
                } else {
                    // 新建
                    success = profileDAO.insert(profile) > 0;
                }
                if (success) {
                    result.put("success", true);
                } else {
                    result.put("success", false);
                    result.put("message", "保存失败");
                }
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "保存失败: " + e.getMessage());
        }
        new ObjectMapper().writeValue(response.getWriter(), result);
    }
} 