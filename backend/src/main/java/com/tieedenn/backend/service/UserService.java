package com.tieedenn.backend.service;

import com.tieedenn.backend.common.PageBean;
import com.tieedenn.backend.dto.UserQueryDTO;
import com.tieedenn.backend.dto.UserRoleDTO;
import com.tieedenn.backend.vo.UserItemVO;

public interface UserService {

    PageBean<UserItemVO> page(UserQueryDTO q);

    void updateRole(Long id, UserRoleDTO dto);
}
