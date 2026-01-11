package com.scu.ipin.servlet;

import com.scu.ipin.bean.Job;
import com.scu.ipin.dao.impl.JobDAOImpl;
import com.scu.ipin.util.DBUtils;
import com.scu.ipin.util.JsonResponseUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/admin_position_info_detail_servlet")
public class admin_position_info_detail_servlet extends HttpServlet {

    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");

    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");

        try {
            switch (action) {
                case "getAllJobs":
                    handleGetAllJobs(request, response);
                    break;
                case "getJobDetail":
                    handleGetJobDetail(request, response);
                    break;
                default:
                    JsonResponseUtil.writeError(response, 400, "无效的操作类型");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JsonResponseUtil.writeError(response, 500, "数据库操作失败: " + e.getMessage());
        }
    }

    private void handleGetJobDetail(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        String jobId = request.getParameter("jobId");
        if (jobId == null || jobId.isEmpty()) {
            JsonResponseUtil.writeError(response, 400, "职位ID不能为空");
            return;
        }
        try {
            int jobIdInt = Integer.parseInt(jobId);
            JobDAOImpl jobDAO = new JobDAOImpl();
            Job job = jobDAO.findById(jobIdInt);
            if (job == null) {
                JsonResponseUtil.writeError(response, 404, "职位不存在");
            } else {
                Map<String, Object> jobData = new HashMap<>();
                jobData.put("jobId", job.getJobId());
                jobData.put("companyId", job.getCompanyId());
                jobData.put("name", job.getName());
                jobData.put("hiringNum", job.getHiringNum());
                jobData.put("salary", job.getSalary());
                jobData.put("location", job.getLocation());
                jobData.put("deadline", job.getDeadline() != null ?
                        DATE_FORMAT.format(job.getDeadline()) : null);
                jobData.put("state", job.getState());
                jobData.put("description", job.getDescription());
                jobData.put("type", job.getType());
                JsonResponseUtil.writeSuccess(response, jobData);
            }
        } catch (NumberFormatException e) {
            JsonResponseUtil.writeError(response, 400, "职位ID格式不正确");
        }
    }

    private void handleGetAllJobs(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        JobDAOImpl jobDAO = new JobDAOImpl();
        List<Job> jobs = jobDAO.findAll();
        JsonResponseUtil.writeSuccess(response, jobs);
    }

    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");

        try {
            switch (action) {
                case "updateJob":
                    handleUpdateJob(request, response);
                    break;
                case "updateJobState":
                    handleUpdateJobState(request, response);
                    break;
                case "addJob":
                    handleAddJob(request, response);
                    break;
                default:
                    JsonResponseUtil.writeError(response, 400, "无效的操作类型");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JsonResponseUtil.writeError(response, 500, "数据库操作失败: " + e.getMessage());
        }
    }

    private void handleAddJob(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        String name = request.getParameter("name");
        String companyIdStr = request.getParameter("companyId");
        String hiringNumStr = request.getParameter("hiringNum");
        String salary = request.getParameter("salary");
        String location = request.getParameter("location");
        String deadlineStr = request.getParameter("deadline");
        String state = request.getParameter("state");
        String description = request.getParameter("description");
        String type = request.getParameter("type");

        // 验证必填字段
        if (name == null || name.isEmpty() ||
                companyIdStr == null || companyIdStr.isEmpty() ||
                hiringNumStr == null || hiringNumStr.isEmpty()) {
            JsonResponseUtil.writeError(response, 400, "必填字段不能为空");
            return;
        }

        try {
            int companyId = Integer.parseInt(companyIdStr);
            int hiringNum = Integer.parseInt(hiringNumStr);
            Date deadline = deadlineStr != null && !deadlineStr.isEmpty() ?
                    DATE_FORMAT.parse(deadlineStr) : null;

            JobDAOImpl jobDAO = new JobDAOImpl();
            Job job = new Job();
            job.setCompanyId(companyId);
            job.setName(name);
            job.setHiringNum(hiringNum);
            job.setSalary(salary);
            job.setLocation(location);
            job.setDeadline(deadline);
            job.setState(state != null ? state : "开放");
            job.setDescription(description);
            job.setType(type);

            // 插入新职位
            int jobId = jobDAO.insert(job);

            if (jobId > 0) {
                Map<String, Object> result = new HashMap<>();
                result.put("jobId", jobId);
                JsonResponseUtil.writeSuccess(response, result);
            } else {
                JsonResponseUtil.writeError(response, 500, "职位添加失败");
            }
        } catch (NumberFormatException e) {
            JsonResponseUtil.writeError(response, 400, "参数格式不正确");
        } catch (ParseException e) {
            JsonResponseUtil.writeError(response, 400, "日期格式不正确，请使用yyyy-MM-dd格式");
        }
    }

