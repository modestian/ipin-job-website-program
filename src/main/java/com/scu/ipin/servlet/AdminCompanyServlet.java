package com.scu.ipin.servlet;

import com.scu.ipin.bean.Company;
import com.scu.ipin.dao.impl.CompanyDAOImpl;
import com.scu.ipin.util.DBUtils;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.sql.Connection;
import java.util.List;

@WebServlet("/AdminCompanyServlet")
public class AdminCompanyServlet extends HttpServlet {
    private CompanyDAOImpl companyDAO;

    @Override
    public void init() throws ServletException {
        super.init();
        companyDAO = new CompanyDAOImpl();
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            List<Company> companyList = companyDAO.findAll();
            request.setAttribute("companyList", companyList);
            request.getRequestDispatcher("/admin/company_list.jsp").forward(request, response);
        } catch (SQLException e) {
            // 记录错误日志
            System.err.println("查询企业列表过程中发生错误: " + e.getMessage());
            e.printStackTrace();
            request.setAttribute("error", "系统繁忙，请稍后再试");
            request.getRequestDispatcher("/admin/company_list.jsp").forward(request, response);
        }
    }
    
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 新增/修改/删除企业
        String action = request.getParameter("action");
        try {
            final String ADD_ACTION = "add";
            final String UPDATE_ACTION = "update";
            final String DELETE_ACTION = "delete";
            final int INITIAL_VIEW_COUNT = 0;
            
            if (ADD_ACTION.equals(action)) {
                // 新增企业
                Company company = new Company();
                company.setUserId(Integer.parseInt(request.getParameter("userId")));
                company.setName(request.getParameter("name"));
                company.setArea(request.getParameter("area"));
                company.setSize(request.getParameter("size"));
                company.setType(request.getParameter("type"));
                company.setBrief(request.getParameter("brief"));
                company.setViewCount(INITIAL_VIEW_COUNT);
                
                int result = companyDAO.insert(company);
                if (result > 0) {
                    response.sendRedirect(request.getContextPath() + "/admin/company_list.jsp?success=add");
                } else {
                    response.sendRedirect(request.getContextPath() + "/admin/company_list.jsp?error=add");
                }
            } else if (UPDATE_ACTION.equals(action)) {
                // 修改企业
                int companyId = Integer.parseInt(request.getParameter("companyId"));
                Company company = companyDAO.findById(companyId);
                if (company != null) {
                    company.setName(request.getParameter("name"));
                    company.setArea(request.getParameter("area"));
                    company.setSize(request.getParameter("size"));
                    company.setType(request.getParameter("type"));
                    company.setBrief(request.getParameter("brief"));
                    
                    boolean result = companyDAO.update(company);
                    if (result) {
                        response.sendRedirect(request.getContextPath() + "/admin/company_list.jsp?success=update");
                    } else {
                        response.sendRedirect(request.getContextPath() + "/admin/company_list.jsp?error=update");
                    }
                } else {
                    response.sendRedirect(request.getContextPath() + "/admin/company_list.jsp?error=notfound");
                }
            } else if (DELETE_ACTION.equals(action)) {
                // 删除企业
                int companyId = Integer.parseInt(request.getParameter("companyId"));
                boolean result = companyDAO.delete(companyId);
                if (result) {
                    response.sendRedirect(request.getContextPath() + "/admin/company_list.jsp?success=delete");
                } else {
                    response.sendRedirect(request.getContextPath() + "/admin/company_list.jsp?error=delete");
                }
            }
        } catch (SQLException e) {
            // 记录错误日志
            System.err.println("企业管理操作过程中发生错误: " + e.getMessage());
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/admin/company_list.jsp?error=system");
        } catch (Exception e) {
            // 记录错误日志
            System.err.println("企业管理操作过程中发生错误: " + e.getMessage());
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/admin/company_list.jsp?error=system");
        }
    }
} 