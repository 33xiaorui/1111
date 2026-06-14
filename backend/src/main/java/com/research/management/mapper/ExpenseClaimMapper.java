package com.research.management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.research.management.entity.ExpenseClaim;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface ExpenseClaimMapper extends BaseMapper<ExpenseClaim> {

    @Select("<script>" +
            "SELECT COUNT(*) FROM expense_claim ec " +
            "LEFT JOIN sys_user u ON ec.applicant_id = u.id " +
            "LEFT JOIN research_project rp ON ec.project_id = rp.id " +
            "LEFT JOIN expense_audit ea ON ec.id = ea.claim_id AND ea.id = (" +
            "  SELECT MAX(ea2.id) FROM expense_audit ea2 WHERE ea2.claim_id = ec.id" +
            ") " +
            "<where>" +
            "<if test='status != null and status != \"\"'>ec.status = #{status}</if>" +
            "<if test='category != null and category != \"\"'>AND ec.category = #{category}</if>" +
            "</where>" +
            "</script>")
    int countHistory(@Param("status") String status, @Param("category") String category);

    @Select("<script>" +
            "SELECT ec.id, rp.project_name as projectName, u.real_name as applicantName, " +
            "ec.category, ec.amount, ec.invoice_no as invoiceNo, ec.status, " +
            "ec.description, ec.apply_date as applyDate, " +
            "ea.result as auditResult, ea.opinion as auditOpinion, ea.audit_time as auditTime " +
            "FROM expense_claim ec " +
            "LEFT JOIN sys_user u ON ec.applicant_id = u.id " +
            "LEFT JOIN research_project rp ON ec.project_id = rp.id " +
            "LEFT JOIN expense_audit ea ON ec.id = ea.claim_id AND ea.id = (" +
            "  SELECT MAX(ea2.id) FROM expense_audit ea2 WHERE ea2.claim_id = ec.id" +
            ") " +
            "<where>" +
            "<if test='status != null and status != \"\"'>ec.status = #{status}</if>" +
            "<if test='category != null and category != \"\"'>AND ec.category = #{category}</if>" +
            "</where>" +
            " ORDER BY ec.apply_date DESC" +
            "</script>")
    List<Map<String, Object>> selectHistoryPage(@Param("status") String status,
                                                @Param("category") String category,
                                                @Param("offset") int offset,
                                                @Param("size") int size);

    @Select("<script>" +
            "SELECT COUNT(*) FROM expense_claim ec " +
            "LEFT JOIN sys_user u ON ec.applicant_id = u.id " +
            "LEFT JOIN research_project rp ON ec.project_id = rp.id " +
            "LEFT JOIN expense_audit ea ON ec.id = ea.claim_id AND ea.id = (" +
            "  SELECT MAX(ea2.id) FROM expense_audit ea2 WHERE ea2.claim_id = ec.id" +
            ") " +
            "<where>" +
            "<if test='status != null and status != \"\"'>ec.status = #{status}</if>" +
            "<if test='category != null and category != \"\"'>AND ec.category = #{category}</if>" +
            "<if test='scopeUserId != null'>AND ec.applicant_id = #{scopeUserId}</if>" +
            "<if test='scopeDepartment != null'>AND ec.applicant_id IN (SELECT id FROM sys_user WHERE department = #{scopeDepartment})</if>" +
            "</where>" +
            "</script>")
    int countHistoryScoped(@Param("status") String status, @Param("category") String category,
                           @Param("scopeUserId") Long scopeUserId, @Param("scopeDepartment") String scopeDepartment);

    @Select("<script>" +
            "SELECT ec.id, rp.project_name as projectName, u.real_name as applicantName, " +
            "ec.category, ec.amount, ec.invoice_no as invoiceNo, ec.status, " +
            "ec.description, ec.apply_date as applyDate, " +
            "ea.result as auditResult, ea.opinion as auditOpinion, ea.audit_time as auditTime " +
            "FROM expense_claim ec " +
            "LEFT JOIN sys_user u ON ec.applicant_id = u.id " +
            "LEFT JOIN research_project rp ON ec.project_id = rp.id " +
            "LEFT JOIN expense_audit ea ON ec.id = ea.claim_id AND ea.id = (" +
            "  SELECT MAX(ea2.id) FROM expense_audit ea2 WHERE ea2.claim_id = ec.id" +
            ") " +
            "<where>" +
            "<if test='status != null and status != \"\"'>ec.status = #{status}</if>" +
            "<if test='category != null and category != \"\"'>AND ec.category = #{category}</if>" +
            "<if test='scopeUserId != null'>AND ec.applicant_id = #{scopeUserId}</if>" +
            "<if test='scopeDepartment != null'>AND ec.applicant_id IN (SELECT id FROM sys_user WHERE department = #{scopeDepartment})</if>" +
            "</where>" +
            " ORDER BY ec.apply_date DESC" +
            "</script>")
    List<Map<String, Object>> selectHistoryPageScoped(@Param("status") String status,
                                                       @Param("category") String category,
                                                       @Param("offset") int offset,
                                                       @Param("size") int size,
                                                       @Param("scopeUserId") Long scopeUserId,
                                                       @Param("scopeDepartment") String scopeDepartment);
}
