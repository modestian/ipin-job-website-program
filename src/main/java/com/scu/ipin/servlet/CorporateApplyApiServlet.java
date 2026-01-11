package com.scu.ipin.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.scu.ipin.bean.JobApply;
import com.scu.ipin.bean.User;
import com.scu.ipin.bean.Company;
import com.scu.ipin.bean.Job;
import com.scu.ipin.bean.Applicant;
import com.scu.ipin.dao.JobApplyDAO;
import com.scu.ipin.dao.CompanyDAO;
import com.scu.ipin.dao.JobDAO;
import com.scu.ipin.dao.ApplicantDAO;
import com.scu.ipin.dao.impl.JobApplyDAOImpl;
import com.scu.ipin.dao.impl.CompanyDAOImpl;
import com.scu.ipin.dao.impl.JobDAOImpl;
import com.scu.ipin.dao.impl.ApplicantDAOImpl;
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

@WebServlet("/CorporateApplyApiServlet")
public class CorporateApplyApiServlet extends HttpServlet {
    private final JobApplyDAO jobApplyDAO = new JobApplyDAOImpl();
    private final CompanyDAO companyDAO = new CompanyDAOImpl();
    private final JobDAO jobDAO = new JobDAOImpl();
    private final ApplicantDAO applicantDAO = new ApplicantDAOImpl();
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

