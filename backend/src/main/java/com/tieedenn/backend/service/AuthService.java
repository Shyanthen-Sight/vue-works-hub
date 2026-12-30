package com.tieedenn.backend.service;

import com.tieedenn.backend.dto.LoginDTO;
import com.tieedenn.backend.vo.LoginUserVO;
import jakarta.servlet.http.HttpServletRequest;

public interface AuthService {

    LoginUserVO login(LoginDTO dto, HttpServletRequest request);
    void logout(String header, HttpServletRequest request);
    LoginUserVO me();
}
