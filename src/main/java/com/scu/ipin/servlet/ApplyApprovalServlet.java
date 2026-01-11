package com.scu.ipin.servlet;

import com.scu.ipin.bean.JobApply;
import com.scu.ipin.dao.impl.JobApplyDAOImpl;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet("/ApplyApprovalServlet")
public class ApplyApprovalServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String applyId = request.getParameter("applyId");
        String action = request.getParameter("action"); // approve/reject
        try {
            JobApplyDAOImpl jobApplyDAO = new JobApplyDAOImpl();
            JobApply jobApply = jobApplyDAO.getJobApplyById(Integer.parseInt(applyId));
            if (jobApply != null) {
                final String APPROVE_ACTION = "approve";
                final int APPROVED_STATE = 1; // 批准
                final int REJECTED_STATE = 2; // 拒绝
                
                if (APPROVE_ACTION.equals(action)) {
                    jobApply.setApplyState(APPROVED_STATE);
                } else {
                    jobApply.setApplyState(REJECTED_STATE);
                }
                jobApplyDAO.updateJobApply(jobApply);
                response.sendRedirect(request.getContextPath() + "/admin/apply_list.jsp?approval=success");
            } else {
                response.sendRedirect(request.getContextPath() + "/admin/apply_list.jsp?approval=fail");
            }
        } catch (Exception e) {
            // 记录错误日志
            System.err.println("申请审批过程中发生错误: " + e.getMessage());
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/admin/apply_list.jsp?approval=system");
        }
    }
    
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 查询所有申请记录
        try {
            JobApplyDAOImpl jobApplyDAO = new JobApplyDAOImpl();
            List<JobApply> applyList = jobApplyDAO.getAllJobApplies();
            request.setAttribute("applyList", applyList);
            request.getRequestDispatcher("/admin/apply_list.jsp").forward(request, response);
        } catch (Exception e) {
            // 记录错误日志
            System.err.println("查询申请列表过程中发生错误: " + e.getMessage());
            e.printStackTrace();
            request.setAttribute("error", "系统繁忙，请稍后再试");
            request.getRequestDispatcher("/admin/apply_list.jsp").forward(request, response);
        }
    }
} 