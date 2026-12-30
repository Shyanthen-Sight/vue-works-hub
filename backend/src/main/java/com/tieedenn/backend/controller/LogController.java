package com.tieedenn.backend.controller;

import com.tieedenn.backend.common.PageBean;
import com.tieedenn.backend.common.Result;
import com.tieedenn.backend.dto.LoginLogQueryDTO;
import com.tieedenn.backend.dto.OperationLogQueryDTO;
import com.tieedenn.backend.security.RequireRole;
import com.tieedenn.backend.service.LogService;
import com.tieedenn.backend.vo.LoginLogVO;
import com.tieedenn.backend.vo.OperationLogVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/logs")
public class LogController {

    private final LogService logService;

    public LogController(LogService logService) {
        this.logService = logService;
    }

    @RequireRole("admin")
    @GetMapping("/login")
    public Result<PageBean<LoginLogVO>> loginLogs(LoginLogQueryDTO q) {
        return Result.success(logService.loginPage(q));
    }

    @RequireRole("admin")
    @GetMapping("/operation")
    public Result<PageBean<OperationLogVO>> operationLogs(OperationLogQueryDTO q) {
        return Result.success(logService.operationPage(q));
    }
}
