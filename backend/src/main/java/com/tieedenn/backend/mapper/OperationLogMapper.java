package com.tieedenn.backend.mapper;

import com.tieedenn.backend.dto.OperationLogQueryDTO;
import com.tieedenn.backend.entity.OperationLog;
import com.tieedenn.backend.vo.OperationLogVO;

import java.util.List;

public interface OperationLogMapper {
    int insert(OperationLog record);

    List<OperationLogVO> selectPage(OperationLogQueryDTO q);
}
