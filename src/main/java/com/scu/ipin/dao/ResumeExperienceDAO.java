package com.scu.ipin.dao;

import com.scu.ipin.bean.ResumeExperience;
import java.util.List;

public interface ResumeExperienceDAO {
    boolean addExperience(ResumeExperience experience);
    List<ResumeExperience> getExperiencesByResumeId(int resumeId);
    boolean updateExperience(ResumeExperience experience);
    boolean deleteExperience(int expId);
    boolean deleteByResumeId(int resumeId);
}
