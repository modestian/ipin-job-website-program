package com.scu.ipin.dao;

import com.scu.ipin.bean.ResumeSkill;
import java.util.List;

public interface ResumeSkillDAO {
    boolean addSkill(ResumeSkill skill);
    List<ResumeSkill> getSkillsByResumeId(int resumeId);
    boolean updateSkill(ResumeSkill skill);
    boolean deleteSkill(int skillId);
    boolean deleteByResumeId(int resumeId);
}
