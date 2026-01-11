package com.scu.ipin.servlet;

import com.scu.ipin.bean.Applicant;
import com.scu.ipin.dao.impl.ApplicantDAOImpl;
import com.scu.ipin.util.DBUtils;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/ApplicantRegisterServlet")
public class ApplicantRegisterServlet extends HttpServlet {
    
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // 设置请求和响应的字符编码
        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");
        
        // 获取注册参数
        String username = request.getParameter("username");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");
        String realname = request.getParameter("realname");
        
        // 参数验证
        if (username == null || username.trim().isEmpty() ||
            email == null || email.trim().isEmpty() ||
            password == null || password.trim().isEmpty() ||
            confirmPassword == null || confirmPassword.trim().isEmpty() ||
            realname == null || realname.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/register/job_register.html?error=empty");
            return;
        }
        
        // 验证密码一致性
        if (!password.equals(confirmPassword)) {
            response.sendRedirect(request.getContextPath() + "/register/job_register.html?error=pwd_mismatch");
            return;
        }
        
        // 验证密码强度（求职者密码要求相对较低）
        if (password.length() < 6) {
            response.sendRedirect(request.getContextPath() + "/register/job_register.html?error=pwd_weak");
            return;
        }
        
        // 验证用户名长度
        if (username.length() > 50) {
            response.sendRedirect(request.getContextPath() + "/register/job_register.html?error=username_long");
            return;
        }
        
        // 验证邮箱格式
        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            response.sendRedirect(request.getContextPath() + "/register/job_register.html?error=email_invalid");
            return;
        }
        
        Connection connection = null;
        try {
            System.out.println("开始处理求职者注册请求...");
            System.out.println("注册参数: username=" + username + ", email=" + email + ", realname=" + realname);
            
            connection = DBUtils.getConnection();
            ApplicantDAOImpl applicantDAO = new ApplicantDAOImpl(connection);
            
            // 检查用户名是否已存在
            System.out.println("检查用户名是否已存在: " + username);
            List<Applicant> existList = applicantDAO.findByName(username.trim());
            if (existList != null && !existList.isEmpty()) {
                System.out.println("用户名已存在: " + username);
                response.sendRedirect(request.getContextPath() + "/register/job_register.html?error=username_exists");
                return;
            }
            
            // 检查邮箱是否已存在
            System.out.println("检查邮箱是否已存在: " + email);
            if (applicantDAO.findByEmail(email.trim()) != null) {
                System.out.println("邮箱已存在: " + email);
                response.sendRedirect(request.getContextPath() + "/register/job_register.html?error=email_exists");
                return;
            }
            
            // 创建新求职者
            Applicant newApplicant = new Applicant();
            newApplicant.setName(username.trim());
            newApplicant.setEmail(email.trim());
            newApplicant.setPassword(password); // 实际项目中应该加密
            newApplicant.setRealname(realname.trim());
            newApplicant.setState("启用"); // 默认启用状态
            
            System.out.println("准备插入求职者到数据库: " + newApplicant.getName());
            
            // 插入求职者到数据库
            int applicantId = applicantDAO.insert(newApplicant);
            
            if (applicantId > 0) {
                System.out.println("✅ 求职者注册成功: " + username + ", ID: " + applicantId);
                System.out.println("求职者信息: " + newApplicant.getName() + ", " + newApplicant.getEmail() + ", " + newApplicant.getRealname());
                // 新增：自动为新用户生成一个空的ApplicantProfile记录
                try {
                    com.scu.ipin.dao.impl.ApplicantProfileDAOImpl profileDAO = new com.scu.ipin.dao.impl.ApplicantProfileDAOImpl(connection);
                    com.scu.ipin.bean.ApplicantProfile profile = new com.scu.ipin.bean.ApplicantProfile();
                    profile.setApplicantId(applicantId);
                    profileDAO.insert(profile);
                    System.out.println("已为新用户生成空的ApplicantProfile记录");
                } catch (Exception e) {
                    System.err.println("自动生成ApplicantProfile失败: " + e.getMessage());
                }
                response.sendRedirect(request.getContextPath() + "/login/job_login.html?success=1");
            } else {
                System.out.println("❌ 求职者注册失败: " + username + ", insert方法返回0");
                response.sendRedirect(request.getContextPath() + "/register/job_register.html?error=system");
            }
            
        } catch (SQLException e) {
            System.err.println("注册过程中发生数据库错误: " + e.getMessage());
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/register/job_register.html?error=system");
        } catch (Exception e) {
            System.err.println("注册过程中发生错误: " + e.getMessage());
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/register/job_register.html?error=system");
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