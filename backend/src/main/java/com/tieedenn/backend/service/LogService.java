package com.tieedenn.backend.service;

import com.tieedenn.backend.common.PageBean;
import com.tieedenn.backend.dto.LoginLogQueryDTO;
import com.tieedenn.backend.dto.OperationLogQueryDTO;
import com.tieedenn.backend.vo.LoginLogVO;
import com.tieedenn.backend.vo.OperationLogVO;

public interface LogService {

    PageBean<LoginLogVO> loginPage(LoginLogQueryDTO q);

    PageBean<OperationLogVO> operationPage(OperationLogQueryDTO q);
}
