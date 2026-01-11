package com.scu.ipin.bean;

public class ApplicantProfile {
    private Integer profileId;
    private Integer applicantId;
    private String intendedPosition;
    private String expectedSalary;
    private String preferredCity;
    private String employmentType; // 全职/实习/兼职
    private String availability; // 随时/一周内/两周内/一个月内
    private String selfIntro;
    private String avatar;

    // 构造方法
    public ApplicantProfile() {}

    public ApplicantProfile(Integer applicantId) {
        this.applicantId = applicantId;
    }

    // Getter和Setter方法
    public Integer getProfileId() {
        return profileId;
    }

    public void setProfileId(Integer profileId) {
        this.profileId = profileId;
    }

    public Integer getApplicantId() {
        return applicantId;
    }

    public void setApplicantId(Integer applicantId) {
        this.applicantId = applicantId;
    }

    public String getIntendedPosition() {
        return intendedPosition;
    }

    public void setIntendedPosition(String intendedPosition) {
        this.intendedPosition = intendedPosition;
    }

    public String getExpectedSalary() {
        return expectedSalary;
    }

    public void setExpectedSalary(String expectedSalary) {
        this.expectedSalary = expectedSalary;
    }

    public String getPreferredCity() {
        return preferredCity;
    }

    public void setPreferredCity(String preferredCity) {
        this.preferredCity = preferredCity;
    }

    public String getEmploymentType() {
        return employmentType;
    }

    public void setEmploymentType(String employmentType) {
        this.employmentType = employmentType;
    }

    public String getAvailability() {
        return availability;
    }

    public void setAvailability(String availability) {
        this.availability = availability;
    }

    public String getSelfIntro() {
        return selfIntro;
    }

    public void setSelfIntro(String selfIntro) {
        this.selfIntro = selfIntro;
    }

    public String getAvatar() {
        return avatar;
    }
    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    @Override
    public String toString() {
        return "ApplicantProfile{" +
                "profileId=" + profileId +
                ", applicantId=" + applicantId +
                ", intendedPosition='" + intendedPosition + '\'' +
                ", expectedSalary='" + expectedSalary + '\'' +
                ", preferredCity='" + preferredCity + '\'' +
                ", employmentType='" + employmentType + '\'' +
                ", availability='" + availability + '\'' +
                ", selfIntro='" + selfIntro + '\'' +
                ", avatar='" + avatar + '\'' +
                '}';
    }
}
