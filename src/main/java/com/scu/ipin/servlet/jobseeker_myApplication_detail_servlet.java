package com.scu.ipin.servlet;

import com.scu.ipin.bean.Company;
import com.scu.ipin.bean.Job;
import com.scu.ipin.bean.JobApply;
import com.scu.ipin.dao.impl.CompanyDAOImpl;
import com.scu.ipin.dao.impl.JobApplyDAOImpl;
import com.scu.ipin.dao.impl.JobDAOImpl;
import com.scu.ipin.util.DBUtils;
import com.scu.ipin.util.JsonResponseUtil;

import javax.servlet.http.HttpServlet;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/jobseeker_myApplication_detail_servlet")
public class jobseeker_myApplication_detail_servlet extends HttpServlet {

    private JobApplyDAOImpl jobApplyDAO;
    private JobDAOImpl jobDAO;
    private CompanyDAOImpl companyDAO;
    private Connection connection;

    @Override
    public void init() throws ServletException {
        super.init();
        jobApplyDAO = new JobApplyDAOImpl();
        jobDAO = new JobDAOImpl();
        companyDAO = new CompanyDAOImpl();
    }


    //处理doget
    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        //设置编码格式和返回数据的格式
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        // 1. 获取请求参数
        String action = request.getParameter("action");
        String applyIdStr = request.getParameter("applyId");

        // 2. 参数验证
        if (action == null || !action.equals("detail") || applyIdStr == null) {
            JsonResponseUtil.writeError(response, 400, "请求参数不完整，需要action和applyId参数");
            return;
        }

        //进行查询
        int applyId = Integer.parseInt(applyIdStr);
        try {
            //查询申请的信息
            JobApply jobApply = jobApplyDAO.findById(applyId);
            if(jobApply == null)
            {
                JsonResponseUtil.writeError(response, 400, "申请不存在");
                return;
            }

            //查询相关的职位信息
            Job job = jobDAO.findById(jobApply.getJobId());
            if(job == null) {
                JsonResponseUtil.writeError(response, 400, "职位不存在");
                return;
            }

            //再查相关联的公司名字
            String companyName = companyDAO.findById(job.getCompanyId()).getName();
            if(companyName == null) {
                JsonResponseUtil.writeError(response, 400, "公司不存在");
                return;
            }

            //剩余招聘人数
            int remainingHiringNum = job.getHiringNum() ;

            //封装后端的数据。便于发给后端
            Map<String, Object> responseData = new HashMap<>();
            //职位信息
            responseData.put("applyId", jobApply.getApplyId());
            responseData.put("jobId", jobApply.getJobId());
            responseData.put("jobName", job.getName());
            responseData.put("companyName",companyName );
            responseData.put("salary", job.getSalary());
            responseData.put("location", job.getLocation());
            responseData.put("remainingQuota",remainingHiringNum);
            responseData.put("deadline", job.getDeadline() != null ?
                    job.getDeadline().toString() : null);  // 使用标准的yyyy-MM-dd格式
            responseData.put("applyDate",jobApply.getApplyDate());
            responseData.put("jobDescription",job.getDescription());
            responseData.put("applyState",jobApply.getApplyState());
            responseData.put("applyStateText",getStateText(jobApply.getApplyState()));
            responseData.put("processTime",jobApply.getHandleDate());
            responseData.put("processRemark",jobApply.getComment());

            //传输给前端
            JsonResponseUtil.writeSuccess(response, responseData);

        } catch (Exception e) {
            e.printStackTrace();
            JsonResponseUtil.writeError(response, 500, "服务器内部错误");
        }
    }

    private String getStateText(int state) {
        switch (state) {
            case 0: return "待处理";
            case 1: return "已通过";
            case 2: return "已拒绝";
            case 3: return "已撤销";
            default: return "未知状态";
        }
    }
}
