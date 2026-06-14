package com.research.management.vo;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class StatisticsVO {
    private List<Map<String, Object>> statusDistribution;
    private List<Map<String, Object>> typeDistribution;
    private List<Map<String, Object>> departmentDistribution;
    private List<Map<String, Object>> categoryDistribution;
    private List<Map<String, Object>> monthlyTrend;
    private List<Map<String, Object>> budgetUsage;
    private List<Map<String, Object>> recentActivities;
    private Map<String, Object> summary;
}
