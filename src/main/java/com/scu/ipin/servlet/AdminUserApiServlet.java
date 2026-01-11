package com.scu.ipin.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.scu.ipin.dao.impl.UserDAOImpl;
import com.scu.ipin.bean.User;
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

@WebServlet("/AdminUserApiServlet")
public class AdminUserApiServlet extends HttpServlet {
    private ObjectMapper objectMapper;

    @Override
    public void init() throws ServletException {
        objectMapper = new ObjectMapper();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        UserDAOImpl userDAO = null;
        try {
            userDAO = new UserDAOImpl();
            String checkName = request.getParameter("checkName");
            String excludeIdStr = request.getParameter("excludeId");
            if (checkName != null) {
                // 用户名查重
                boolean exists = false;
                List<com.scu.ipin.bean.User> users = userDAO.findByName(checkName);
                if (users != null && !users.isEmpty()) {
                    if (excludeIdStr != null) {
                        int excludeId = Integer.parseInt(excludeIdStr);
                        exists = users.stream().anyMatch(u -> u.getUserId() != excludeId);
                    } else {
                        exists = true;
                    }
                }
                Map<String, Object> result = new HashMap<>();
                result.put("exists", exists);
                response.getWriter().write(new ObjectMapper().writeValueAsString(result));
                return;
            }
            
            // 获取分页参数
            String pageStr = request.getParameter("page");
            String pageSizeStr = request.getParameter("pageSize");
            String searchTerm = request.getParameter("search");
            
            int page = pageStr != null ? Integer.parseInt(pageStr) : 1;
            int pageSize = pageSizeStr != null ? Integer.parseInt(pageSizeStr) : 5;
            int offset = (page - 1) * pageSize;
            
            List<User> users;
            int total;
            
            if (searchTerm != null && !searchTerm.trim().isEmpty()) {
                // 搜索功能 - 这里简化处理，实际可以根据需要扩展搜索条件
                users = userDAO.findAll(); // 获取所有用户然后在内存中过滤
                users = users.stream()
                    .filter(user -> user.getName().toLowerCase().contains(searchTerm.toLowerCase()) ||
                                   user.getEmail().toLowerCase().contains(searchTerm.toLowerCase()) ||
                                   (user.getRealname() != null && user.getRealname().toLowerCase().contains(searchTerm.toLowerCase())))
                    .collect(java.util.stream.Collectors.toList());
                total = users.size();
                // 手动分页
                int endIndex = Math.min(offset + pageSize, users.size());
                users = users.subList(offset, endIndex);
            } else {
                // 正常分页查询
                users = userDAO.findByPage(offset, pageSize);
                total = userDAO.count();
            }
            
            // 构建响应数据
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", users);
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
        } finally {
            if (userDAO != null) {
                userDAO.closeConnection();
            }
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        
        UserDAOImpl userDAO = null;
        try {
            userDAO = new UserDAOImpl();
            
            String userIdStr = request.getParameter("userId");
            if (userIdStr == null) {
                JsonResponseUtil.writeError(response, 400, "缺少用户ID参数");
                return;
            }
            
            int userId = Integer.parseInt(userIdStr);
            boolean success = userDAO.delete(userId);
            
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
            errorResult.put("message", "用户ID格式错误");
            response.getWriter().write(objectMapper.writeValueAsString(errorResult));
        } finally {
            if (userDAO != null) {
                userDAO.closeConnection();
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
    response.setContentType("application/json;charset=UTF-8");
    response.setCharacterEncoding("UTF-8");
    UserDAOImpl userDAO = null;
    try {
        userDAO = new UserDAOImpl();
        // 读取请求体JSON
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = request.getReader().readLine()) != null) {
            sb.append(line);
        }
        ObjectMapper mapper = new ObjectMapper();
        Map<String, Object> data = mapper.readValue(sb.toString(), Map.class);
        // 校验必填字段
        String name = (String) data.get("name");
        String email = (String) data.get("email");
        String password = (String) data.get("password");
        String realname = (String) data.get("realname");
        String role = (String) data.get("role");
        String state = (String) data.get("state");
        if (name == null || name.isEmpty() || email == null || email.isEmpty() || password == null || password.isEmpty() || role == null || role.isEmpty() || state == null || state.isEmpty()) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "用户名、邮箱、密码、角色、状态为必填项");
            response.getWriter().write(mapper.writeValueAsString(error));
            return;
        }
        com.scu.ipin.bean.User user = new com.scu.ipin.bean.User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(password);
        user.setRealname(realname);
        user.setRole(role);
        user.setState(state);
        int result = userDAO.insert(user);
        Map<String, Object> resp = new HashMap<>();
        if (result > 0) {
            // 新增：如果是企业用户且有company字段，插入企业表
            if ("企业用户".equals(role) && data.containsKey("company")) {
                try {
                    Map<String, Object> companyData = (Map<String, Object>) data.get("company");
                    com.scu.ipin.bean.Company company = new com.scu.ipin.bean.Company();
                    company.setUserId(result); // 关联新用户
                    company.setName((String) companyData.get("name"));
                    company.setArea((String) companyData.get("area"));
                    company.setSize((String) companyData.get("size"));
                    company.setType((String) companyData.get("type"));
                    company.setBrief((String) companyData.get("brief"));
                    company.setCompanyImg("");
                    company.setViewCount(0);
                    com.scu.ipin.dao.impl.CompanyDAOImpl companyDAO = new com.scu.ipin.dao.impl.CompanyDAOImpl();
                    companyDAO.insert(company); // 企业id自增
                } catch (Exception ex) {
                    // 企业插入异常不影响用户添加，但可记录日志
                    ex.printStackTrace();
                }
            }
            resp.put("success", true);
            resp.put("userId", result);
        } else {
            resp.put("success", false);
            resp.put("message", "添加失败");
        }
        response.getWriter().write(mapper.writeValueAsString(resp));
    } catch (Exception e) {
        Map<String, Object> error = new HashMap<>();
        error.put("success", false);
        error.put("message", "系统错误: " + e.getMessage());
        response.getWriter().write(new ObjectMapper().writeValueAsString(error));
    } finally {
        if (userDAO != null) userDAO.closeConnection();
    }
}
} 