package dao.edu_plan;

import dto.EduPlanItem;

public interface EducationPlanDao {
    EduPlanItem getEduPlanByGuid(String eduPlanGuid);
}
