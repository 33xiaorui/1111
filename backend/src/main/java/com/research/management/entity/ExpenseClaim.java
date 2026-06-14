package com.research.management.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("expense_claim")
public class ExpenseClaim {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long projectId;

    private Long applicantId;

    private String category;

    private BigDecimal amount;

    private String invoiceNo;

    private String status;

    private LocalDateTime applyDate;

    private String description;

    private String collegeOpinion;
    private LocalDateTime collegeAuditTime;
    private String financeOpinion;
    private LocalDateTime financeAuditTime;
    private String invoiceFile;
    private LocalDateTime payTime;
    private String payeeAccount;
    private String payeeName;
}
