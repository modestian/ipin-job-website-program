package com.scu.ipin.dao;

import com.scu.ipin.bean.ResumeEducation;

import java.util.List;

public interface ResumeEducationDAO {
    boolean addEducation(ResumeEducation education);
    ResumeEducation getEducationById(int eduId);
    List<ResumeEducation> getEducationsByResumeId(int resumeId);
    boolean updateEducation(ResumeEducation education);
    boolean deleteEducation(int eduId);
    boolean deleteByResumeId(int resumeId);
}
