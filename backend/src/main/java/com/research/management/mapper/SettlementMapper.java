package com.research.management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.research.management.entity.ExpenseSettlement;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface SettlementMapper extends BaseMapper<ExpenseSettlement> {

    void callSettleProject(@Param("projectId") Long projectId, @Param("handlerId") Long handlerId);

    List<Map<String, Object>> selectBudgetSummary(@Param("projectId") Long projectId, @Param("applicantId") Long applicantId);

    List<Map<String, Object>> selectSettlementList();
}
