package com.tieedenn.backend.controller;

import com.tieedenn.backend.common.PageBean;
import com.tieedenn.backend.common.Result;
import com.tieedenn.backend.dto.UserQueryDTO;
import com.tieedenn.backend.dto.UserRoleDTO;
import com.tieedenn.backend.security.RequireRole;
import com.tieedenn.backend.service.UserService;
import com.tieedenn.backend.vo.UserItemVO;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @RequireRole("admin")
    @GetMapping("/users")
    public Result<PageBean<UserItemVO>> list(UserQueryDTO q) {
        return Result.success(userService.page(q));
    }

    @RequireRole("admin")
    @PutMapping("/users/{id}/role")
    public Result<Void> updateRole(@PathVariable Long id, @RequestBody UserRoleDTO dto) {
        userService.updateRole(id, dto);
        return Result.success();
    }
}
