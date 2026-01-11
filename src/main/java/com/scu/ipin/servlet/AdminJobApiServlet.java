package com.scu.ipin.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.scu.ipin.dao.impl.JobDAOImpl;
import com.scu.ipin.bean.Job;
import com.scu.ipin.util.JsonResponseUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/AdminJobApiServlet")
public class AdminJobApiServlet extends HttpServlet {
    private JobDAOImpl jobDAO;
    private ObjectMapper objectMapper;

    @Override
    public void init() throws ServletException {
        jobDAO = new JobDAOImpl();
        objectMapper = new ObjectMapper();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        
        try {
            // 获取分页参数
            String pageStr = request.getParameter("page");
            String pageSizeStr = request.getParameter("pageSize");
            String searchTerm = request.getParameter("search");
            
            int page = pageStr != null ? Integer.parseInt(pageStr) : 1;
            int pageSize = pageSizeStr != null ? Integer.parseInt(pageSizeStr) : 5;
            int offset = (page - 1) * pageSize;
            
            List<Job> jobs;
            int total;
            
            if (searchTerm != null && !searchTerm.trim().isEmpty()) {
                // 搜索功能 - 这里简化处理，实际可以根据需要扩展搜索条件
                jobs = jobDAO.findAll(); // 获取所有职位然后在内存中过滤
                jobs = jobs.stream()
                    .filter(job -> job.getName().toLowerCase().contains(searchTerm.toLowerCase()) ||
                                   job.getLocation().toLowerCase().contains(searchTerm.toLowerCase()) ||
                                   (job.getDescription() != null && job.getDescription().toLowerCase().contains(searchTerm.toLowerCase())) ||
                                   String.valueOf(job.getCompanyId()).contains(searchTerm))
                    .collect(java.util.stream.Collectors.toList());
                total = jobs.size();
                // 手动分页
                int endIndex = Math.min(offset + pageSize, jobs.size());
                jobs = jobs.subList(offset, endIndex);
            } else {
                // 正常分页查询
                jobs = jobDAO.findByPage(offset, pageSize);
                total = jobDAO.count();
            }
            
            // 构建响应数据
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", jobs);
            result.put("total", total);
            result.put("page", page);
            result.put("pageSize", pageSize);
            result.put("totalPages", (int) Math.ceil((double) total / pageSize));
            
            String jsonResponse = objectMapper.writeValueAsString(result);
            response.getWriter().write(jsonResponse);
            
        } catch (SQLException e) {
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("success", false);
            errorResult.put("message", "数据库查询失败: " + e.getMessage());
            response.getWriter().write(objectMapper.writeValueAsString(errorResult));
        } catch (NumberFormatException e) {
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("success", false);
            errorResult.put("message", "参数格式错误");
            response.getWriter().write(objectMapper.writeValueAsString(errorResult));
        } catch (Exception e) {
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("success", false);
            errorResult.put("message", "系统错误: " + e.getMessage());
            response.getWriter().write(objectMapper.writeValueAsString(errorResult));
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        
        try {
            String jobIdStr = request.getParameter("jobId");
            if (jobIdStr == null) {
                JsonResponseUtil.writeError(response, 400, "缺少职位ID参数");
                return;
            }
            
            int jobId = Integer.parseInt(jobIdStr);
            boolean success = jobDAO.delete(jobId);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", success);
            result.put("message", success ? "删除成功" : "删除失败");
            
            response.getWriter().write(objectMapper.writeValueAsString(result));
            
        } catch (SQLException e) {
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("success", false);
            errorResult.put("message", "删除失败: " + e.getMessage());
            response.getWriter().write(objectMapper.writeValueAsString(errorResult));
        } catch (NumberFormatException e) {
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("success", false);
            errorResult.put("message", "职位ID格式错误");
            response.getWriter().write(objectMapper.writeValueAsString(errorResult));
        }
    }
} 