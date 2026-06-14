package com.research.management.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.math.BigDecimal;

@Data
public class ProjectApplyRequest {
    @NotBlank(message = "项目名称不能为空")
    private String projectName;
    @NotBlank(message = "项目类型不能为空")
    private String projectType;
    @NotNull(message = "预算总额不能为空")
    @Positive(message = "预算总额必须大于0")
    private BigDecimal budgetTotal;
    private String description;
}
