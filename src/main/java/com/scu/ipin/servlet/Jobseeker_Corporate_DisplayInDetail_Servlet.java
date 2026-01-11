package com.scu.ipin.servlet;

import com.scu.ipin.bean.Company;
import com.scu.ipin.dao.impl.CompanyDAOImpl;
import com.scu.ipin.util.DBUtils;
import com.scu.ipin.util.JsonResponseUtil;

import javax.servlet.http.HttpServlet;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/Jobseeker_Corporate_DisplayInDetail_Servlet")
public class Jobseeker_Corporate_DisplayInDetail_Servlet extends HttpServlet{

    //先新建一个CompanyDAOImpl对象
    private CompanyDAOImpl companyDAO;

    @Override
    public void init() throws ServletException {
        super.init();
        companyDAO = new CompanyDAOImpl();
    }

    //处理get请求
    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        //设置格式和编码
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        PrintWriter out = response.getWriter();

        //处理传过来的参数
        int id = Integer.parseInt(request.getParameter("id"));

        Company company;
        try {
            // 先获取企业信息
            company = companyDAO.findById(id);
            
            // 如果企业存在，增加浏览次数
            if (company != null) {
                companyDAO.incrementViewCount(id);
                // 重新获取更新后的企业信息（包含最新的浏览次数）
                company = companyDAO.findById(id);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        //创建一个Map对象
        Map<String, Object> responseData = new HashMap<String, Object>();
        //把搜索到的公司情况放进去
        responseData.put("company", company);

        //返回json格式的数据
        JsonResponseUtil.writeSuccess(response,responseData);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        JsonResponseUtil.writeError(response, 405, "不支持POST方法");
    }

    @Override
    public void destroy() {
        // 清理资源
        if (companyDAO != null) {
            try {
                companyDAO = null;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
