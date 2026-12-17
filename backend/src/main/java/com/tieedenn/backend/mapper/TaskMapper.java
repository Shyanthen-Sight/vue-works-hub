package com.tieedenn.backend.mapper;

import com.tieedenn.backend.entity.Task;
import com.tieedenn.backend.vo.TaskVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface TaskMapper {

    List<TaskVO> selectPage(@Param("status") String status,
                            @Param("keyword") String keyword,
                            @Param("sortOrder") String sortOrder);

    TaskVO selectVOById(Long id);

    Task selectById(Long id);

    int countWorks(Long taskId);

    int insert(Task task);

    int update(Task task);

    int deleteById(Long id);
}
