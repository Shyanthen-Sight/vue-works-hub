package com.tieedenn.backend.controller;

import com.tieedenn.backend.common.PageBean;
import com.tieedenn.backend.common.Result;
import com.tieedenn.backend.dto.TaskDTO;
import com.tieedenn.backend.dto.TaskQueryDTO;
import com.tieedenn.backend.security.RequireRole;
import com.tieedenn.backend.service.TaskService;
import com.tieedenn.backend.vo.TaskVO;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/api/tasks")
@RestController
public class TaskController {
    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    public Result<PageBean<TaskVO>> list(TaskQueryDTO q){
        return Result.success(taskService.page(q));
    }
    @GetMapping("/{id}")
    public Result<TaskVO> detail(@PathVariable Long id){
        return Result.success(taskService.detail(id));
    }

    @PostMapping
    @RequireRole("admin")
    public Result<Long> create(@RequestBody TaskDTO dto){
        return Result.success(taskService.create(dto));
    }

    @PutMapping("/{id}")
    @RequireRole("admin")
    public Result<Void> update(@PathVariable Long id,@RequestBody TaskDTO dto){
        taskService.update(id,dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @RequireRole("admin")
    public Result<Void> delete(@PathVariable Long id){
        taskService.delete(id);
        return Result.success();
    }
}
