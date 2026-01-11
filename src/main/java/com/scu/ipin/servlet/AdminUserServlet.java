package com.scu.ipin.servlet;

import com.scu.ipin.dao.impl.UserDAOImpl;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/AdminUserServlet")
public class AdminUserServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            UserDAOImpl userDAO = new UserDAOImpl();
            request.setAttribute("userList", userDAO.findAll());
            request.getRequestDispatcher("/admin/user_list.jsp").forward(request, response);
        } catch (Exception e) {
            // 记录错误日志
            System.err.println("查询用户列表过程中发生错误: " + e.getMessage());
            e.printStackTrace();
            request.setAttribute("error", "系统繁忙，请稍后再试");
            request.getRequestDispatcher("/admin/user_list.jsp").forward(request, response);
        }
    }
    
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 新增/修改/删除用户
        String action = request.getParameter("action");
        try {
            UserDAOImpl userDAO = new UserDAOImpl();
            final String ADD_ACTION = "add";
            final String UPDATE_ACTION = "update";
            final String DELETE_ACTION = "delete";
            final String NORMAL_STATE = "正常";
            
            if (ADD_ACTION.equals(action)) {
                // 新增用户
                com.scu.ipin.bean.User user = new com.scu.ipin.bean.User();
                user.setName(request.getParameter("name"));
                user.setEmail(request.getParameter("email"));
                user.setPassword(request.getParameter("password"));
                user.setRealname(request.getParameter("realname"));
                user.setRole(request.getParameter("role"));
                user.setState(NORMAL_STATE);
                
                int result = userDAO.insert(user);
                if (result > 0) {
                    response.sendRedirect(request.getContextPath() + "/admin/user_list.jsp?success=add");
                } else {
                    response.sendRedirect(request.getContextPath() + "/admin/user_list.jsp?error=add");
                }
            } else if (UPDATE_ACTION.equals(action)) {
                // 修改用户
                int userId = Integer.parseInt(request.getParameter("userId"));
                com.scu.ipin.bean.User user = userDAO.findById(userId);
                if (user != null) {
                    user.setName(request.getParameter("name"));
                    user.setEmail(request.getParameter("email"));
                    user.setRealname(request.getParameter("realname"));
                    user.setRole(request.getParameter("role"));
                    user.setState(request.getParameter("state"));
                    
                    boolean result = userDAO.update(user);
                    if (result) {
                        response.sendRedirect(request.getContextPath() + "/admin/user_list.jsp?success=update");
                    } else {
                        response.sendRedirect(request.getContextPath() + "/admin/user_list.jsp?error=update");
                    }
                } else {
                    response.sendRedirect(request.getContextPath() + "/admin/user_list.jsp?error=notfound");
                }
            } else if (DELETE_ACTION.equals(action)) {
                // 删除用户
                int userId = Integer.parseInt(request.getParameter("userId"));
                boolean result = userDAO.delete(userId);
                if (result) {
                    response.sendRedirect(request.getContextPath() + "/admin/user_list.jsp?success=delete");
                } else {
                    response.sendRedirect(request.getContextPath() + "/admin/user_list.jsp?error=delete");
                }
            }
        } catch (Exception e) {
            // 记录错误日志
            System.err.println("用户管理操作过程中发生错误: " + e.getMessage());
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/admin/user_list.jsp?error=system");
        }
    }
} 