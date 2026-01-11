package com.scu.ipin.bean;

public class ResumeSkill {
    private int skillId;
    private int resumeId;
    private String skillName;
    private String level;

    public ResumeSkill() {}

    public ResumeSkill(int resumeId, String skillName, String level) {
        this.resumeId = resumeId;
        this.skillName = skillName;
        this.level = level;
    }

    public int getSkillId() {
        return skillId;
    }

    public void setSkillId(int skillId) {
        this.skillId = skillId;
    }

    public int getResumeId() {
        return resumeId;
    }

    public void setResumeId(int resumeId) {
        this.resumeId = resumeId;
    }

    public String getSkillName() {
        return skillName;
    }

    public void setSkillName(String skillName) {
        this.skillName = skillName;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }
}
