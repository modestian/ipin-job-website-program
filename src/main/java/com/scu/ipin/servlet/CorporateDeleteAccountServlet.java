package com.scu.ipin.servlet;

import com.scu.ipin.bean.User;
import com.scu.ipin.bean.Company;
import com.scu.ipin.dao.impl.UserDAOImpl;
import com.scu.ipin.dao.impl.CompanyDAOImpl;
import com.scu.ipin.util.DBUtils;

import java.sql.PreparedStatement;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.Connection;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/CorporateDeleteAccountServlet")
public class CorporateDeleteAccountServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(CorporateDeleteAccountServlet.class.getName());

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
        String password = request.getParameter("password");
        if (password == null || password.trim().isEmpty()) {
            response.getWriter().write("empty_password");
            return;
        }
        
        Connection connection = null;
        try {
            connection = DBUtils.getConnection();
            
            // 验证密码
            if (!password.equals(currentUser.getPassword())) {
                response.getWriter().write("wrong_password");
                return;
            }
            
            // 开始事务处理
            connection.setAutoCommit(false);
            
            try {
                // 获取该企业的信息
                CompanyDAOImpl companyDAO = new CompanyDAOImpl(connection);
                Company company = companyDAO.findByUserId(currentUser.getUserId());
                
                if (company != null) {
                    int companyId = company.getCompanyId();
                    
                    // 1. 删除相关的职位申请记录
                    String deleteJobApplySql = "DELETE FROM tb_jobapply WHERE job_id IN (SELECT job_id FROM tb_job WHERE company_id = ?)";
                    try (PreparedStatement pstmt = connection.prepareStatement(deleteJobApplySql)) {
                        pstmt.setInt(1, companyId);
                        pstmt.executeUpdate();
                    }
                    
                    // 2. 删除该企业的所有职位
                    String deleteJobSql = "DELETE FROM tb_job WHERE company_id = ?";
                    try (PreparedStatement pstmt = connection.prepareStatement(deleteJobSql)) {
                        pstmt.setInt(1, companyId);
                        pstmt.executeUpdate();
                    }
                    
                    // 3. 删除企业信息
                    boolean companyDeleted = companyDAO.delete(companyId);
                    if (!companyDeleted) {
                        throw new Exception("删除企业信息失败");
                    }
                }
                
                // 4. 删除用户账号
                UserDAOImpl userDAO = new UserDAOImpl(connection);
                boolean userDeleted = userDAO.delete(currentUser.getUserId());
                if (!userDeleted) {
                    throw new Exception("删除用户账号失败");
                }
                
                // 提交事务
                connection.commit();
                
                // 记录日志
                LOGGER.info("企业用户账号注销成功: " + currentUser.getName() + " (ID: " + currentUser.getUserId() + ")");
                
                // 清除session
                session.invalidate();
                
                // 返回成功
                response.getWriter().write("success");
                
            } catch (SQLException e) {
                // 回滚事务
                if (connection != null) {
                    connection.rollback();
                }
                LOGGER.log(Level.SEVERE, "企业账号注销过程中发生错误", e);
                response.getWriter().write("error");
            } catch (Exception e) {
                // 回滚事务
                if (connection != null) {
                    connection.rollback();
                }
                LOGGER.log(Level.SEVERE, "企业账号注销过程中发生错误", e);
                response.getWriter().write("error");
            } finally {
                // 恢复自动提交
                if (connection != null) {
                    connection.setAutoCommit(true);
                }
            }
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "企业账号注销失败", e);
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
} 