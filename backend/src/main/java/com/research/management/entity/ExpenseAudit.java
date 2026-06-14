package com.research.management.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("expense_audit")
public class ExpenseAudit {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long claimId;

    private Long auditorId;

    private String result;

    private String opinion;

    private LocalDateTime auditTime;

    private String auditType;
}
