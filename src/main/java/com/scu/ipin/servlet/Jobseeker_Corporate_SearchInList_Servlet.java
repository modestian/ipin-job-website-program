package com.scu.ipin.servlet;

import com.scu.ipin.bean.Company;
import com.scu.ipin.dao.impl.CompanyDAOImpl;
import com.scu.ipin.util.DBUtils;
import com.scu.ipin.util.JsonResponseUtil;

import javax.servlet.http.HttpServlet;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/Jobseeker_Corporate_SearchInList_Servlet")
public class Jobseeker_Corporate_SearchInList_Servlet extends HttpServlet {

    //新建公司的数据库操作对象
    private CompanyDAOImpl companyDAO;

    @Override
    public void init() throws ServletException {
        super.init();
        companyDAO = new CompanyDAOImpl();
    }

    //处理GET请求
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // 设置响应内容类型和编码
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        //获取前端传输过来的参数
        String pageParam=request.getParameter("page");
        String limitParam=request.getParameter("limit");
        String keywordParam=request.getParameter("keyword");

        //
        try {
            if(keywordParam!=null&&!keywordParam.trim().isEmpty())
            {
                //处理搜索的逻辑
                handleRequestSearch(response,keywordParam);
            }
            else
            {
                //处理分页的逻辑
                handleRequestPage(response,pageParam,limitParam);
            }
        } catch (Exception e) {
            e.printStackTrace();
            //返回错误的响应
            JsonResponseUtil.writeError(response,500,"服务器内部错误");
        }
    }


    private void handleRequestPage(HttpServletResponse response,String pageParam,String limitParam) throws Exception
    {
        int page = pageParam != null ? Integer.parseInt(pageParam) : 1;
        int limit = limitParam != null ? Integer.parseInt(limitParam) : 5;
        int offset = (page - 1) * limit;

        System.out.println("查询参数 - offset: " + offset + ", limit: " + limit);
        // 查询数据
        List<Company> companies = companyDAO.findByPage(offset, limit);
        int totalCount = companyDAO.count();

        System.out.println("查询结果 - 数量: " + companies.size() + ", 总数: " + totalCount);
        //构建响应数据
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("companies", companies);
        responseData.put("totalCount", totalCount);

        //成功返回响 应
        JsonResponseUtil.writeSuccess(response,responseData);

    }

    // 修改 handleRequestSearch 方法
    private void handleRequestSearch(HttpServletResponse response, String keyword) throws Exception {
        // 查询名字、地址、类型或简介符合的公司
        List<Company> companies = companyDAO.findByMultipleFields(keyword);

        // 构建响应数据，保持与分页查询相同的结构
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("companies", companies);
        responseData.put("totalCount", companies.size()); // 搜索时返回实际匹配数量

        // 返回响应
        JsonResponseUtil.writeSuccess(response, responseData);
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
