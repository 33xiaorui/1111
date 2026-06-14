package com.research.management.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class ApprovalRequest {
    @NotNull(message = "项目ID不能为空")
    private Long projectId;
    @NotBlank(message = "审批级别不能为空")
    private String approvalLevel;
    @NotBlank(message = "审批结果不能为空")
    private String result;
    private String opinion;
}
