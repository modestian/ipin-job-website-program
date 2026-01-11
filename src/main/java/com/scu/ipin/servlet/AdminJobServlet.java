package com.scu.ipin.servlet;

import com.scu.ipin.bean.Job;
import com.scu.ipin.dao.impl.JobDAOImpl;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/AdminJobServlet")
public class AdminJobServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            JobDAOImpl jobDAO = new JobDAOImpl();
            List<Job> jobList = jobDAO.findAll();
            request.setAttribute("jobList", jobList);
            request.getRequestDispatcher("/admin/job_list.jsp").forward(request, response);
        } catch (SQLException e) {
            // 记录错误日志
            System.err.println("查询职位列表过程中发生错误: " + e.getMessage());
            e.printStackTrace();
            request.setAttribute("error", "系统繁忙，请稍后再试");
            request.getRequestDispatcher("/admin/job_list.jsp").forward(request, response);
        } catch (Exception e) {
            // 记录错误日志
            System.err.println("查询职位列表过程中发生错误: " + e.getMessage());
            e.printStackTrace();
            request.setAttribute("error", "系统繁忙，请稍后再试");
            request.getRequestDispatcher("/admin/job_list.jsp").forward(request, response);
        }
    }
    
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 新增/修改/删除职位
        String action = request.getParameter("action");
        try {
            JobDAOImpl jobDAO = new JobDAOImpl();
            final String ADD_ACTION = "add";
            final String UPDATE_ACTION = "update";
            final String DELETE_ACTION = "delete";
            final String RECRUITING_STATE = "招聘中";
            
            if (ADD_ACTION.equals(action)) {
                // 新增职位
                Job job = new Job();
                job.setCompanyId(Integer.parseInt(request.getParameter("companyId")));
                job.setName(request.getParameter("name"));
                job.setDescription(request.getParameter("description"));
                job.setSalary(request.getParameter("salary"));
                job.setLocation(request.getParameter("location"));
                job.setHiringNum(Integer.parseInt(request.getParameter("hiringNum")));
                job.setState(RECRUITING_STATE);
                
                jobDAO.insert(job);
                response.sendRedirect(request.getContextPath() + "/admin/job_list.jsp?success=add");
            } else if (UPDATE_ACTION.equals(action)) {
                // 修改职位
                int jobId = Integer.parseInt(request.getParameter("jobId"));
                Job job = jobDAO.findById(jobId);
                if (job != null) {
                    job.setCompanyId(Integer.parseInt(request.getParameter("companyId")));
                    job.setName(request.getParameter("name"));
                    job.setDescription(request.getParameter("description"));
                    job.setSalary(request.getParameter("salary"));
                    job.setLocation(request.getParameter("location"));
                    job.setHiringNum(Integer.parseInt(request.getParameter("hiringNum")));
                    
                    jobDAO.update(job);
                    response.sendRedirect(request.getContextPath() + "/admin/job_list.jsp?success=update");
                } else {
                    response.sendRedirect(request.getContextPath() + "/admin/job_list.jsp?error=notfound");
                }
            } else if (DELETE_ACTION.equals(action)) {
                // 删除职位
                int jobId = Integer.parseInt(request.getParameter("jobId"));
                jobDAO.delete(jobId);
                response.sendRedirect(request.getContextPath() + "/admin/job_list.jsp?success=delete");
            }
        } catch (SQLException e) {
            // 记录错误日志
            System.err.println("职位管理操作过程中发生错误: " + e.getMessage());
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/admin/job_list.jsp?error=system");
        } catch (Exception e) {
            // 记录错误日志
            System.err.println("职位管理操作过程中发生错误: " + e.getMessage());
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/admin/job_list.jsp?error=system");
        }
    }
} 