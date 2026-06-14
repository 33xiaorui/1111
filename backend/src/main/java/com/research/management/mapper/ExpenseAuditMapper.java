package com.research.management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.research.management.entity.ExpenseAudit;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface ExpenseAuditMapper extends BaseMapper<ExpenseAudit> {

    @Select("SELECT id, claim_id as claimId, auditor_id as operatorId, result, opinion, " +
            "audit_time as time, 'expense' as type FROM expense_audit " +
            "ORDER BY audit_time DESC LIMIT 10")
    List<Map<String, Object>> selectRecentAudits();

    @Select("SELECT id, claim_id as claimId, auditor_id as operatorId, result, opinion, " +
            "audit_time as time, 'expense' as type FROM expense_audit " +
            "WHERE claim_id IN (SELECT id FROM expense_claim WHERE applicant_id = #{applicantId}) " +
            "ORDER BY audit_time DESC LIMIT 10")
    List<Map<String, Object>> selectRecentByApplicant(@Param("applicantId") Long applicantId);

    @Select("SELECT id, claim_id as claimId, auditor_id as operatorId, result, opinion, " +
            "audit_time as time, 'expense' as type FROM expense_audit " +
            "WHERE claim_id IN (SELECT ec.id FROM expense_claim ec INNER JOIN sys_user u ON ec.applicant_id = u.id WHERE u.department = #{department}) " +
            "ORDER BY audit_time DESC LIMIT 10")
    List<Map<String, Object>> selectRecentByDepartment(@Param("department") String department);
}
