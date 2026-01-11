package com.scu.ipin.filter;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebFilter(urlPatterns = {"/homepage/*", "/admin/*", "/function/*"})
public class AuthFilter implements Filter {
    
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        System.out.println("认证过滤器已初始化");
    }
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        HttpSession session = httpRequest.getSession(false);
        
        // 获取请求的URI
        String requestURI = httpRequest.getRequestURI();
        String contextPath = httpRequest.getContextPath();
        
        System.out.println("访问路径: " + requestURI);
        
        // 检查用户是否已登录（支持管理员/企业用户和求职者）
        if (session == null || (session.getAttribute("user") == null && session.getAttribute("applicant") == null)) {
            System.out.println("用户未登录，重定向到登录页面");
            httpResponse.sendRedirect(contextPath + "/login/admin_login.html?error=needlogin");
            return;
        }
        
        // 检查登录时间（可选：设置session超时）
        Long loginTime = (Long) session.getAttribute("loginTime");
        if (loginTime != null) {
            long currentTime = System.currentTimeMillis();
            long sessionTimeout = 30 * 60 * 1000; // 30分钟超时
            
            if (currentTime - loginTime > sessionTimeout) {
                System.out.println("Session已超时，重新登录");
                session.invalidate();
                httpResponse.sendRedirect(contextPath + "/login/admin_login.html?error=timeout");
                return;
            }
        }
        
        // 检查用户权限（根据角色限制访问）
        Object userObj = session.getAttribute("user");
        Object applicantObj = session.getAttribute("applicant");
        
        // 处理管理员/企业用户
        if (userObj != null) {
            try {
                com.scu.ipin.bean.User user = (com.scu.ipin.bean.User) userObj;
                String userRole = user.getRole();
                
                // 管理员可以访问所有页面
                if ("管理员".equals(userRole)) {
                    System.out.println("管理员访问: " + requestURI);
                    chain.doFilter(request, response);
                    return;
                }
                
                // 企业用户只能访问企业相关页面
                if ("企业用户".equals(userRole)) {
                    if (requestURI.contains("/admin/") && !requestURI.contains("/admin/company_")) {
                        System.out.println("企业用户尝试访问管理员页面，拒绝访问");
                        httpResponse.sendRedirect(contextPath + "/homepage/corporate_homepage.html?error=unauthorized");
                        return;
                    }
                    System.out.println("企业用户访问: " + requestURI);
                    chain.doFilter(request, response);
                    return;
                }
                
                // 其他角色（求职者）只能访问求职相关页面
                if (requestURI.contains("/admin/") || requestURI.contains("/homepage/corporate_")) {
                    System.out.println("求职者尝试访问受限页面，拒绝访问");
                    httpResponse.sendRedirect(contextPath + "/homepage/jobseeker_homepage.html?error=unauthorized");
                    return;
                }
                
                System.out.println("求职者访问: " + requestURI);
                chain.doFilter(request, response);
                
            } catch (Exception e) {
                System.err.println("权限检查过程中发生错误: " + e.getMessage());
                httpResponse.sendRedirect(contextPath + "/login/admin_login.html?error=system");
            }
        } 
        // 处理求职者用户
        else if (applicantObj != null) {
            try {
                com.scu.ipin.bean.Applicant applicant = (com.scu.ipin.bean.Applicant) applicantObj;
                
                // 求职者只能访问求职相关页面，不能访问管理员/企业页面
                if (requestURI.contains("/admin/") || requestURI.contains("/homepage/corporate_")) {
                    System.out.println("求职者尝试访问受限页面，拒绝访问");
                    httpResponse.sendRedirect(contextPath + "/homepage/jobseeker_homepage.html?error=unauthorized");
                    return;
                }
                
                System.out.println("求职者访问: " + requestURI + ", 姓名: " + applicant.getRealname());
                chain.doFilter(request, response);
                
            } catch (Exception e) {
                System.err.println("求职者权限检查过程中发生错误: " + e.getMessage());
                httpResponse.sendRedirect(contextPath + "/login/job_login.html?error=system");
            }
        } else {
            System.out.println("Session中用户信息异常，重新登录");
            httpResponse.sendRedirect(contextPath + "/login/admin_login.html?error=needlogin");
        }
    }
    
    @Override
    public void destroy() {
        System.out.println("认证过滤器已销毁");
    }
}