package com.tieedenn.backend.controller;

import com.tieedenn.backend.common.Result;
import com.tieedenn.backend.dto.LoginDTO;
import com.tieedenn.backend.service.AuthService;
import com.tieedenn.backend.vo.LoginUserVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;


@RequestMapping("/api")
@RestController
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService){
        this.authService=authService;
    }

    @PostMapping("/login")
    public Result<LoginUserVO> login(@RequestBody LoginDTO dto, HttpServletRequest request){
        return Result.success(authService.login(dto, request));
    }

    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader(value = "Authorization", required = false) String header,
                               HttpServletRequest request) {
        authService.logout(header, request);
        return Result.success();
    }

    @GetMapping("/auth/me")
    public Result<LoginUserVO> me(){
        return Result.success(authService.me());
    }

}