            // 检查是否是获取单个申请
            String applyIdStr = request.getParameter("applyId");
            if (applyIdStr != null && !applyIdStr.trim().isEmpty()) {
                // 获取单个申请详情
                try {
                    int applyId = Integer.parseInt(applyIdStr);
                    JobApply apply = jobApplyDAO.findById(applyId);
                    
                    if (apply != null) {
                        // 验证申请是否属于当前公司
                        Job job = jobDAO.findById(apply.getJobId());
                        if (job != null && job.getCompanyId() == companyId) {
                            Map<String, Object> applyData = new HashMap<>();
                            applyData.put("applyId", apply.getApplyId());
                            applyData.put("applicantId", apply.getApplicantId());
                            applyData.put("jobId", apply.getJobId());
                            applyData.put("resumeId", apply.getResumeId());
                            applyData.put("applyDate", apply.getApplyDate());
                            applyData.put("applyState", apply.getApplyState());
                            
                            // 获取职位信息
                            applyData.put("jobName", job.getName());
                            applyData.put("deadline", job.getDeadline()); // 新增：截止日期
                            
                            // 获取申请人信息
                            Applicant applicant = applicantDAO.findById(apply.getApplicantId());
                            applyData.put("applicantName", applicant != null ? applicant.getName() : "未知申请人");
                            
                            result.put("success", true);
                            result.put("data", applyData);
                        } else {
                            result.put("success", false);
                            result.put("message", "申请不存在或无权限访问");
                        }
                    } else {
                        result.put("success", false);
                        result.put("message", "申请不存在");
                    }
                } catch (NumberFormatException e) {
                    result.put("success", false);
                    result.put("message", "申请ID格式错误");
                }
            } else {
                // 获取申请列表（原有逻辑）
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
                
                List<JobApply> pageList;
                int total;
                int totalPages;

                if (search != null && !search.trim().isEmpty()) {
                    // 带搜索的分页查询
                    int offset = (page - 1) * pageSize;
                    pageList = jobApplyDAO.findByCompanyIdAndSearch(companyId, search.trim(), offset, pageSize);
                    total = jobApplyDAO.countByCompanyIdAndSearch(companyId, search.trim());
                } else {
                    // 普通分页查询
                    int offset = (page - 1) * pageSize;
                    pageList = jobApplyDAO.findByCompanyIdWithPagination(companyId, offset, pageSize);
                    total = jobApplyDAO.countByCompanyId(companyId);
                }

                totalPages = (int) Math.ceil((double) total / pageSize);

                // 构造前端需要的字段格式
                List<Map<String, Object>> pageListForFront = new java.util.ArrayList<>();
                for (JobApply apply : pageList) {
                    Map<String, Object> map = new HashMap<>();
                    map.put("applyId", apply.getApplyId());
                    map.put("applicantId", apply.getApplicantId());
                    map.put("jobId", apply.getJobId());
                    map.put("resumeId", apply.getResumeId());
                    map.put("applyDate", apply.getApplyDate());
                    map.put("applyState", apply.getApplyState());
                    
                    // 获取职位信息
                    Job job = jobDAO.findById(apply.getJobId());
                    map.put("jobName", job != null ? job.getName() : "未知职位");
                    map.put("deadline", job != null ? job.getDeadline() : null); // 新增：截止日期
                    
                    // 获取申请人信息
                    Applicant applicant = applicantDAO.findById(apply.getApplicantId());
                    map.put("applicantName", applicant != null ? applicant.getName() : "未知申请人");
                    
                    pageListForFront.add(map);
                }

                result.put("success", true);
                result.put("data", pageListForFront);
                result.put("total", total);
                result.put("totalPages", totalPages);
                result.put("page", page);
            }

        } catch (Exception e) {
            JsonResponseUtil.writeError(response, 500, "查询失败: " + e.getMessage());
            return;
        }

        // 直接输出JSON，保持与前端期望的格式一致
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(JsonUtil.toJsonQuietly(result));
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        Map<String, Object> result = new HashMap<>();

        try {
            String applyIdStr = request.getParameter("applyId");
            String action = request.getParameter("action");
            
            if (applyIdStr == null || applyIdStr.trim().isEmpty()) {
                JsonResponseUtil.writeError(response, 400, "申请ID不能为空");
                return;
            }

            if (action == null || action.trim().isEmpty()) {
                JsonResponseUtil.writeError(response, 400, "操作类型不能为空");
                return;
            }

            int applyId = Integer.parseInt(applyIdStr);
            
            // 验证当前用户是否有权限操作此申请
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

            // 验证申请是否属于当前公司
            JobApply apply = jobApplyDAO.findById(applyId);
            if (apply == null) {
                JsonResponseUtil.writeError(response, 404, "申请不存在");
                return;
            }

            Job job = jobDAO.findById(apply.getJobId());
            if (job == null || job.getCompanyId() != company.getCompanyId()) {
                JsonResponseUtil.writeError(response, 403, "无权操作此申请");
                return;
            }

            // 执行审批操作
            boolean success = false;
            String message = "";
            
            if ("approve".equals(action)) {
                System.out.println("开始审批通过操作，申请ID: " + applyId);
                System.out.println("当前申请状态: " + apply.getApplyState());
                apply.setApplyState(1); // 通过
                System.out.println("设置新状态为: " + apply.getApplyState());
                success = jobApplyDAO.update(apply);
                System.out.println("数据库更新结果: " + success);
                message = success ? "审批通过成功" : "审批通过失败";
            } else if ("reject".equals(action)) {
                System.out.println("开始拒绝操作，申请ID: " + applyId);
                System.out.println("当前申请状态: " + apply.getApplyState());
                apply.setApplyState(2); // 拒绝
                System.out.println("设置新状态为: " + apply.getApplyState());
                success = jobApplyDAO.update(apply);
                System.out.println("数据库更新结果: " + success);
                message = success ? "拒绝申请成功" : "拒绝申请失败";
            } else if ("reset".equals(action)) {
                System.out.println("开始重置操作，申请ID: " + applyId);
                System.out.println("当前申请状态: " + apply.getApplyState());
                apply.setApplyState(0); // 重置为待处理
                System.out.println("设置新状态为: " + apply.getApplyState());
                success = jobApplyDAO.update(apply);
                System.out.println("数据库更新结果: " + success);
                message = success ? "重置申请状态成功" : "重置申请状态失败";
            } else if ("batchApprove".equals(action)) {
                // 批量通过
                String applyIdsStr = request.getParameter("applyIds");
                if (applyIdsStr == null || applyIdsStr.trim().isEmpty()) {
                    JsonResponseUtil.writeError(response, 400, "申请ID列表不能为空");
                    return;
                }
                
                String[] applyIdArray = applyIdsStr.split(",");
                int successCount = 0;
                int totalCount = applyIdArray.length;
                
                for (String idStr : applyIdArray) {
                    try {
                        int batchApplyId = Integer.parseInt(idStr.trim());
                        JobApply batchApply = jobApplyDAO.findById(batchApplyId);
                        
                        if (batchApply != null) {
                            Job batchJob = jobDAO.findById(batchApply.getJobId());
                            if (batchJob != null && batchJob.getCompanyId() == company.getCompanyId()) {
                                batchApply.setApplyState(1); // 通过
                                if (jobApplyDAO.update(batchApply)) {
                                    successCount++;
                                }
                            }
                        }
                    } catch (NumberFormatException e) {
                        // 跳过无效的ID
                        continue;
                    }
                }
                
                success = successCount > 0;
                message = success ? 
                    String.format("批量通过成功，成功处理 %d/%d 个申请", successCount, totalCount) :
                    "批量通过失败，没有成功处理任何申请";
                    
            } else if ("batchReject".equals(action)) {
                // 批量拒绝
                String applyIdsStr = request.getParameter("applyIds");
                if (applyIdsStr == null || applyIdsStr.trim().isEmpty()) {
                    JsonResponseUtil.writeError(response, 400, "申请ID列表不能为空");
                    return;
                }
                
                String[] applyIdArray = applyIdsStr.split(",");
                int successCount = 0;
                int totalCount = applyIdArray.length;
                
                for (String idStr : applyIdArray) {
                    try {
                        int batchApplyId = Integer.parseInt(idStr.trim());
                        JobApply batchApply = jobApplyDAO.findById(batchApplyId);
                        
                        if (batchApply != null) {
                            Job batchJob = jobDAO.findById(batchApply.getJobId());
                            if (batchJob != null && batchJob.getCompanyId() == company.getCompanyId()) {
                                batchApply.setApplyState(2); // 拒绝
                                if (jobApplyDAO.update(batchApply)) {
                                    successCount++;
                                }
                            }
                        }
                    } catch (NumberFormatException e) {
                        // 跳过无效的ID
                        continue;
                    }
                }
                
                success = successCount > 0;
                message = success ? 
                    String.format("批量拒绝成功，成功处理 %d/%d 个申请", successCount, totalCount) :
                    "批量拒绝失败，没有成功处理任何申请";
            } else {
                JsonResponseUtil.writeError(response, 400, "无效的操作类型");
                return;
            }

            result.put("success", success);
            result.put("message", message);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(JsonUtil.toJsonQuietly(result));

        } catch (NumberFormatException e) {
            JsonResponseUtil.writeError(response, 400, "申请ID格式错误");
        } catch (Exception e) {
            JsonResponseUtil.writeError(response, 500, "操作失败: " + e.getMessage());
        }
    }
} 