package com.scu.ipin.servlet;

import com.scu.ipin.bean.Company;
import com.scu.ipin.dao.impl.CompanyDAOImpl;
import com.scu.ipin.util.DBUtils;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/CompanyInfoServlet")
public class CompanyInfoServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 查询企业信息
        HttpSession session = request.getSession();
        Object userObj = session.getAttribute("user");
        if (userObj == null) {
            response.sendRedirect(request.getContextPath() + "/login/admin_login.html?error=needlogin");
            return;
        }
        int userId = ((com.scu.ipin.bean.User)userObj).getUserId();
        try {
            CompanyDAOImpl companyDAO = new CompanyDAOImpl();
            Company company = companyDAO.findByUserId(userId);
            request.setAttribute("company", company);
            request.getRequestDispatcher("/homepage/corporate_homepage.html").forward(request, response);
        } catch (SQLException e) {
            // 记录错误日志
            System.err.println("查询企业信息过程中发生错误: " + e.getMessage());
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/homepage/corporate_homepage.html?error=system");
        }
    }
    
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 修改企业信息
        HttpSession session = request.getSession();
        Object userObj = session.getAttribute("user");
        if (userObj == null) {
            response.sendRedirect(request.getContextPath() + "/login/admin_login.html?error=needlogin");
            return;
        }
        int userId = ((com.scu.ipin.bean.User)userObj).getUserId();
        
        try {
            CompanyDAOImpl companyDAO = new CompanyDAOImpl();
            Company company = companyDAO.findByUserId(userId);
            if (company != null) {
                company.setName(request.getParameter("name"));
                company.setArea(request.getParameter("area"));
                company.setSize(request.getParameter("size"));
                company.setType(request.getParameter("type"));
                company.setBrief(request.getParameter("brief"));
                
                boolean result = companyDAO.update(company);
                if (result) {
                    response.sendRedirect(request.getContextPath() + "/homepage/corporate_homepage.html?success=update");
                } else {
                    response.sendRedirect(request.getContextPath() + "/homepage/corporate_homepage.html?error=update");
                }
            } else {
                response.sendRedirect(request.getContextPath() + "/homepage/corporate_homepage.html?error=notfound");
            }
        } catch (SQLException e) {
            // 记录错误日志
            System.err.println("更新企业信息过程中发生错误: " + e.getMessage());
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/homepage/corporate_homepage.html?error=system");
        }
    }
} 