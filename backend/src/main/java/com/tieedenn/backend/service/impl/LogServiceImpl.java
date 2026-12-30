package com.tieedenn.backend.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.tieedenn.backend.common.BusinessException;
import com.tieedenn.backend.common.PageBean;
import com.tieedenn.backend.dto.LoginLogQueryDTO;
import com.tieedenn.backend.dto.OperationLogQueryDTO;
import com.tieedenn.backend.mapper.LoginLogMapper;
import com.tieedenn.backend.mapper.OperationLogMapper;
import com.tieedenn.backend.service.LogService;
import com.tieedenn.backend.vo.LoginLogVO;
import com.tieedenn.backend.vo.OperationLogVO;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class LogServiceImpl implements LogService {

    private static final Set<String> LOGIN_TYPES = Set.of("login", "logout");
    private static final Set<String> METHODS = Set.of("POST", "PUT", "DELETE");
    private static final Set<String> MODULES = Set.of("任务", "作品", "文件", "评论", "分类标签", "评分", "公告", "角色");

    private final LoginLogMapper loginLogMapper;
    private final OperationLogMapper operationLogMapper;

    public LogServiceImpl(LoginLogMapper loginLogMapper, OperationLogMapper operationLogMapper) {
        this.loginLogMapper = loginLogMapper;
        this.operationLogMapper = operationLogMapper;
    }

    @Override
    public PageBean<LoginLogVO> loginPage(LoginLogQueryDTO q) {
        LoginLogQueryDTO query = q == null ? new LoginLogQueryDTO() : q;
        trim(query.getKeyword(), query::setKeyword);
        trim(query.getType(), query::setType);
        trim(query.getStartTime(), query::setStartTime);
        trim(query.getEndTime(), query::setEndTime);
        if (query.getType() != null && !LOGIN_TYPES.contains(query.getType())) {
            throw new BusinessException("type 只能是 login 或 logout");
        }
        PageHelper.startPage(query.safePageNum(), query.safePageSize());
        List<LoginLogVO> list = loginLogMapper.selectPage(query);
        long total = new PageInfo<>(list).getTotal();
        return PageBean.of(total, list);
    }

    @Override
    public PageBean<OperationLogVO> operationPage(OperationLogQueryDTO q) {
        OperationLogQueryDTO query = q == null ? new OperationLogQueryDTO() : q;
        trim(query.getKeyword(), query::setKeyword);
        trim(query.getModule(), query::setModule);
        trim(query.getMethod(), query::setMethod);
        trim(query.getStartTime(), query::setStartTime);
        trim(query.getEndTime(), query::setEndTime);
        if (query.getMethod() != null && !METHODS.contains(query.getMethod())) {
            throw new BusinessException("method 只能是 POST / PUT / DELETE");
        }
        if (query.getModule() != null && !MODULES.contains(query.getModule())) {
            throw new BusinessException("module 取值非法");
        }
        PageHelper.startPage(query.safePageNum(), query.safePageSize());
        List<OperationLogVO> list = operationLogMapper.selectPage(query);
        long total = new PageInfo<>(list).getTotal();
        return PageBean.of(total, list);
    }

    private void trim(String value, java.util.function.Consumer<String> setter) {
        if (value != null) {
            String trimmed = value.trim();
            setter.accept(trimmed.isEmpty() ? null : trimmed);
        }
    }
}
