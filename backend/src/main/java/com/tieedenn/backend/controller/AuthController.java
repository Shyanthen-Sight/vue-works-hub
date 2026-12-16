package com.tieedenn.backend.controller;

import com.tieedenn.backend.common.Result;
import com.tieedenn.backend.dto.LoginDTO;
import com.tieedenn.backend.service.AuthService;
import com.tieedenn.backend.vo.LoginUserVO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;


@RequestMapping("/api")
@RestController
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService){
        this.authService=authService;
    }

    @PostMapping("/login")
    public Result<LoginUserVO> login(@RequestBody LoginDTO dto){
        return Result.success(authService.login(dto));
    }

    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader(value = "Authorization", required = false) String header) {
        authService.logout(header);
        return Result.success();
    }

    @GetMapping("/auth/me")
    public Result<LoginUserVO> me(){
        return Result.success(authService.me());
    }

}
