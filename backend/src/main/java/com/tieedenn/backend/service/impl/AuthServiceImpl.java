package com.tieedenn.backend.service.impl;

import com.tieedenn.backend.common.BusinessException;
import com.tieedenn.backend.common.IpUtil;
import com.tieedenn.backend.dto.LoginDTO;
import com.tieedenn.backend.entity.LoginLog;
import com.tieedenn.backend.entity.User;
import com.tieedenn.backend.mapper.LoginLogMapper;
import com.tieedenn.backend.mapper.UserMapper;
import com.tieedenn.backend.security.TokenStore;
import com.tieedenn.backend.security.UserContext;
import com.tieedenn.backend.service.AuthService;
import com.tieedenn.backend.vo.LoginUserVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final TokenStore tokenStore;
    private final LoginLogMapper loginLogMapper;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthServiceImpl(UserMapper userMapper, TokenStore tokenStore, LoginLogMapper loginLogMapper) {
        this.userMapper = userMapper;
        this.tokenStore = tokenStore;
        this.loginLogMapper = loginLogMapper;
    }

    @Override
    public LoginUserVO login(LoginDTO dto, HttpServletRequest request) {
        String ip = IpUtil.getClientIp(request);
        String username = dto == null || dto.getUsername() == null ? "" : dto.getUsername().trim();
        if (username.isEmpty() || dto.getPassword() == null || dto.getPassword().isBlank()) {
            saveLoginLog(null, username, "login", false, "账号或密码错误", ip);
            throw new BusinessException("账号或密码错误");
        }
        User user = userMapper.selectByUsername(username);
        if (user == null || !encoder.matches(dto.getPassword(), user.getPassword())) {
            saveLoginLog(null, username, "login", false, "账号或密码错误", ip);
            throw new BusinessException("账号或密码错误");
        }
        saveLoginLog(user, username, "login", true, "success", ip);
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
    public void logout(String header, HttpServletRequest request) {
        if (header == null || !header.startsWith("Bearer ")) {
            return;
        }
        String token = header.substring(7).trim();
        TokenStore.Entry entry = tokenStore.get(token);
        if (entry != null) {
            LoginLog record = new LoginLog();
            record.setUserId(entry.userId());
            record.setUsername(entry.username());
            record.setRealName(entry.realName());
            record.setRole(entry.role());
            record.setType("logout");
            record.setSuccess(true);
            record.setMsg("success");
            record.setIp(IpUtil.getClientIp(request));
            loginLogMapper.insert(record);
        }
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

    private void saveLoginLog(User user, String username, String type, boolean success, String msg, String ip) {
        LoginLog record = new LoginLog();
        record.setUsername(user != null ? user.getUsername() : (username == null ? "" : username));
        if (user != null) {
            record.setUserId(user.getId());
            record.setRealName(user.getRealName());
            record.setRole(user.getRole());
        }
        record.setType(type);
        record.setSuccess(success);
        record.setMsg(msg);
        record.setIp(ip);
        loginLogMapper.insert(record);
    }
}
