package com.tieedenn.backend.mapper;

import com.tieedenn.backend.dto.UserQueryDTO;
import com.tieedenn.backend.entity.User;
import com.tieedenn.backend.vo.UserItemVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface UserMapper {

    User selectByUsername(@Param("username") String username);

    User selectById(@Param("id") Long id);

    int insert(User user);

    List<UserItemVO> selectUserPage(@Param("q") UserQueryDTO q);

    int countAdmin();

    int updateRole(@Param("id") Long id, @Param("role") String role);
}
