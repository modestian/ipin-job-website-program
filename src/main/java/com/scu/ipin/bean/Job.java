package com.scu.ipin.bean;

import java.util.Date;

public class Job {
    private int jobId;
    private int companyId;
    private String name;
    private int hiringNum;
    private String salary;
    private String location;
    private String description;
    private Date deadline;
    private String state;
    private String type;

    public Job() {}

    public Job(int companyId, String name, int hiringNum, String salary, String location, String description, Date deadline, String state) {
        this.companyId = companyId;
        this.name = name;
        this.hiringNum = hiringNum;
        this.salary = salary;
        this.location = location;
        this.description = description;
        this.deadline = deadline;
        this.state = state;
    }

    // Getter 和 Setter
    public int getJobId() {
        return jobId;
    }

    public void setJobId(int jobId) {
        this.jobId = jobId;
    }

    public int getCompanyId() {
        return companyId;
    }

    public void setCompanyId(int companyId) {
        this.companyId = companyId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getHiringNum() {
        return hiringNum;
    }

    public void setHiringNum(int hiringNum) {
        this.hiringNum = hiringNum;
    }

    public String getSalary() {
        return salary;
    }

    public void setSalary(String salary) {
        this.salary = salary;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Date getDeadline() {
        return deadline;
    }

    public void setDeadline(Date deadline) {
        this.deadline = deadline;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getType() {
        return type;
    }
    public void setType(String type) {
        this.type = type;
    }
}