    private void handleUpdateJob(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        String jobIdStr = request.getParameter("jobId");
        String name = request.getParameter("name");
        String companyIdStr = request.getParameter("companyId");
        String hiringNumStr = request.getParameter("hiringNum");
        String salary = request.getParameter("salary");
        String location = request.getParameter("location");
        String deadlineStr = request.getParameter("deadline");
        String state = request.getParameter("state");
        String description = request.getParameter("description");
        String type = request.getParameter("type");

        if (jobIdStr == null || jobIdStr.isEmpty()) {
            JsonResponseUtil.writeError(response, 400, "职位ID不能为空");
            return;
        }

        try {
            int jobId = Integer.parseInt(jobIdStr);
            int companyId = Integer.parseInt(companyIdStr);
            int hiringNum = Integer.parseInt(hiringNumStr);
            Date deadline = deadlineStr != null && !deadlineStr.isEmpty() ?
                    DATE_FORMAT.parse(deadlineStr) : null;

            JobDAOImpl jobDAO = new JobDAOImpl();
            Job job = new Job();
            job.setJobId(jobId);
            job.setCompanyId(companyId);
            job.setName(name);
            job.setHiringNum(hiringNum);
            job.setSalary(salary);
            job.setLocation(location);
            job.setDeadline(deadline);
            job.setState(state);
            job.setDescription(description);
            job.setType(type);

            boolean success = jobDAO.update(job);

            if (success) {
                JsonResponseUtil.writeSuccess(response, "职位更新成功");
            } else {
                JsonResponseUtil.writeError(response, 500, "职位更新失败");
            }
        } catch (NumberFormatException e) {
            JsonResponseUtil.writeError(response, 400, "参数格式不正确");
        } catch (ParseException e) {
            JsonResponseUtil.writeError(response, 400, "日期格式不正确，请使用yyyy-MM-dd格式");
        }
    }

    private void handleUpdateJobState(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        String jobIdStr = request.getParameter("jobId");
        String state = request.getParameter("state");

        if (jobIdStr == null || jobIdStr.isEmpty()) {
            JsonResponseUtil.writeError(response, 400, "职位ID不能为空");
            return;
        }

        try {
            int jobId = Integer.parseInt(jobIdStr);
            JobDAOImpl jobDAO = new JobDAOImpl();
            Job job = jobDAO.findById(jobId);

            if (job == null) {
                JsonResponseUtil.writeError(response, 404, "未找到指定的职位");
                return;
            }

            job.setState(state);
            boolean success = jobDAO.update(job);

            if (success) {
                JsonResponseUtil.writeSuccess(response, "职位状态更新成功");
            } else {
                JsonResponseUtil.writeError(response, 500, "职位状态更新失败");
            }
        } catch (NumberFormatException e) {
            JsonResponseUtil.writeError(response, 400, "职位ID格式不正确");
        }
    }

    @Override
    public void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");

        String jobIdStr = request.getParameter("jobId");

        if (jobIdStr == null || jobIdStr.isEmpty()) {
            JsonResponseUtil.writeError(response, 400, "职位ID不能为空");
            return;
        }

        try {
            int jobId = Integer.parseInt(jobIdStr);
            JobDAOImpl jobDAO = new JobDAOImpl();
            boolean success = jobDAO.delete(jobId);

            if (success) {
                JsonResponseUtil.writeSuccess(response, "职位删除成功");
            } else {
                JsonResponseUtil.writeError(response, 500, "职位删除失败");
            }
        } catch (NumberFormatException e) {
            JsonResponseUtil.writeError(response, 400, "职位ID格式不正确");
        } catch (SQLException e) {
            e.printStackTrace();
            JsonResponseUtil.writeError(response, 500, "数据库操作失败: " + e.getMessage());
        }
    }
}