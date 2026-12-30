package com.tieedenn.backend.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.tieedenn.backend.common.BusinessException;
import com.tieedenn.backend.common.PageBean;
import com.tieedenn.backend.common.PageQuery;
import com.tieedenn.backend.dto.UserQueryDTO;
import com.tieedenn.backend.dto.UserRoleDTO;
import com.tieedenn.backend.entity.User;
import com.tieedenn.backend.mapper.UserMapper;
import com.tieedenn.backend.security.TokenStore;
import com.tieedenn.backend.security.UserContext;
import com.tieedenn.backend.service.UserService;
import com.tieedenn.backend.vo.UserItemVO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final TokenStore tokenStore;

    public UserServiceImpl(UserMapper userMapper, TokenStore tokenStore) {
        this.userMapper = userMapper;
        this.tokenStore = tokenStore;
    }

    @Override
    public PageBean<UserItemVO> page(UserQueryDTO q) {
        UserQueryDTO query = q == null ? new UserQueryDTO() : q;
        String role = query.getRole();
        if (role != null && !role.isBlank() && !"student".equals(role) && !"admin".equals(role)) {
            throw new BusinessException("角色只能是 student 或 admin");
        }
        String keyword = query.getKeyword();
        if (keyword != null) {
            keyword = keyword.trim();
            query.setKeyword(keyword.isEmpty() ? null : keyword);
        }
        if (role != null && role.isBlank()) {
            query.setRole(null);
        }
        PageHelper.startPage(query.safePageNum(), query.safePageSize());
        List<UserItemVO> list = userMapper.selectUserPage(query);
        long total = new PageInfo<>(list).getTotal();
        return PageBean.of(total, list);
    }

    @Override
    public void updateRole(Long id, UserRoleDTO dto) {
        String role = dto == null ? null : dto.getRole();
        if (!"student".equals(role) && !"admin".equals(role)) {
            throw new BusinessException("角色只能是 student 或 admin");
        }
        User target = userMapper.selectById(id);
        if (target == null) {
            throw new BusinessException("用户不存在");
        }
        Long currentUserId = UserContext.userId();
        if (currentUserId != null && currentUserId.equals(id)) {
            throw new BusinessException("不能修改自己的角色");
        }
        if ("admin".equals(target.getRole()) && "student".equals(role) && userMapper.countAdmin() <= 1) {
            throw new BusinessException("系统至少保留一名管理员");
        }
        userMapper.updateRole(id, role);
        tokenStore.revokeByUserId(id);
    }
}
