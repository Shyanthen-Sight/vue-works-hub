package com.tieedenn.backend.service.impl;

import com.tieedenn.backend.common.BusinessException;
import com.tieedenn.backend.dto.LoginDTO;
import com.tieedenn.backend.entity.User;
import com.tieedenn.backend.mapper.UserMapper;
import com.tieedenn.backend.security.TokenStore;
import com.tieedenn.backend.security.UserContext;
import com.tieedenn.backend.service.AuthService;
import com.tieedenn.backend.vo.LoginUserVO;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final TokenStore tokenStore;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthServiceImpl(UserMapper userMapper, TokenStore tokenStore) {
        this.userMapper = userMapper;
        this.tokenStore = tokenStore;
    }

    @Override
    public LoginUserVO login(LoginDTO dto) {
        if (dto == null || dto.getUsername() == null || dto.getUsername().isBlank()
                || dto.getPassword() == null || dto.getPassword().isBlank()) {
            throw new BusinessException("账号或密码错误");
        }
        User user = userMapper.selectByUsername(dto.getUsername());
        if (user == null || !encoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException("账号或密码错误");
        }
        String token = tokenStore.issue(user.getId(), user.getUsername(), user.getRealName(), user.getRole());
        LoginUserVO vo = new LoginUserVO();
        vo.setToken(token);
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setRole(user.getRole());
        return vo;
    }

    @Override
    public void logout(String header) {
        if (header == null || !header.startsWith("Bearer ")) {
            return;
        }
        String token = header.substring(7).trim();
        tokenStore.revoke(token);
    }

    @Override
    public LoginUserVO me() {
        TokenStore.Entry entry = UserContext.get();
        if (entry == null) {
            throw new BusinessException("未登录");
        }
        LoginUserVO vo = new LoginUserVO();
        vo.setUserId(entry.userId());
        vo.setUsername(entry.username());
        vo.setRealName(entry.realName());
        vo.setRole(entry.role());
        return vo;
    }

}
