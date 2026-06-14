package com.research.management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.research.management.entity.ResearchProject;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface ProjectMapper extends BaseMapper<ResearchProject> {

    @Select("SELECT u.department as name, COUNT(*) as value " +
            "FROM research_project rp INNER JOIN sys_user u ON rp.applicant_id = u.id " +
            "GROUP BY u.department")
    List<Map<String, Object>> selectDepartmentDistribution();

    @Select("SELECT rp.id, rp.project_name as projectName, rp.budget_total as budgetTotal, " +
            "COALESCE(SUM(ec.amount), 0) as totalExpense " +
            "FROM research_project rp LEFT JOIN expense_claim ec ON rp.id = ec.project_id AND ec.status = 'APPROVED' " +
            "GROUP BY rp.id, rp.project_name, rp.budget_total")
    List<Map<String, Object>> selectBudgetUsage();

    @Select("SELECT rp.id, rp.project_name as projectName, rp.budget_total as budgetTotal, " +
            "COALESCE(SUM(ec.amount), 0) as totalExpense " +
            "FROM research_project rp LEFT JOIN expense_claim ec ON rp.id = ec.project_id AND ec.status = 'APPROVED' " +
            "WHERE rp.applicant_id = #{applicantId} " +
            "GROUP BY rp.id, rp.project_name, rp.budget_total")
    List<Map<String, Object>> selectBudgetUsageByApplicant(@Param("applicantId") Long applicantId);

    @Select("SELECT rp.id, rp.project_name as projectName, rp.budget_total as budgetTotal, " +
            "COALESCE(SUM(ec.amount), 0) as totalExpense " +
            "FROM research_project rp LEFT JOIN expense_claim ec ON rp.id = ec.project_id AND ec.status = 'APPROVED' " +
            "WHERE rp.applicant_id IN (SELECT id FROM sys_user WHERE department = #{department}) " +
            "GROUP BY rp.id, rp.project_name, rp.budget_total")
    List<Map<String, Object>> selectBudgetUsageByDepartment(@Param("department") String department);
}
