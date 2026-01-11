package com.scu.ipin.servlet;

import com.scu.ipin.bean.User;
import com.scu.ipin.dao.impl.UserDAOImpl;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/RegisterServlet")
public class RegisterServlet extends HttpServlet {
    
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
        String role = request.getParameter("role");
        String captcha = request.getParameter("captcha");
        
        // 参数验证
        if (username == null || username.trim().isEmpty() ||
            email == null || email.trim().isEmpty() ||
            password == null || password.trim().isEmpty() ||
            confirmPassword == null || confirmPassword.trim().isEmpty() ||
            role == null || role.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/register/admin_apply.html?error=empty");
            return;
        }
        
        // 验证密码一致性
        if (!password.equals(confirmPassword)) {
            response.sendRedirect(request.getContextPath() + "/register/admin_apply.html?error=pwd_mismatch");
            return;
        }
        
        // 验证密码强度
        if (!isPasswordStrong(password)) {
            response.sendRedirect(request.getContextPath() + "/register/admin_apply.html?error=pwd_weak");
            return;
        }
        
        // 验证用户名长度
        if (username.length() > 50) {
            response.sendRedirect(request.getContextPath() + "/register/admin_apply.html?error=username_long");
            return;
        }
        
        try {
            System.out.println("开始处理用户注册请求...");
            System.out.println("注册参数: username=" + username + ", email=" + email + ", role=" + role);
            
            UserDAOImpl userDAO = new UserDAOImpl();
            
            // 检查用户名是否已存在
            System.out.println("检查用户名是否已存在: " + username);
            if (!userDAO.findByName(username.trim()).isEmpty()) {
                System.out.println("用户名已存在: " + username);
                response.sendRedirect(request.getContextPath() + "/register/admin_apply.html?error=username_exists");
                return;
            }
            
            // 检查邮箱是否已存在
            System.out.println("检查邮箱是否已存在: " + email);
            if (userDAO.findByEmail(email.trim()) != null) {
                System.out.println("邮箱已存在: " + email);
                response.sendRedirect(request.getContextPath() + "/register/admin_apply.html?error=email_exists");
                return;
            }
            
            // 创建新用户
            User newUser = new User();
            newUser.setName(username.trim());
            newUser.setEmail(email.trim());
            newUser.setPassword(password); // 实际项目中应该加密
            newUser.setRealname(realname != null ? realname.trim() : "");
            newUser.setRole(role.trim());
            newUser.setState("启用"); // 默认启用状态
            
            System.out.println("准备插入用户到数据库: " + newUser.getName());
            
            // 插入用户到数据库
            int userId = userDAO.insert(newUser);
            
            if (userId > 0) {
                System.out.println("✅ 用户注册成功: " + username + ", ID: " + userId);
                System.out.println("用户信息: " + newUser.getName() + ", " + newUser.getEmail() + ", " + newUser.getRole());
                
                // 企业用户注册时插入企业信息
                if ("企业用户".equals(newUser.getRole())) {
                    String companyName = request.getParameter("companyName");
                    String companyScale = request.getParameter("companyScale");
                    String companyAddress = request.getParameter("companyAddress");
                    System.out.println("企业信息参数：companyName=" + companyName + ", companyScale=" + companyScale + ", companyAddress=" + companyAddress);
                    com.scu.ipin.bean.Company company = new com.scu.ipin.bean.Company();
                    company.setUserId(userId);
                    company.setName(companyName != null ? companyName.trim() : "");
                    company.setArea(companyAddress != null ? companyAddress.trim() : "");
                    company.setSize(companyScale != null ? companyScale.trim() : "");
                    company.setType(""); // 可根据需要设置
                    company.setBrief(""); // 可根据需要设置
                    company.setCompanyImg(""); // 可根据需要设置
                    company.setViewCount(0);
                    try {
                        com.scu.ipin.dao.impl.CompanyDAOImpl companyDAO = new com.scu.ipin.dao.impl.CompanyDAOImpl();
                        int companyId = companyDAO.insert(company);
                        System.out.println("企业信息插入返回companyId=" + companyId);
                        if (companyId <= 0) {
                            System.err.println("企业信息插入失败，返回0");
                            response.sendRedirect(request.getContextPath() + "/register/admin_apply.html?error=company_insert_fail");
                            return;
                        }
                    } catch (Exception ex) {
                        System.err.println("插入企业信息异常: " + ex.getMessage());
                        ex.printStackTrace();
                        response.sendRedirect(request.getContextPath() + "/register/admin_apply.html?error=company_insert_exception");
                        return;
                    }
                }
                // 注册成功后统一跳转到登录页面
                response.sendRedirect(request.getContextPath() + "/login/admin_login.html?success=1");
            } else {
                System.out.println("❌ 用户注册失败: " + username + ", insert方法返回0");
                response.sendRedirect(request.getContextPath() + "/register/admin_apply.html?error=system");
            }
            
        } catch (SQLException e) {
            System.err.println("注册过程中发生数据库错误: " + e.getMessage());
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/register/admin_apply.html?error=system");
        } catch (Exception e) {
            System.err.println("注册过程中发生错误: " + e.getMessage());
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/register/admin_apply.html?error=system");
        }
    }
    
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }
    
    /**
     * 验证密码强度
     * 必须包含大写字母、小写字母、数字和符号
     */
    private boolean isPasswordStrong(String password) {
        boolean hasUpper = password.matches(".*[A-Z].*");
        boolean hasLower = password.matches(".*[a-z].*");
        boolean hasDigit = password.matches(".*[0-9].*");
        boolean hasSymbol = password.matches(".*[^A-Za-z0-9].*");
        
        return hasUpper && hasLower && hasDigit && hasSymbol;
    }
} 