package com.scu.ipin.bean;

import java.util.Date;

public class ResumeBasic {
    private int resumeId;
    private int applicantId;
    private String realname;
    private String gender;
    private Date birthday;
    private String currentLocation;
    private String residentLocation;
    private String phone;
    private String email;
    private String intention;
    private String experienceSummary;
    private String avatar;
    private int viewCount;

    public ResumeBasic() {}

    public int getResumeId() {
        return resumeId;
    }

    public void setResumeId(int resumeId) {
        this.resumeId = resumeId;
    }

    public int getApplicantId() {
        return applicantId;
    }

    public void setApplicantId(int applicantId) {
        this.applicantId = applicantId;
    }

    public String getRealname() {
        return realname;
    }

    public void setRealname(String realname) {
        this.realname = realname;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public Date getBirthday() {
        return birthday;
    }

    public void setBirthday(Date birthday) {
        this.birthday = birthday;
    }

    public String getCurrentLocation() {
        return currentLocation;
    }

    public void setCurrentLocation(String currentLocation) {
        this.currentLocation = currentLocation;
    }

    public String getResidentLocation() {
        return residentLocation;
    }

    public void setResidentLocation(String residentLocation) {
        this.residentLocation = residentLocation;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getIntention() {
        return intention;
    }

    public void setIntention(String intention) {
        this.intention = intention;
    }

    public String getExperienceSummary() {
        return experienceSummary;
    }

    public void setExperienceSummary(String experienceSummary) {
        this.experienceSummary = experienceSummary;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public int getViewCount() {
        return viewCount;
    }

    public void setViewCount(int viewCount) {
        this.viewCount = viewCount;
    }

    @Override
    public String toString() {
        return "ResumeBasic{" +
                "resumeId=" + resumeId +
                ", applicantId=" + applicantId +
                ", realname='" + realname + '\'' +
                ", gender='" + gender + '\'' +
                ", birthday=" + birthday +
                ", currentLocation='" + currentLocation + '\'' +
                ", residentLocation='" + residentLocation + '\'' +
                ", phone='" + phone + '\'' +
                ", email='" + email + '\'' +
                ", intention='" + intention + '\'' +
                ", experienceSummary='" + experienceSummary + '\'' +
                ", avatar='" + avatar + '\'' +
                ", viewCount=" + viewCount +
                '}';
    }
}
