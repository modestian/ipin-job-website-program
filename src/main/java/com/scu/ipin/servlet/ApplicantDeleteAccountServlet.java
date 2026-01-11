package com.scu.ipin.servlet;

import com.scu.ipin.bean.Applicant;
import com.scu.ipin.dao.impl.ApplicantDAOImpl;
import com.scu.ipin.dao.impl.ResumeBasicDAOImpl;
import com.scu.ipin.util.DBUtils;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.Connection;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * 求职者注销账号 Servlet
 */
@WebServlet("/ApplicantDeleteAccountServlet")
public class ApplicantDeleteAccountServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(ApplicantDeleteAccountServlet.class.getName());

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 设置响应类型
        response.setContentType("text/plain;charset=UTF-8");

        // 获取当前session
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("applicant") == null) {
            response.getWriter().write("unauthorized");
            return;
        }

        // 获取用户信息
        Applicant currentApplicant = (Applicant) session.getAttribute("applicant");

        // 获取密码参数
        String password = request.getParameter("deletePassword");
        if (password == null || password.trim().isEmpty()) {
            response.getWriter().write("empty_password");
            return;
        }

        Connection connection = null;
        try {
            connection = DBUtils.getConnection();

            // 验证密码
            if (!password.equals(currentApplicant.getPassword())) {
                response.getWriter().write("wrong_password");
                return;
            }

            // 开始事务处理
            connection.setAutoCommit(false);

            try {
                ApplicantDAOImpl applicantDAO = new ApplicantDAOImpl(connection);

                // 2. 删除求职者的职位申请记录
                String deleteJobApplySql = "DELETE FROM tb_jobapply WHERE applicant_id = ?";
                try (java.sql.PreparedStatement pstmt = connection.prepareStatement(deleteJobApplySql)) {
                    pstmt.setInt(1, currentApplicant.getApplicantId());
                    pstmt.executeUpdate();
                }

                // 3. 删除求职者账号
                int rowsDeleted = applicantDAO.deleteById(currentApplicant.getApplicantId());
                if (rowsDeleted <= 0) {
                    throw new Exception("删除求职者账号失败");
                }

                // 提交事务
                connection.commit();

                // 记录日志
                LOGGER.info("求职者账号注销成功: " + currentApplicant.getName() + " (ID: " + currentApplicant.getApplicantId() + ")");

                // 清除session
                session.invalidate();

                // 返回成功
                response.getWriter().write("success");

            } catch (Exception e) {
                // 回滚事务
                if (connection != null) {
                    connection.rollback();
                }
                LOGGER.log(Level.SEVERE, "求职者账号注销过程中发生错误", e);
                response.getWriter().write("error");
            } finally {
                // 恢复自动提交
                if (connection != null) {
                    connection.setAutoCommit(true);
                }
            }

        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "求职者账号注销失败", e);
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