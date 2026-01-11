package com.scu.ipin.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.scu.ipin.bean.Job;
import com.scu.ipin.dao.impl.JobDAOImpl;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;

@WebServlet("/JobApiServlet")
public class JobApiServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        Map<String, Object> result = new HashMap<>();
        try {
            int page = 1;
            int pageSize = 5;
            String search = request.getParameter("search");
            try {
                page = Integer.parseInt(request.getParameter("page"));
            } catch (Exception ignored) {}
            try {
                pageSize = Integer.parseInt(request.getParameter("pageSize"));
            } catch (Exception ignored) {}

            JobDAOImpl jobDAO = new JobDAOImpl();
            List<Job> allJobs;
            if (search != null && !search.trim().isEmpty()) {
                allJobs = jobDAO.findByName(search.trim());
            } else {
                allJobs = jobDAO.findAll();
            }
            int total = allJobs.size();
            int totalPages = (int) Math.ceil((double) total / pageSize);
            int fromIndex = Math.max(0, (page - 1) * pageSize);
            int toIndex = Math.min(fromIndex + pageSize, total);
            List<Job> pageList = fromIndex < toIndex ? allJobs.subList(fromIndex, toIndex) : new ArrayList<>();

            result.put("success", true);
            result.put("data", pageList);
            result.put("total", total);
            result.put("totalPages", totalPages);
            result.put("page", page);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }
        ObjectMapper mapper = new ObjectMapper();
        response.getWriter().write(mapper.writeValueAsString(result));
    }
} 