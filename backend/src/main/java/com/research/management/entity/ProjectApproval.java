package com.research.management.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("project_approval")
public class ProjectApproval {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long projectId;

    private Long approverId;

    private String approvalLevel;

    private String result;

    private String opinion;

    private LocalDateTime approveTime;
}
