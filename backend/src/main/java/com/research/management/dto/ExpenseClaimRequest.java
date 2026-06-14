package com.research.management.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.math.BigDecimal;

@Data
public class ExpenseClaimRequest {
    @NotNull(message = "项目ID不能为空")
    private Long projectId;
    @NotBlank(message = "费用类别不能为空")
    private String category;
    @NotNull(message = "金额不能为空")
    @Positive(message = "金额必须大于0")
    private BigDecimal amount;
    @NotBlank(message = "发票号不能为空")
    private String invoiceNo;
    private String description;
    private String invoiceFile;
    private String payeeAccount;
    private String payeeName;
}
