package com.research.management.controller;

import com.research.management.common.PageResult;
import com.research.management.common.Result;
import com.research.management.service.SettlementService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/settlements")
@RequiredArgsConstructor
public class SettlementController {

    private final SettlementService settlementService;

    @GetMapping
    public Result<PageResult<Map<String, Object>>> list(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(settlementService.getSettlementList(current, size));
    }

    @PostMapping("/{projectId}")
    public Result<Map<String, Object>> settle(@PathVariable Long projectId) {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getDetails();
        return Result.success(settlementService.settleProject(projectId, userId));
    }
}
