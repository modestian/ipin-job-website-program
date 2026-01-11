package com.scu.ipin.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.scu.ipin.dao.impl.UserDAOImpl;
import com.scu.ipin.bean.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/AdminUserDetailApiServlet")
public class AdminUserDetailApiServlet extends HttpServlet {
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
            
            String userIdStr = request.getParameter("userId");
            if (userIdStr == null) {
                Map<String, Object> errorResult = new HashMap<>();
                errorResult.put("success", false);
                errorResult.put("message", "缺少用户ID参数");
                response.getWriter().write(objectMapper.writeValueAsString(errorResult));
                return;
            }
            
            int userId = Integer.parseInt(userIdStr);
            User user = userDAO.findById(userId);
            
            if (user == null) {
                Map<String, Object> errorResult = new HashMap<>();
                errorResult.put("success", false);
                errorResult.put("message", "用户不存在");
                response.getWriter().write(objectMapper.writeValueAsString(errorResult));
                return;
            }
            
            // 构建响应数据
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", user);
            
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
            errorResult.put("message", "用户ID格式错误");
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
    protected void doPut(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        
        UserDAOImpl userDAO = null;
        try {
            userDAO = new UserDAOImpl();
            
            // 读取请求体中的JSON数据
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = request.getReader().readLine()) != null) {
                sb.append(line);
            }
            
            Map<String, Object> requestData = objectMapper.readValue(sb.toString(), Map.class);
            
            String userIdStr = (String) requestData.get("userId");
            if (userIdStr == null) {
                Map<String, Object> errorResult = new HashMap<>();
                errorResult.put("success", false);
                errorResult.put("message", "缺少用户ID参数");
                response.getWriter().write(objectMapper.writeValueAsString(errorResult));
                return;
            }
            
            int userId = Integer.parseInt(userIdStr);
            User user = userDAO.findById(userId);
            
            if (user == null) {
                Map<String, Object> errorResult = new HashMap<>();
                errorResult.put("success", false);
                errorResult.put("message", "用户不存在");
                response.getWriter().write(objectMapper.writeValueAsString(errorResult));
                return;
            }
            
            // 检查用户名是否被其他用户占用
            if (requestData.containsKey("name")) {
                String newName = (String) requestData.get("name");
                if (newName != null && !newName.equals(user.getName())) {
                    // 查重
                    java.util.List<User> sameNameUsers = userDAO.findByName(newName);
                    boolean nameExists = sameNameUsers.stream().anyMatch(u -> u.getUserId() != user.getUserId());
                    if (nameExists) {
                        Map<String, Object> errorResult = new HashMap<>();
                        errorResult.put("success", false);
                        errorResult.put("message", "用户名已存在，请重新输入");
                        response.getWriter().write(objectMapper.writeValueAsString(errorResult));
                        return;
                    }
                    user.setName(newName);
                }
            }
            // 更新用户信息
            if (requestData.containsKey("realname")) {
                user.setRealname((String) requestData.get("realname"));
            }
            if (requestData.containsKey("email")) {
                user.setEmail((String) requestData.get("email"));
            }
            if (requestData.containsKey("role")) {
                user.setRole((String) requestData.get("role"));
            }
            if (requestData.containsKey("state")) {
                user.setState((String) requestData.get("state"));
            }
            if (requestData.containsKey("password")) {
                String pwd = (String) requestData.get("password");
                if (pwd != null && !pwd.isEmpty()) {
                    user.setPassword(pwd);
                }
            }
            
            boolean success = userDAO.update(user);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", success);
            result.put("message", success ? "更新成功" : "更新失败");
            if (success) {
                result.put("data", user);
            }
            
            response.getWriter().write(objectMapper.writeValueAsString(result));
            
        } catch (SQLException e) {
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("success", false);
            errorResult.put("message", "数据库更新失败: " + e.getMessage());
            response.getWriter().write(objectMapper.writeValueAsString(errorResult));
        } catch (NumberFormatException e) {
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("success", false);
            errorResult.put("message", "用户ID格式错误");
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
} 