package com.scu.ipin.servlet;

import com.scu.ipin.bean.User;
import com.scu.ipin.dao.impl.UserDAOImpl;
import com.scu.ipin.util.DBUtils;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.Connection;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/CorporateChangePasswordServlet")
public class CorporateChangePasswordServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(CorporateChangePasswordServlet.class.getName());

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // 设置响应类型
        response.setContentType("text/plain;charset=UTF-8");
        
        // 获取当前session
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.getWriter().write("unauthorized");
            return;
        }
        
        // 获取用户信息
        User currentUser = (User) session.getAttribute("user");
        
        // 验证用户角色
        if (!"企业用户".equals(currentUser.getRole())) {
            response.getWriter().write("unauthorized");
            return;
        }
        
        // 获取密码参数
        String oldPassword = request.getParameter("oldPassword");
        String newPassword = request.getParameter("newPassword");
        
        if (oldPassword == null || oldPassword.trim().isEmpty() || 
            newPassword == null || newPassword.trim().isEmpty()) {
            response.getWriter().write("empty_password");
            return;
        }
        
        // 验证新密码复杂度
        String passwordValidationResult = validatePassword(newPassword);
        if (!"valid".equals(passwordValidationResult)) {
            response.getWriter().write(passwordValidationResult);
            return;
        }
        
        Connection connection = null;
        try {
            connection = DBUtils.getConnection();
            
            // 验证原密码
            if (!oldPassword.equals(currentUser.getPassword())) {
                response.getWriter().write("wrong_password");
                return;
            }
            
            // 开始事务处理
            connection.setAutoCommit(false);
            
            try {
                // 更新用户密码
                UserDAOImpl userDAO = new UserDAOImpl(connection);
                
                // 创建更新后的用户对象
                User updatedUser = new User();
                updatedUser.setUserId(currentUser.getUserId());
                updatedUser.setName(currentUser.getName());
                updatedUser.setEmail(currentUser.getEmail());
                updatedUser.setPassword(newPassword); // 设置新密码
                updatedUser.setRealname(currentUser.getRealname());
                updatedUser.setRole(currentUser.getRole());
                updatedUser.setState(currentUser.getState());
                
                // 执行密码更新
                boolean updateSuccess = userDAO.update(updatedUser);
                if (!updateSuccess) {
                    throw new Exception("密码更新失败");
                }
                
                // 提交事务
                connection.commit();
                
                // 记录日志
                LOGGER.info("企业用户密码修改成功: " + currentUser.getName() + " (ID: " + currentUser.getUserId() + ")");
                
                // 清除session，强制用户重新登录
                session.invalidate();
                
                // 返回成功
                response.getWriter().write("success");
                
            } catch (Exception e) {
                // 回滚事务
                if (connection != null) {
                    connection.rollback();
                }
                LOGGER.log(Level.SEVERE, "企业用户密码修改过程中发生错误", e);
                response.getWriter().write("error");
            } finally {
                // 恢复自动提交
                if (connection != null) {
                    connection.setAutoCommit(true);
                }
            }
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "企业用户密码修改失败", e);
            response.getWriter().write("error");
        } finally {
            // 关闭数据库连接
            if (connection != null) {
                try {
                    connection.close();
                } catch (Exception e) {
                    LOGGER.log(Level.WARNING, "关闭数据库连接失败", e);
                }
            }
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // GET请求重定向到POST
        doPost(request, response);
    }
    
    /**
     * 验证密码复杂度
     * @param password 待验证的密码
     * @return 验证结果，"valid"表示通过，"password_invalid"表示不符合要求
     */
    private String validatePassword(String password) {
        // 检查长度
        if (password.length() < 8) {
            return "password_invalid";
        }
        
        if (password.length() > 100) {
            return "password_invalid";
        }
        
        // 检查是否包含大写字母
        if (!password.matches(".*[A-Z].*")) {
            return "password_invalid";
        }
        
        // 检查是否包含小写字母
        if (!password.matches(".*[a-z].*")) {
            return "password_invalid";
        }
        
        // 检查是否包含数字
        if (!password.matches(".*[0-9].*")) {
            return "password_invalid";
        }
        
        // 检查是否包含符号（特殊字符）
        if (!password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*")) {
            return "password_invalid";
        }
        
        return "valid";
    }
} 