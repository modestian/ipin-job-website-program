package com.scu.ipin.bean;

import java.sql.Timestamp;

public class JobApply {
    private int applyId;
    private int jobId;
    private int applicantId;
    private int resumeId;
    private Timestamp applyDate;
    private int applyState;  // 0=待处理, 1=通过, 2=拒绝
    private boolean isActive;
    private Timestamp handleDate;
    private String comment;

    public JobApply() {}

    public JobApply(int jobId, int applicantId, int resumeId, int applyState, boolean isActive, Timestamp handleDate, String comment) {
        this.jobId = jobId;
        this.applicantId = applicantId;
        this.resumeId = resumeId;
        this.applyState = applyState;
        this.isActive = isActive;
        this.handleDate = handleDate;
        this.comment = comment;
    }

    public int getApplyId() {
        return applyId;
    }

    public void setApplyId(int applyId) {
        this.applyId = applyId;
    }

    public int getJobId() {
        return jobId;
    }

    public void setJobId(int jobId) {
        this.jobId = jobId;
    }

    public int getApplicantId() {
        return applicantId;
    }

    public void setApplicantId(int applicantId) {
        this.applicantId = applicantId;
    }

    public int getResumeId() {
        return resumeId;
    }

    public void setResumeId(int resumeId) {
        this.resumeId = resumeId;
    }

    public Timestamp getApplyDate() {
        return applyDate;
    }

    public void setApplyDate(Timestamp applyDate) {
        this.applyDate = applyDate;
    }

    public int getApplyState() {
        return applyState;
    }

    public void setApplyState(int applyState) {
        this.applyState = applyState;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public Timestamp getHandleDate() {
        return handleDate;
    }

    public void setHandleDate(Timestamp handleDate) {
        this.handleDate = handleDate;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
