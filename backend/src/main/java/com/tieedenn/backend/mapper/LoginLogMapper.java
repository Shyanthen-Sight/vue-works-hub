package com.tieedenn.backend.mapper;

import com.tieedenn.backend.dto.LoginLogQueryDTO;
import com.tieedenn.backend.entity.LoginLog;
import com.tieedenn.backend.vo.LoginLogVO;

import java.util.List;

public interface LoginLogMapper {
    int insert(LoginLog record);

    List<LoginLogVO> selectPage(LoginLogQueryDTO q);
}
