package com.scu.ipin.bean;

public class Applicant {
    private Integer applicantId;
    private String name;
    private String email;
    private String password;
    private String realname;
    private String state; // 启用/禁用

    // 构造方法
    public Applicant() {}

    public Applicant(String name, String email, String password) {
        this.name = name;
        this.email = email;
        this.password = password;
    }

    // Getter和Setter方法
    public Integer getApplicantId() {
        return applicantId;
    }

    public void setApplicantId(Integer applicantId) {
        this.applicantId = applicantId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRealname() {
        return realname;
    }

    public void setRealname(String realname) {
        this.realname = realname;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    @Override
    public String toString() {
        return "Applicant{" +
                "applicantId=" + applicantId +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", realname='" + realname + '\'' +
                ", state='" + state + '\'' +
                '}';
    }
}

