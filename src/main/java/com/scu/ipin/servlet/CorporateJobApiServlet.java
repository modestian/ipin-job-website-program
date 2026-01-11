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
import java.util.List;
import java.util.Map;

@WebServlet("/CorporateJobApiServlet")
public class CorporateJobApiServlet extends HttpServlet {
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

            int companyId = company.getCompanyId();

            // 新增：支持通过jobId参数获取单个职位详情
            String jobIdStr = request.getParameter("jobId");
            if (jobIdStr != null && !jobIdStr.trim().isEmpty()) {
                int jobId = Integer.parseInt(jobIdStr);
                Job job = jobDAO.findById(jobId);
                if (job == null || job.getCompanyId() != companyId) {
                    JsonResponseUtil.writeError(response, 404, "职位不存在或无权访问");
                    return;
                }
                result.put("success", true);
                result.put("data", job);
                response.getWriter().write(JsonUtil.toJsonQuietly(result));
                return;
            }

            // 获取分页参数
            int page = 1;
            int pageSize = 10;
            try {
                String pageStr = request.getParameter("page");
                String pageSizeStr = request.getParameter("pageSize");
                if (pageStr != null && !pageStr.trim().isEmpty()) {
                    page = Integer.parseInt(pageStr);
                }
                if (pageSizeStr != null && !pageSizeStr.trim().isEmpty()) {
                    pageSize = Integer.parseInt(pageSizeStr);
                }
            } catch (NumberFormatException e) {
                JsonResponseUtil.writeError(response, 400, "分页参数格式错误");
                return;
            }

            // 获取搜索参数
            String search = request.getParameter("search");
            
            List<Job> pageList;
            int total;
            int totalPages;

            if (search != null && !search.trim().isEmpty()) {
                // 带搜索的分页查询
                int offset = (page - 1) * pageSize;
                pageList = jobDAO.findByCompanyIdAndSearch(companyId, search.trim(), offset, pageSize);
                total = jobDAO.countByCompanyIdAndSearch(companyId, search.trim());
            } else {
                // 普通分页查询
                int offset = (page - 1) * pageSize;
                pageList = jobDAO.findByCompanyIdWithPagination(companyId, offset, pageSize);
                total = jobDAO.countByCompanyId(companyId);
            }

            totalPages = (int) Math.ceil((double) total / pageSize);

            // 构造前端需要的字段格式
            List<Map<String, Object>> pageListForFront = new java.util.ArrayList<>();
            for (Job job : pageList) {
                Map<String, Object> map = new HashMap<>();
                map.put("jobId", job.getJobId());
                map.put("companyId", job.getCompanyId());
                map.put("name", job.getName());
                map.put("hiringNum", job.getHiringNum());
                map.put("salary", job.getSalary());
                map.put("location", job.getLocation());
                map.put("description", job.getDescription());
                map.put("deadline", job.getDeadline());
                map.put("state", job.getState());
                pageListForFront.add(map);
            }

            result.put("success", true);
            result.put("data", pageListForFront);
            result.put("total", total);
            result.put("totalPages", totalPages);
            result.put("page", page);

        } catch (Exception e) {
            JsonResponseUtil.writeError(response, 500, "查询失败: " + e.getMessage());
            return;
        }

        // 直接输出JSON，保持与前端期望的格式一致
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(JsonUtil.toJsonQuietly(result));
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        Map<String, Object> result = new HashMap<>();

        try {
            String jobIdStr = request.getParameter("jobId");
            if (jobIdStr == null || jobIdStr.trim().isEmpty()) {
                JsonResponseUtil.writeError(response, 400, "职位ID不能为空");
                return;
            }

            int jobId = Integer.parseInt(jobIdStr);
            
            // 验证当前用户是否有权限删除此职位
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

            Job job = jobDAO.findById(jobId);
            if (job == null || job.getCompanyId() != company.getCompanyId()) {
                JsonResponseUtil.writeError(response, 403, "无权删除此职位");
                return;
            }

            boolean success = jobDAO.delete(jobId);
            Map<String, Object> deleteResult = new HashMap<>();
            if (success) {
                deleteResult.put("success", true);
                deleteResult.put("message", "删除成功");
            } else {
                deleteResult.put("success", false);
                deleteResult.put("message", "删除失败");
            }
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(JsonUtil.toJsonQuietly(deleteResult));

        } catch (NumberFormatException e) {
            JsonResponseUtil.writeError(response, 400, "职位ID格式错误");
        } catch (Exception e) {
            JsonResponseUtil.writeError(response, 500, "删除失败: " + e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        try {
            HttpSession session = request.getSession(false);
            User user = (session != null) ? (User) session.getAttribute("user") : null;
            if (user == null) {
                JsonResponseUtil.writeError(response, 401, "用户未登录");
                return;
            }
            Company company = companyDAO.findByUserId(user.getUserId());
            if (company == null) {
                JsonResponseUtil.writeError(response, 403, "未找到对应的公司信息");
                return;
            }
            int companyId = company.getCompanyId();
            // 读取JSON
            Job job = objectMapper.readValue(request.getReader(), Job.class);
            job.setCompanyId(companyId);
            job.setState(job.getState() == null ? "开放" : job.getState());
            int result = jobDAO.insert(job);
            if (result > 0) {
                JsonResponseUtil.writeSuccess(response, null);
            } else {
                JsonResponseUtil.writeError(response, 500, "新增职位失败");
            }
        } catch (Exception e) {
            JsonResponseUtil.writeError(response, 500, "新增职位异常: " + e.getMessage());
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        try {
            HttpSession session = request.getSession(false);
            User user = (session != null) ? (User) session.getAttribute("user") : null;
            if (user == null) {
                JsonResponseUtil.writeError(response, 401, "用户未登录");
                return;
            }
            Company company = companyDAO.findByUserId(user.getUserId());
            if (company == null) {
                JsonResponseUtil.writeError(response, 403, "未找到对应的公司信息");
                return;
            }
            int companyId = company.getCompanyId();
            Job job = objectMapper.readValue(request.getReader(), Job.class);
            if (job.getJobId() <= 0) {
                JsonResponseUtil.writeError(response, 400, "缺少职位ID");
                return;
            }
            Job old = jobDAO.findById(job.getJobId());
            if (old == null || old.getCompanyId() != companyId) {
                JsonResponseUtil.writeError(response, 403, "无权编辑该职位");
                return;
            }
            job.setCompanyId(companyId);
            boolean success = jobDAO.update(job);
            if (success) {
                JsonResponseUtil.writeSuccess(response, null);
            } else {
                JsonResponseUtil.writeError(response, 500, "编辑职位失败");
            }
        } catch (Exception e) {
            JsonResponseUtil.writeError(response, 500, "编辑职位异常: " + e.getMessage());
        }
    }
} 