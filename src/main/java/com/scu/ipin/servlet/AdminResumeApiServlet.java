package com.scu.ipin.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.scu.ipin.dao.impl.ResumeBasicDAOImpl;
import com.scu.ipin.bean.ResumeBasic;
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

@WebServlet("/AdminResumeApiServlet")
public class AdminResumeApiServlet extends HttpServlet {
    private ResumeBasicDAOImpl resumeDAO;
    private ObjectMapper objectMapper;

    @Override
    public void init() throws ServletException {
        resumeDAO = new ResumeBasicDAOImpl();
        objectMapper = new ObjectMapper();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        
        try {
            // 新增：支持通过resumeId参数查询单个简历详情
            String resumeIdStr = request.getParameter("resumeId");
            if (resumeIdStr != null) {
                int resumeId = Integer.parseInt(resumeIdStr);
                ResumeBasic resume = resumeDAO.findById(resumeId);
                Map<String, Object> result = new HashMap<>();
                if (resume != null) {
                    result.put("success", true);
                    result.put("data", resume);
                } else {
                    result.put("success", false);
                    result.put("message", "未找到该简历");
                }
                response.getWriter().write(objectMapper.writeValueAsString(result));
                return;
            }
            // 获取分页参数
            String pageStr = request.getParameter("page");
            String pageSizeStr = request.getParameter("pageSize");
            String searchTerm = request.getParameter("search");
            
            int page = pageStr != null ? Integer.parseInt(pageStr) : 1;
            int pageSize = pageSizeStr != null ? Integer.parseInt(pageSizeStr) : 5;
            int offset = (page - 1) * pageSize;
            
            List<ResumeBasic> resumes;
            int total;
            
            if (searchTerm != null && !searchTerm.trim().isEmpty()) {
                // 搜索功能
                resumes = resumeDAO.findByNameOrIntentionLike(searchTerm);
                total = resumes.size();
                // 手动分页
                int endIndex = Math.min(offset + pageSize, resumes.size());
                resumes = resumes.subList(offset, endIndex);
            } else {
                // 正常分页查询
                resumes = resumeDAO.findByPage(offset, pageSize);
                total = resumeDAO.count();
            }
            
            // 构建响应数据
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", resumes);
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
            String resumeIdStr = request.getParameter("resumeId");
            if (resumeIdStr == null) {
                JsonResponseUtil.writeError(response, 400, "缺少简历ID参数");
                return;
            }
            
            int resumeId = Integer.parseInt(resumeIdStr);
            boolean success = resumeDAO.delete(resumeId);
            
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
            errorResult.put("message", "简历ID格式错误");
            response.getWriter().write(objectMapper.writeValueAsString(errorResult));
        }
    }
} 