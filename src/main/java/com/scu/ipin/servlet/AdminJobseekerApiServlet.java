package com.scu.ipin.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.scu.ipin.bean.Applicant;
import com.scu.ipin.bean.ApplicantProfile;
import com.scu.ipin.dao.impl.ApplicantDAOImpl;
import com.scu.ipin.dao.impl.ApplicantProfileDAOImpl;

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
import java.util.stream.Collectors;

@WebServlet("/AdminJobseekerApiServlet")
public class AdminJobseekerApiServlet extends HttpServlet {
    private ObjectMapper objectMapper;

    @Override
    public void init() throws ServletException {
        objectMapper = new ObjectMapper();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        ApplicantDAOImpl dao = null;
        try {
            dao = new ApplicantDAOImpl();
            String checkName = request.getParameter("checkName");
            if (checkName != null) {
                // 用户名查重
                boolean exists = false;
                List<Applicant> users = dao.findByName(checkName);
                if (users != null && !users.isEmpty()) exists = true;
                Map<String, Object> result = new HashMap<String, Object>();
                result.put("exists", exists);
                response.getWriter().write(objectMapper.writeValueAsString(result));
                return;
            }
            String applicantIdStr = request.getParameter("applicantId");
            if (applicantIdStr != null) {
                // 详情
                int applicantId = Integer.parseInt(applicantIdStr);
                Applicant applicant = dao.findById(applicantId);
                Map<String, Object> result = new HashMap<String, Object>();
                if (applicant != null) {
                    result.put("success", true);
                    result.put("data", applicant);
                    // 加载profile
                    ApplicantProfileDAOImpl profileDAO = new ApplicantProfileDAOImpl(dao.getConnection());
                    ApplicantProfile profile = profileDAO.findByApplicantId(applicantId);
                    if (profile != null) {
                        result.put("profile", profile);
                    }
                } else {
                    result.put("success", false);
                    result.put("message", "未找到求职者信息");
                }
                response.getWriter().write(objectMapper.writeValueAsString(result));
                return;
            }
            // 分页查询
            String pageStr = request.getParameter("page");
            String pageSizeStr = request.getParameter("pageSize");
            String searchTerm = request.getParameter("search");
            int page = pageStr != null ? Integer.parseInt(pageStr) : 1;
            int pageSize = pageSizeStr != null ? Integer.parseInt(pageSizeStr) : 5;
            int offset = (page - 1) * pageSize;
            List<Applicant> list;
            int total;
            if (searchTerm != null && !searchTerm.trim().isEmpty()) {
                list = dao.findAll();
                list = list.stream().filter(a -> a.getName().toLowerCase().contains(searchTerm.toLowerCase()) ||
                        a.getEmail().toLowerCase().contains(searchTerm.toLowerCase()) ||
                        (a.getRealname() != null && a.getRealname().toLowerCase().contains(searchTerm.toLowerCase())))
                        .collect(Collectors.toList());
                total = list.size();
                int endIndex = Math.min(offset + pageSize, list.size());
                list = list.subList(offset, endIndex);
            } else {
                list = dao.findByPage(offset, pageSize);
                total = dao.count();
            }
            // 新增：为每个Applicant附加profile
            com.scu.ipin.dao.impl.ApplicantProfileDAOImpl profileDAO = new com.scu.ipin.dao.impl.ApplicantProfileDAOImpl(dao.getConnection());
            List<Map<String, Object>> dataList = new java.util.ArrayList<>();
            for (Applicant applicant : list) {
                Map<String, Object> map = objectMapper.convertValue(applicant, Map.class);
                ApplicantProfile profile = profileDAO.findByApplicantId(applicant.getApplicantId());
                map.put("profile", profile);
                dataList.add(map);
            }
            Map<String, Object> result = new HashMap<String, Object>();
            result.put("success", true);
            result.put("data", dataList);
            result.put("total", total);
            result.put("page", page);
            result.put("pageSize", pageSize);
            result.put("totalPages", (int) Math.ceil((double) total / pageSize));
            response.getWriter().write(objectMapper.writeValueAsString(result));
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<String, Object>();
            error.put("success", false);
            error.put("message", "系统错误: " + e.getMessage());
            response.getWriter().write(objectMapper.writeValueAsString(error));
        } finally {
            if (dao != null) dao.closeConnection();
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        ApplicantDAOImpl dao = null;
        try {
            dao = new ApplicantDAOImpl();
            String applicantIdStr = request.getParameter("applicantId");
            Map<String, Object> result = new HashMap<String, Object>();
            if (applicantIdStr == null) {
                result.put("success", false);
                result.put("message", "缺少ID参数");
                response.getWriter().write(objectMapper.writeValueAsString(result));
                return;
            }
            int applicantId = Integer.parseInt(applicantIdStr);
            boolean success = dao.delete(applicantId);
            result.put("success", success);
            result.put("message", success ? "删除成功" : "删除失败");
            response.getWriter().write(objectMapper.writeValueAsString(result));
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<String, Object>();
            error.put("success", false);
            error.put("message", "系统错误: " + e.getMessage());
            response.getWriter().write(objectMapper.writeValueAsString(error));
        } finally {
            if (dao != null) dao.closeConnection();
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        ApplicantDAOImpl dao = null;
        try {
            dao = new ApplicantDAOImpl();
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = request.getReader().readLine()) != null) {
                sb.append(line);
            }
            Map<String, Object> data = objectMapper.readValue(sb.toString(), Map.class);
            String name = (String) data.get("name");
            String email = (String) data.get("email");
            String password = (String) data.get("password");
            String realname = (String) data.get("realname");
            String state = (String) data.get("state");
            Map<String, Object> result = new HashMap<String, Object>();
            if (name == null || name.isEmpty() || email == null || email.isEmpty() || password == null || password.isEmpty() || state == null || state.isEmpty()) {
                result.put("success", false);
                result.put("message", "用户名、邮箱、密码、状态为必填项");
                response.getWriter().write(objectMapper.writeValueAsString(result));
                return;
            }
            // 查重
            List<Applicant> users = dao.findByName(name);
            if (users != null && !users.isEmpty()) {
                result.put("success", false);
                result.put("message", "用户名已存在，请重新输入");
                response.getWriter().write(objectMapper.writeValueAsString(result));
                return;
            }
            Applicant applicant = new Applicant();
            applicant.setName(name);
            applicant.setEmail(email);
            applicant.setPassword(password);
            applicant.setRealname(realname);
            applicant.setState(state);
            int insertResult = dao.insert(applicant);
            if (insertResult > 0) {
                // 插入profile
                if (data.containsKey("profile")) {
                    Map<String, Object> p = (Map<String, Object>) data.get("profile");
                    ApplicantProfileDAOImpl profileDAO = new ApplicantProfileDAOImpl(dao.getConnection());
                    ApplicantProfile profile = new ApplicantProfile();
                    profile.setApplicantId(insertResult);
                    profile.setIntendedPosition((String)p.get("intendedPosition"));
                    profile.setExpectedSalary((String)p.get("expectedSalary"));
                    profile.setPreferredCity((String)p.get("preferredCity"));
                    profile.setEmploymentType((String)p.get("employmentType"));
                    profile.setAvailability((String)p.get("availability"));
                    profile.setSelfIntro((String)p.get("selfIntro"));
                    profile.setAvatar((String)p.get("avatar"));
                    profileDAO.insert(profile);
                }
                result.put("success", true);
                result.put("applicantId", insertResult);
            } else {
                result.put("success", false);
                result.put("message", "添加失败");
            }
            response.getWriter().write(objectMapper.writeValueAsString(result));
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<String, Object>();
            error.put("success", false);
            error.put("message", "系统错误: " + e.getMessage());
            response.getWriter().write(objectMapper.writeValueAsString(error));
        } finally {
            if (dao != null) dao.closeConnection();
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        ApplicantDAOImpl dao = null;
        try {
            dao = new ApplicantDAOImpl();
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = request.getReader().readLine()) != null) {
                sb.append(line);
            }
            Map<String, Object> data = objectMapper.readValue(sb.toString(), Map.class);
            Integer applicantId = (Integer) (data.get("applicantId") instanceof Integer ? data.get("applicantId") : Integer.parseInt(data.get("applicantId").toString()));
            Applicant applicant = dao.findById(applicantId);
            Map<String, Object> result = new HashMap<String, Object>();
            if (applicant == null) {
                result.put("success", false);
                result.put("message", "未找到求职者");
                response.getWriter().write(objectMapper.writeValueAsString(result));
                return;
            }
            if (data.containsKey("name")) applicant.setName((String)data.get("name"));
            if (data.containsKey("email")) applicant.setEmail((String)data.get("email"));
            if (data.containsKey("realname")) applicant.setRealname((String)data.get("realname"));
            if (data.containsKey("state")) applicant.setState((String)data.get("state"));
            if (data.containsKey("password")) applicant.setPassword((String)data.get("password"));
            dao.update(applicant);
            // 更新profile
            if (data.containsKey("profile")) {
                Map<String, Object> p = (Map<String, Object>) data.get("profile");
                ApplicantProfileDAOImpl profileDAO = new ApplicantProfileDAOImpl(dao.getConnection());
                ApplicantProfile profile = profileDAO.findByApplicantId(applicantId);
                if (profile == null) {
                    profile = new ApplicantProfile();
                    profile.setApplicantId(applicantId);
                }
                if (p.containsKey("intendedPosition")) profile.setIntendedPosition((String)p.get("intendedPosition"));
                if (p.containsKey("expectedSalary")) profile.setExpectedSalary((String)p.get("expectedSalary"));
                if (p.containsKey("preferredCity")) profile.setPreferredCity((String)p.get("preferredCity"));
                if (p.containsKey("employmentType")) profile.setEmploymentType((String)p.get("employmentType"));
                if (p.containsKey("availability")) profile.setAvailability((String)p.get("availability"));
                if (p.containsKey("selfIntro")) profile.setSelfIntro((String)p.get("selfIntro"));
                if (p.containsKey("avatar")) profile.setAvatar((String)p.get("avatar"));
                if (profile.getProfileId() == null) {
                    profileDAO.insert(profile);
                } else {
                    profileDAO.update(profile);
                }
            }
            result.put("success", true);
            response.getWriter().write(objectMapper.writeValueAsString(result));
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<String, Object>();
            error.put("success", false);
            error.put("message", "系统错误: " + e.getMessage());
            response.getWriter().write(objectMapper.writeValueAsString(error));
        } finally {
            if (dao != null) dao.closeConnection();
        }
    }
} 