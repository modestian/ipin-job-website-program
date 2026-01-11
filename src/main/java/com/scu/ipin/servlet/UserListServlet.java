package com.scu.ipin.servlet;

import com.scu.ipin.bean.User;
import com.scu.ipin.dao.impl.UserDAOImpl;
import com.scu.ipin.util.DBUtils;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/UserListServlet")
public class UserListServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(UserListServlet.class.getName());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try (Connection connection = DBUtils.getConnection()) {
            UserDAOImpl userdao = new UserDAOImpl(connection);
            List<User> userList = userdao.findAll();
            request.setAttribute("userList", userList);
            request.getRequestDispatcher("/admin/user_list.jsp").forward(request, response);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Database operation error", e);
            request.setAttribute("error", "系统繁忙，请稍后再试");
            request.getRequestDispatcher("/admin/user_list.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}