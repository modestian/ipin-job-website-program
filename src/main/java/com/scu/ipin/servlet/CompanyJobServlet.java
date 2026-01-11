package com.scu.ipin.servlet;

import com.scu.ipin.bean.Job;
import com.scu.ipin.dao.impl.JobDAOImpl;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/CompanyJobServlet")
public class CompanyJobServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 查询企业发布的所有职位
        HttpSession session = request.getSession();
        Object userObj = session.getAttribute("user");
        if (userObj == null) {
            response.sendRedirect(request.getContextPath() + "/login/admin_login.html?error=needlogin");
            return;
        }
        int companyId = ((com.scu.ipin.bean.User)userObj).getUserId(); // 假设userId即为companyId
        try {
            JobDAOImpl jobDAO = new JobDAOImpl();
            List<Job> jobs = jobDAO.findByCompanyId(companyId);
            request.setAttribute("jobs", jobs);
            request.getRequestDispatcher("/homepage/corporate_homepage.html").forward(request, response);
        } catch (SQLException e) {
            // 记录错误日志
            System.err.println("查询企业职位过程中发生错误: " + e.getMessage());
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/homepage/corporate_homepage.html?error=system");
        } catch (Exception e) {
            // 记录错误日志
            System.err.println("查询企业职位过程中发生错误: " + e.getMessage());
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/homepage/corporate_homepage.html?error=system");
        }
    }
    
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 新增/修改/删除职位
        String action = request.getParameter("action");
        HttpSession session = request.getSession();
        Object userObj = session.getAttribute("user");
        if (userObj == null) {
            response.sendRedirect(request.getContextPath() + "/login/admin_login.html?error=needlogin");
            return;
        }
        int companyId = ((com.scu.ipin.bean.User)userObj).getUserId();
        
        try {
            JobDAOImpl jobDAO = new JobDAOImpl();
            final String ADD_ACTION = "add";
            final String UPDATE_ACTION = "update";
            final String DELETE_ACTION = "delete";
            final String RECRUITING_STATE = "招聘中";
            
            if (ADD_ACTION.equals(action)) {
                // 新增职位
                Job job = new Job();
                job.setCompanyId(companyId);
                job.setName(request.getParameter("name"));
                job.setDescription(request.getParameter("description"));
                job.setSalary(request.getParameter("salary"));
                job.setLocation(request.getParameter("location"));
                job.setHiringNum(Integer.parseInt(request.getParameter("hiringNum")));
                job.setState(RECRUITING_STATE);
                
                jobDAO.insert(job);
                response.sendRedirect(request.getContextPath() + "/homepage/corporate_homepage.html?success=add");
            } else if (UPDATE_ACTION.equals(action)) {
                // 修改职位
                int jobId = Integer.parseInt(request.getParameter("jobId"));
                Job job = jobDAO.findById(jobId);
                if (job != null && job.getCompanyId() == companyId) {
                    job.setName(request.getParameter("name"));
                    job.setDescription(request.getParameter("description"));
                    job.setSalary(request.getParameter("salary"));
                    job.setLocation(request.getParameter("location"));
                    job.setHiringNum(Integer.parseInt(request.getParameter("hiringNum")));
                    
                    jobDAO.update(job);
                    response.sendRedirect(request.getContextPath() + "/homepage/corporate_homepage.html?success=update");
                } else {
                    response.sendRedirect(request.getContextPath() + "/homepage/corporate_homepage.html?error=unauthorized");
                }
            } else if (DELETE_ACTION.equals(action)) {
                // 删除职位
                int jobId = Integer.parseInt(request.getParameter("jobId"));
                Job job = jobDAO.findById(jobId);
                if (job != null && job.getCompanyId() == companyId) {
                    jobDAO.delete(jobId);
                    response.sendRedirect(request.getContextPath() + "/homepage/corporate_homepage.html?success=delete");
                } else {
                    response.sendRedirect(request.getContextPath() + "/homepage/corporate_homepage.html?error=unauthorized");
                }
            }
        } catch (SQLException e) {
            // 记录错误日志
            System.err.println("企业职位操作过程中发生错误: " + e.getMessage());
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/homepage/corporate_homepage.html?error=system");
        } catch (Exception e) {
            // 记录错误日志
            System.err.println("企业职位操作过程中发生错误: " + e.getMessage());
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/homepage/corporate_homepage.html?error=system");
        }
    }
} 