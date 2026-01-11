package com.scu.ipin.servlet;

import com.scu.ipin.bean.User;
import com.scu.ipin.dao.impl.UserDAOImpl;
import com.scu.ipin.util.SHA256Util;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet("/UserLoginServlet")
public class UserLoginServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 获取登录参数
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        
        // 参数验证
        if (username == null || username.trim().isEmpty() || 
            password == null || password.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/login/admin_login.html?error=empty");
            return;
        }
        
        try {
            UserDAOImpl userdao = new UserDAOImpl();
            
            // 1. 检查用户是否存在
            List<User> users = userdao.findByName(username.trim());
            if (users == null || users.isEmpty()) {
                System.out.println("用户不存在: " + username);
                response.sendRedirect(request.getContextPath() + "/login/admin_login.html?error=nouser");
                return;
            }
            
            User user = users.get(0);
            
            // 2. 检查用户状态是否启用
            if (!"启用".equals(user.getState())) {
                System.out.println("用户已被禁用: " + username);
                response.sendRedirect(request.getContextPath() + "/login/admin_login.html?error=disabled");
                return;
            }
            
            // 3. 验证密码（数据库中是明文密码，暂时不加密）
            if (password.equals(user.getPassword())) {
                // 登录成功，设置session
                request.getSession().setAttribute("user", user);
                request.getSession().setAttribute("loginTime", System.currentTimeMillis());
                
                System.out.println("用户登录成功: " + username + ", 角色: " + user.getRole());
                
                // 根据角色重定向到不同页面
                final String ADMIN_ROLE = "管理员";
                final String CORPORATE_ROLE = "企业用户";
                
                if (ADMIN_ROLE.equals(user.getRole())) {
                    response.sendRedirect(request.getContextPath() + "/homepage/admin_homepage.html");
                } else if (CORPORATE_ROLE.equals(user.getRole())) {
                    response.sendRedirect(request.getContextPath() + "/homepage/corporate_homepage.html");
                } else {
                    response.sendRedirect(request.getContextPath() + "/homepage/jobseeker_homepage.html");
                }
            } else {
                System.out.println("密码错误: " + username);
                response.sendRedirect(request.getContextPath() + "/login/admin_login.html?error=pwd");
            }
        } catch (Exception e) {
            // 记录错误日志
            System.err.println("登录过程中发生错误: " + e.getMessage());
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/login/admin_login.html?error=system");
        }
    }
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }
} 