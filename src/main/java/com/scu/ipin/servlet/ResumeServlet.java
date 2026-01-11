package com.scu.ipin.servlet;

import com.scu.ipin.bean.ResumeBasic;
import com.scu.ipin.dao.impl.ResumeBasicDAOImpl;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet("/ResumeServlet")
public class ResumeServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 查询当前用户的简历
        HttpSession session = request.getSession();
        Object userObj = session.getAttribute("user");
        if (userObj == null) {
            response.sendRedirect(request.getContextPath() + "/login/job_login.html?error=needlogin");
            return;
        }
        int userId = ((com.scu.ipin.bean.User)userObj).getUserId();
        try {
            ResumeBasicDAOImpl resumeDAO = new ResumeBasicDAOImpl();
            List<ResumeBasic> resumes = resumeDAO.findByApplicantId(userId);
            request.setAttribute("resumes", resumes);
            request.getRequestDispatcher("/function/resume_submission.html").forward(request, response);
        } catch (Exception e) {
            // 记录错误日志
            System.err.println("简历查询过程中发生错误: " + e.getMessage());
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/function/resume_submission.html?error=system");
        }
    }
    
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 新增/修改/删除简历
        String action = request.getParameter("action");
        HttpSession session = request.getSession();
        Object userObj = session.getAttribute("user");
        if (userObj == null) {
            response.sendRedirect(request.getContextPath() + "/login/job_login.html?error=needlogin");
            return;
        }
        int userId = ((com.scu.ipin.bean.User)userObj).getUserId();
        
        try {
            ResumeBasicDAOImpl resumeDAO = new ResumeBasicDAOImpl();
            final String ADD_ACTION = "add";
            final String UPDATE_ACTION = "update";
            final String DELETE_ACTION = "delete";
            
            if (ADD_ACTION.equals(action)) {
                // 新增简历
                ResumeBasic resume = new ResumeBasic();
                resume.setApplicantId(userId);
                resume.setRealname(request.getParameter("realname"));
                resume.setEmail(request.getParameter("email"));
                resume.setPhone(request.getParameter("phone"));
                resume.setGender(request.getParameter("gender"));
                resume.setCurrentLocation(request.getParameter("currentLocation"));
                resume.setResidentLocation(request.getParameter("residentLocation"));
                resume.setIntention(request.getParameter("intention"));
                resume.setExperienceSummary(request.getParameter("experienceSummary"));
                resume.setViewCount(0);
                
                int result = resumeDAO.insert(resume);
                if (result > 0) {
                    response.sendRedirect(request.getContextPath() + "/function/resume_submission.html?success=add");
                } else {
                    response.sendRedirect(request.getContextPath() + "/function/resume_submission.html?error=add");
                }
            } else if (UPDATE_ACTION.equals(action)) {
                // 修改简历
                int resumeId = Integer.parseInt(request.getParameter("resumeId"));
                ResumeBasic resume = resumeDAO.findById(resumeId);
                if (resume != null && resume.getApplicantId() == userId) {
                    resume.setRealname(request.getParameter("realname"));
                    resume.setEmail(request.getParameter("email"));
                    resume.setPhone(request.getParameter("phone"));
                    resume.setGender(request.getParameter("gender"));
                    resume.setCurrentLocation(request.getParameter("currentLocation"));
                    resume.setResidentLocation(request.getParameter("residentLocation"));
                    resume.setIntention(request.getParameter("intention"));
                    resume.setExperienceSummary(request.getParameter("experienceSummary"));
                    
                    boolean result = resumeDAO.update(resume);
                    if (result) {
                        response.sendRedirect(request.getContextPath() + "/function/resume_submission.html?success=update");
                    } else {
                        response.sendRedirect(request.getContextPath() + "/function/resume_submission.html?error=update");
                    }
                } else {
                    response.sendRedirect(request.getContextPath() + "/function/resume_submission.html?error=unauthorized");
                }
            } else if (DELETE_ACTION.equals(action)) {
                // 删除简历
                int resumeId = Integer.parseInt(request.getParameter("resumeId"));
                ResumeBasic resume = resumeDAO.findById(resumeId);
                if (resume != null && resume.getApplicantId() == userId) {
                    boolean result = resumeDAO.delete(resumeId);
                    if (result) {
                        response.sendRedirect(request.getContextPath() + "/function/resume_submission.html?success=delete");
                    } else {
                        response.sendRedirect(request.getContextPath() + "/function/resume_submission.html?error=delete");
                    }
                } else {
                    response.sendRedirect(request.getContextPath() + "/function/resume_submission.html?error=unauthorized");
                }
            }
        } catch (Exception e) {
            // 记录错误日志
            System.err.println("简历操作过程中发生错误: " + e.getMessage());
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/function/resume_submission.html?error=system");
        }
    }
} 