package com.research.management.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("expense_settlement")
public class ExpenseSettlement {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long projectId;

    private BigDecimal totalBudget;

    private BigDecimal totalExpense;

    private BigDecimal balance;

    private LocalDateTime settlementDate;

    private Long handlerId;

    private String remark;
}
