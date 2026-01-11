package com.scu.ipin.servlet;

import com.scu.ipin.bean.Job;
import com.scu.ipin.bean.Company;
import com.scu.ipin.dao.JobDAO;
import com.scu.ipin.dao.CompanyDAO;
import com.scu.ipin.dao.impl.JobDAOImpl;
import com.scu.ipin.dao.impl.CompanyDAOImpl;
import com.scu.ipin.util.JsonResponseUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/Jobseeker_Job_DisplayInDetail_Servlet")
public class Jobseeker_Job_DisplayInDetail_Servlet extends HttpServlet {
    
    private JobDAO jobDAO;
    private CompanyDAO companyDAO;

    @Override
    public void init() throws ServletException {
        jobDAO = new JobDAOImpl();
        companyDAO = new CompanyDAOImpl();
    }

    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 设置格式和编码
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        // 处理传过来的参数
        String jobIdStr = request.getParameter("id");
        if (jobIdStr == null || jobIdStr.trim().isEmpty()) {
            JsonResponseUtil.writeError(response, 400, "职位ID不能为空");
            return;
        }

        try {
            int jobId = Integer.parseInt(jobIdStr);
            
            // 获取职位信息
            Job job = jobDAO.findById(jobId);
            if (job == null) {
                JsonResponseUtil.writeError(response, 404, "职位不存在");
                return;
            }

            // 获取公司信息
            Company company = companyDAO.findById(job.getCompanyId());
            if (company == null) {
                JsonResponseUtil.writeError(response, 404, "公司信息不存在");
                return;
            }



            // 创建一个Map对象
            Map<String, Object> responseData = new HashMap<>();
            
            // 构造职位详情数据
            Map<String, Object> jobDetail = new HashMap<>();
            jobDetail.put("jobId", job.getJobId());
            jobDetail.put("companyId", job.getCompanyId());
            jobDetail.put("name", job.getName());
            jobDetail.put("hiringNum", job.getHiringNum());
            jobDetail.put("salary", job.getSalary());
            jobDetail.put("location", job.getLocation());
            jobDetail.put("description", job.getDescription());
            jobDetail.put("deadline", job.getDeadline());
            jobDetail.put("state", job.getState());
            
            // 添加公司信息
            jobDetail.put("companyName", company.getName());
            jobDetail.put("companyType", company.getType());
            jobDetail.put("companySize", company.getSize());
            jobDetail.put("companyArea", company.getArea());
            jobDetail.put("companyBrief", company.getBrief());
            
            responseData.put("job", jobDetail);

            // 返回json格式的数据
            JsonResponseUtil.writeSuccess(response, responseData);
            
        } catch (NumberFormatException e) {
            JsonResponseUtil.writeError(response, 400, "职位ID格式错误");
        } catch (SQLException e) {
            JsonResponseUtil.writeError(response, 500, "数据库查询失败: " + e.getMessage());
        } catch (Exception e) {
            JsonResponseUtil.writeError(response, 500, "系统错误: " + e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        JsonResponseUtil.writeError(response, 405, "不支持POST方法");
    }

    @Override
    public void destroy() {
        // 清理资源
        jobDAO = null;
        companyDAO = null;
    }
} 