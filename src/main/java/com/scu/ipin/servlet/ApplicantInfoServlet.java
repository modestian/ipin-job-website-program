package com.scu.ipin.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.scu.ipin.bean.Applicant;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/ApplicantInfoServlet")
public class ApplicantInfoServlet extends HttpServlet {
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        Map<String, Object> result = new HashMap<>();
        
        try {
            HttpSession session = request.getSession(false);
            Applicant applicant = (session != null) ? (Applicant) session.getAttribute("applicant") : null;
            
            if (applicant == null) {
                result.put("success", false);
                result.put("message", "未登录或会话失效");
            } else {
                result.put("success", true);
                result.put("data", applicant);
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取用户信息失败: " + e.getMessage());
        }
        
        new ObjectMapper().writeValue(response.getWriter(), result);
    }
} 