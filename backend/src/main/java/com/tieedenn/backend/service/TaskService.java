package com.tieedenn.backend.service;

import com.tieedenn.backend.common.PageBean;
import com.tieedenn.backend.dto.TaskDTO;
import com.tieedenn.backend.dto.TaskQueryDTO;
import com.tieedenn.backend.vo.TaskVO;

public interface TaskService {

    PageBean<TaskVO> page(TaskQueryDTO q);

    void delete(Long id);

    void update(Long id, TaskDTO dto);

    Long create(TaskDTO dto);

    TaskVO detail(Long id);
}
