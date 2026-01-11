package com.scu.ipin.servlet;

import com.scu.ipin.bean.Applicant;
import com.scu.ipin.dao.impl.ApplicantDAOImpl;
import com.scu.ipin.util.DBUtils;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.Connection;
import java.util.List;

@WebServlet("/ApplicantLoginServlet")
public class ApplicantLoginServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 获取登录参数
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        
        // 参数验证
        if (username == null || username.trim().isEmpty() || 
            password == null || password.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/login/job_login.html?error=empty");
            return;
        }
        
        Connection connection = null;
        try {
            connection = DBUtils.getConnection();
            ApplicantDAOImpl applicantDAO = new ApplicantDAOImpl(connection);
            
            // 1. 检查用户是否存在（通过用户名查找）
            List<Applicant> list = applicantDAO.findByName(username.trim());
            Applicant applicant = (list != null && !list.isEmpty()) ? list.get(0) : null;
            if (applicant == null) {
                System.out.println("求职者用户不存在: " + username);
                response.sendRedirect(request.getContextPath() + "/login/job_login.html?error=nouser");
                return;
            }
            
            // 2. 检查用户状态是否启用
            if (!"启用".equals(applicant.getState())) {
                System.out.println("求职者用户已被禁用: " + username);
                response.sendRedirect(request.getContextPath() + "/login/job_login.html?error=disabled");
                return;
            }
            
            // 3. 验证密码（数据库中是明文密码，暂时不加密）
            if (password.equals(applicant.getPassword())) {
                // 登录成功，设置session
                request.getSession().setAttribute("applicant", applicant);
                request.getSession().setAttribute("applicant_id", applicant.getApplicantId());
                request.getSession().setAttribute("loginTime", System.currentTimeMillis());
                
                System.out.println("求职者登录成功: " + username + ", 真实姓名: " + applicant.getRealname());
                
                // 重定向到求职者首页
                response.sendRedirect(request.getContextPath() + "/homepage/jobseeker_homepage.html");
            } else {
                System.out.println("求职者密码错误: " + username);
                response.sendRedirect(request.getContextPath() + "/login/job_login.html?error=pwd");
            }
        } catch (Exception e) {
            // 记录错误日志
            System.err.println("求职者登录过程中发生错误: " + e.getMessage());
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/login/job_login.html?error=system");
        } finally {
            // 关闭数据库连接
            if (connection != null) {
                try {
                    connection.close();
                } catch (Exception e) {
                    System.err.println("关闭数据库连接异常: " + e.getMessage());
                }
            }
        }
    }
    
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }
} 