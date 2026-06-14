package com.research.management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.research.management.entity.ProjectApproval;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface ApprovalMapper extends BaseMapper<ProjectApproval> {

    @Select("SELECT id, project_id as projectId, approver_id as operatorId, result, opinion, " +
            "approve_time as time, 'approval' as type FROM project_approval " +
            "ORDER BY approve_time DESC LIMIT 10")
    List<Map<String, Object>> selectRecentApprovals();

    @Select("SELECT id, project_id as projectId, approver_id as operatorId, result, opinion, " +
            "approve_time as time, 'approval' as type FROM project_approval " +
            "WHERE project_id IN (SELECT id FROM research_project WHERE applicant_id = #{applicantId}) " +
            "ORDER BY approve_time DESC LIMIT 10")
    List<Map<String, Object>> selectRecentByApplicant(@Param("applicantId") Long applicantId);

    @Select("SELECT id, project_id as projectId, approver_id as operatorId, result, opinion, " +
            "approve_time as time, 'approval' as type FROM project_approval " +
            "WHERE project_id IN (SELECT rp.id FROM research_project rp INNER JOIN sys_user u ON rp.applicant_id = u.id WHERE u.department = #{department}) " +
            "ORDER BY approve_time DESC LIMIT 10")
    List<Map<String, Object>> selectRecentByDepartment(@Param("department") String department);

    @Select("<script>" +
            "SELECT COUNT(*) FROM project_approval pa " +
            "LEFT JOIN sys_user u ON pa.approver_id = u.id " +
            "LEFT JOIN research_project rp ON pa.project_id = rp.id " +
            "<where>" +
            "<if test='level != null and level != \"\"'>pa.approval_level = #{level}</if>" +
            "<if test='result != null and result != \"\"'>AND pa.result = #{result}</if>" +
            "</where>" +
            "</script>")
    int countHistory(@Param("level") String level, @Param("result") String result);

    @Select("<script>" +
            "SELECT pa.id, pa.project_id as projectId, rp.project_name as projectName, " +
            "u.real_name as approverName, pa.approval_level as approvalLevel, " +
            "pa.result, pa.opinion, pa.approve_time as approveTime " +
            "FROM project_approval pa " +
            "LEFT JOIN sys_user u ON pa.approver_id = u.id " +
            "LEFT JOIN research_project rp ON pa.project_id = rp.id " +
            "<where>" +
            "<if test='level != null and level != \"\"'>pa.approval_level = #{level}</if>" +
            "<if test='result != null and result != \"\"'>AND pa.result = #{result}</if>" +
            "</where>" +
            " ORDER BY pa.approve_time DESC" +
            "</script>")
    List<Map<String, Object>> selectHistoryPage(@Param("level") String level,
                                                @Param("result") String result,
                                                @Param("offset") int offset,
                                                @Param("size") int size);

    @Select("<script>" +
            "SELECT COUNT(*) FROM project_approval pa " +
            "LEFT JOIN sys_user u ON pa.approver_id = u.id " +
            "LEFT JOIN research_project rp ON pa.project_id = rp.id " +
            "<where>" +
            "<if test='level != null and level != \"\"'>pa.approval_level = #{level}</if>" +
            "<if test='result != null and result != \"\"'>AND pa.result = #{result}</if>" +
            "<if test='scopeUserId != null'>AND rp.applicant_id = #{scopeUserId}</if>" +
            "<if test='scopeDepartment != null'>AND rp.applicant_id IN (SELECT id FROM sys_user WHERE department = #{scopeDepartment})</if>" +
            "</where>" +
            "</script>")
    int countHistoryScoped(@Param("level") String level, @Param("result") String result,
                           @Param("scopeUserId") Long scopeUserId, @Param("scopeDepartment") String scopeDepartment);

    @Select("<script>" +
            "SELECT pa.id, pa.project_id as projectId, rp.project_name as projectName, " +
            "u.real_name as approverName, pa.approval_level as approvalLevel, " +
            "pa.result, pa.opinion, pa.approve_time as approveTime " +
            "FROM project_approval pa " +
            "LEFT JOIN sys_user u ON pa.approver_id = u.id " +
            "LEFT JOIN research_project rp ON pa.project_id = rp.id " +
            "<where>" +
            "<if test='level != null and level != \"\"'>pa.approval_level = #{level}</if>" +
            "<if test='result != null and result != \"\"'>AND pa.result = #{result}</if>" +
            "<if test='scopeUserId != null'>AND rp.applicant_id = #{scopeUserId}</if>" +
            "<if test='scopeDepartment != null'>AND rp.applicant_id IN (SELECT id FROM sys_user WHERE department = #{scopeDepartment})</if>" +
            "</where>" +
            " ORDER BY pa.approve_time DESC" +
            "</script>")
    List<Map<String, Object>> selectHistoryPageScoped(@Param("level") String level,
                                                       @Param("result") String result,
                                                       @Param("offset") int offset,
                                                       @Param("size") int size,
                                                       @Param("scopeUserId") Long scopeUserId,
                                                       @Param("scopeDepartment") String scopeDepartment);
}
