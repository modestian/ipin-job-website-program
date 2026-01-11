package com.scu.ipin.servlet;

import com.scu.ipin.bean.Company;
import com.scu.ipin.dao.impl.CompanyDAOImpl;
import com.scu.ipin.util.DBUtils;
import com.scu.ipin.util.JsonResponseUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/admin_corporate_info_detail_servlet")
public class admin_corporate_info_detail_servlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private CompanyDAOImpl companyDAO;

    @Override
    public void init() throws ServletException {
        super.init();
        Connection connection = null;
        try {
            connection = DBUtils.getConnection();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        companyDAO = new CompanyDAOImpl(connection);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");

        String companyId = request.getParameter("companyId");
        String action = request.getParameter("action");

        try {
            if ("getAllCompanies".equals(action)) {
                handleGetAllCompanies(request, response);
                return;
            }

            if (companyId == null || companyId.isEmpty()) {
                JsonResponseUtil.writeError(response, 400, "企业ID不能为空");
                return;
            }

            int id = Integer.parseInt(companyId);
            Company company = companyDAO.findById(id);

            if (company == null) {
                JsonResponseUtil.writeError(response, 404, "企业不存在");
            } else {
                Map<String, Object> companyData = new HashMap<>();
                companyData.put("companyId", company.getCompanyId());
                companyData.put("userId", company.getUserId());
                companyData.put("name", company.getName());
                companyData.put("area", company.getArea());
                companyData.put("size", company.getSize());
                companyData.put("type", company.getType());
                companyData.put("brief", company.getBrief());
                companyData.put("companyImg", company.getCompanyImg());
                companyData.put("viewCount", company.getViewCount());

                JsonResponseUtil.writeSuccess(response, companyData);
            }
        } catch (NumberFormatException e) {
            JsonResponseUtil.writeError(response, 400, "企业ID格式不正确");
        } catch (SQLException e) {
            e.printStackTrace();
            JsonResponseUtil.writeError(response, 500, "数据库操作失败: " + e.getMessage());
        }
    }

    private void handleGetAllCompanies(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        List<Company> companies = companyDAO.findAll();
        JsonResponseUtil.writeSuccess(response, companies);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");

        try {
            if ("add".equals(action)) {
                handleAddCompany(request, response);
            } else {
                handleUpdateCompany(request, response);
            }
        } catch (NumberFormatException e) {
            JsonResponseUtil.writeError(response, 400, "参数格式不正确");
        } catch (SQLException e) {
            e.printStackTrace();
            JsonResponseUtil.writeError(response, 500, "数据库操作失败: " + e.getMessage());
        }
    }

    private void handleAddCompany(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        String userIdStr = request.getParameter("userId");
        String name = request.getParameter("name");
        String area = request.getParameter("area");
        String size = request.getParameter("size");
        String type = request.getParameter("type");
        String brief = request.getParameter("brief");
        String companyImg = request.getParameter("companyImg");

        // 验证必填字段
        if (userIdStr == null || userIdStr.isEmpty() ||
                name == null || name.isEmpty() ||
                area == null || area.isEmpty() ||
                size == null || size.isEmpty() ||
                type == null || type.isEmpty() ||
                brief == null || brief.isEmpty()) {
            JsonResponseUtil.writeError(response, 400, "必填字段不能为空");
            return;
        }

        try {
            int userId = Integer.parseInt(userIdStr);

            Company company = new Company();
            company.setUserId(userId);
            company.setName(name);
            company.setArea(area);
            company.setSize(size);
            company.setType(type);
            company.setBrief(brief);
            company.setCompanyImg(companyImg != null ? companyImg : "");
            company.setViewCount(0);

            int companyId = companyDAO.insert(company);

            if (companyId > 0) {
                Map<String, Object> result = new HashMap<>();
                result.put("companyId", companyId);
                JsonResponseUtil.writeSuccess(response, result);
            } else {
                JsonResponseUtil.writeError(response, 500, "企业添加失败");
            }
        } catch (NumberFormatException e) {
            JsonResponseUtil.writeError(response, 400, "用户ID格式不正确");
        }
    }

    private void handleUpdateCompany(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        String companyId = request.getParameter("companyId");
        String name = request.getParameter("name");
        String area = request.getParameter("area");
        String size = request.getParameter("size");
        String type = request.getParameter("type");
        String brief = request.getParameter("brief");
        String companyImg = request.getParameter("companyImg");

        if (companyId == null || companyId.isEmpty()) {
            JsonResponseUtil.writeError(response, 400, "企业ID不能为空");
            return;
        }

        int id = Integer.parseInt(companyId);
        Company company = companyDAO.findById(id);

        if (company == null) {
            JsonResponseUtil.writeError(response, 404, "未找到指定的企业");
            return;
        }

        // 更新企业信息
        company.setName(name);
        company.setArea(area);
        company.setSize(size);
        company.setType(type);
        company.setBrief(brief);
        company.setCompanyImg(companyImg);

        boolean success = companyDAO.update(company);

        if (success) {
            JsonResponseUtil.writeSuccess(response, "企业信息更新成功");
        } else {
            JsonResponseUtil.writeError(response, 500, "企业信息更新失败");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");

        String companyId = request.getParameter("companyId");

        if (companyId == null || companyId.isEmpty()) {
            JsonResponseUtil.writeError(response, 400, "企业ID不能为空");
            return;
        }

        try {
            int id = Integer.parseInt(companyId);
            boolean success = companyDAO.delete(id);

            if (success) {
                JsonResponseUtil.writeSuccess(response, "企业删除成功");
            } else {
                JsonResponseUtil.writeError(response, 500, "企业删除失败");
            }
        } catch (NumberFormatException e) {
            JsonResponseUtil.writeError(response, 400, "企业ID格式不正确");
        } catch (SQLException e) {
            e.printStackTrace();
            JsonResponseUtil.writeError(response, 500, "数据库操作失败: " + e.getMessage());
        }
    }
}