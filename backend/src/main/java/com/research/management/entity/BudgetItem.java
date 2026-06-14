package com.research.management.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("budget_item")
public class BudgetItem {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long projectId;

    private String category;

    private BigDecimal amount;

    private String description;
}
