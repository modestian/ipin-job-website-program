package com.scu.ipin.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.scu.ipin.bean.Company;
import com.scu.ipin.bean.User;
import com.scu.ipin.dao.impl.CompanyDAOImpl;
import com.scu.ipin.util.DBUtils;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.Connection;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/CorporateInfoApiServlet")
public class CorporateInfoApiServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        Map<String, Object> result = new HashMap<>();
        try (Connection conn = DBUtils.getConnection()) {
            HttpSession session = request.getSession(false);
            User user = (session != null) ? (User) session.getAttribute("user") : null;
            if (user == null) {
                result.put("success", false);
                result.put("message", "未登录或会话失效");
            } else {
                CompanyDAOImpl companyDAO = new CompanyDAOImpl(conn);
                Company company = companyDAO.findByUserId(user.getUserId());
                if (company != null) {
                    result.put("success", true);
                    result.put("data", company);
                } else {
                    result.put("success", false);
                    result.put("message", "未找到企业信息");
                }
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取企业信息失败: " + e.getMessage());
        }
        new ObjectMapper().writeValue(response.getWriter(), result);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        Map<String, Object> result = new HashMap<>();
        try (Connection conn = DBUtils.getConnection()) {
            HttpSession session = request.getSession(false);
            User user = (session != null) ? (User) session.getAttribute("user") : null;
            if (user == null) {
                result.put("success", false);
                result.put("message", "未登录或会话失效");
            } else {
                ObjectMapper mapper = new ObjectMapper();
                Company reqCompany = mapper.readValue(request.getReader(), Company.class);
                CompanyDAOImpl companyDAO = new CompanyDAOImpl(conn);
                Company company = companyDAO.findByUserId(user.getUserId());
                if (company == null) {
                    result.put("success", false);
                    result.put("message", "未找到企业信息");
                } else {
                    // 只允许更新可编辑字段
                    company.setName(reqCompany.getName());
                    company.setArea(reqCompany.getArea());
                    company.setSize(reqCompany.getSize());
                    company.setType(reqCompany.getType());
                    company.setBrief(reqCompany.getBrief());
                    if (reqCompany.getCompanyImg() != null && !reqCompany.getCompanyImg().isEmpty()) {
                        company.setCompanyImg(reqCompany.getCompanyImg());
                    }
                    boolean success = companyDAO.update(company);
                    if (success) {
                        result.put("success", true);
                    } else {
                        result.put("success", false);
                        result.put("message", "保存失败");
                    }
                }
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "保存失败: " + e.getMessage());
        }
        new ObjectMapper().writeValue(response.getWriter(), result);
    }
} 