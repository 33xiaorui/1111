package com.research.management.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class ExpenseAuditRequest {
    @NotBlank(message = "审核结果不能为空")
    private String result;
    private String opinion;
}
