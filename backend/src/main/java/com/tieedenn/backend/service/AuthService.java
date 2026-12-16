package com.tieedenn.backend.service;

import com.tieedenn.backend.dto.LoginDTO;
import com.tieedenn.backend.vo.LoginUserVO;

public interface AuthService {

    LoginUserVO login(LoginDTO dto);
    void logout(String header);
    LoginUserVO me();
}
