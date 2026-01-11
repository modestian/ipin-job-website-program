package com.scu.ipin.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.scu.ipin.bean.Job;
import com.scu.ipin.bean.User;
import com.scu.ipin.bean.Company;
import com.scu.ipin.dao.JobDAO;
import com.scu.ipin.dao.CompanyDAO;
import com.scu.ipin.dao.impl.JobDAOImpl;
import com.scu.ipin.dao.impl.CompanyDAOImpl;
import com.scu.ipin.util.JsonResponseUtil;
import com.scu.ipin.util.JsonUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/CorporateJobDetailApiServlet")
public class CorporateJobDetailApiServlet extends HttpServlet {
    private final JobDAO jobDAO = new JobDAOImpl();
    private final CompanyDAO companyDAO = new CompanyDAOImpl();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        Map<String, Object> result = new HashMap<>();

        try {
            // 获取当前登录用户的企业信息
            HttpSession session = request.getSession(false);
            User user = (session != null) ? (User) session.getAttribute("user") : null;
            
            if (user == null) {
                JsonResponseUtil.writeError(response, 401, "用户未登录");
                return;
            }

            // 获取用户对应的公司信息
            Company company = companyDAO.findByUserId(user.getUserId());
            if (company == null) {
                JsonResponseUtil.writeError(response, 403, "未找到对应的公司信息");
                return;
            }

            // 获取职位ID参数
            String jobIdStr = request.getParameter("jobId");
            if (jobIdStr == null || jobIdStr.trim().isEmpty()) {
                JsonResponseUtil.writeError(response, 400, "职位ID不能为空");
                return;
            }

            int jobId = Integer.parseInt(jobIdStr);
            
            // 获取职位信息
            Job job = jobDAO.findById(jobId);
            if (job == null) {
                JsonResponseUtil.writeError(response, 404, "职位不存在");
                return;
            }

            // 验证职位是否属于当前公司
            if (job.getCompanyId() != company.getCompanyId()) {
                JsonResponseUtil.writeError(response, 403, "无权查看此职位");
                return;
            }

            // 构造返回数据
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

            result.put("success", true);
            result.put("data", jobDetail);

        } catch (NumberFormatException e) {
            JsonResponseUtil.writeError(response, 400, "职位ID格式错误");
            return;
        } catch (Exception e) {
            JsonResponseUtil.writeError(response, 500, "查询失败: " + e.getMessage());
            return;
        }

        // 直接输出JSON，保持与前端期望的格式一致
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(JsonUtil.toJsonQuietly(result));
    }
} 