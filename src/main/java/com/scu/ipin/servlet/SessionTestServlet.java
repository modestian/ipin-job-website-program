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

@WebServlet("/SessionTestServlet")
public class SessionTestServlet extends HttpServlet {
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        Map<String, Object> result = new HashMap<>();
        
        try {
            HttpSession session = request.getSession(false);
            Applicant applicant = (session != null) ? (Applicant) session.getAttribute("applicant") : null;
            
            if (applicant != null) {
                result.put("loggedIn", true);
                result.put("applicantId", applicant.getApplicantId());
                result.put("username", applicant.getName());
                result.put("realname", applicant.getRealname());
                result.put("email", applicant.getEmail());
                result.put("state", applicant.getState());
                
                // 检查是否有applicant_id属性
                Integer applicantIdFromSession = (Integer) session.getAttribute("applicant_id");
                result.put("hasApplicantIdAttribute", applicantIdFromSession != null);
                result.put("applicantIdFromSession", applicantIdFromSession);
            } else {
                result.put("loggedIn", false);
                result.put("message", "用户未登录");
            }
            
        } catch (Exception e) {
            result.put("loggedIn", false);
            result.put("error", e.getMessage());
        }
        
        new ObjectMapper().writeValue(response.getWriter(), result);
    }
} 