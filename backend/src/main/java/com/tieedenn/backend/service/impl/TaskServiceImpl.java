package com.tieedenn.backend.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.tieedenn.backend.common.BusinessException;
import com.tieedenn.backend.common.PageBean;
import com.tieedenn.backend.dto.TaskDTO;
import com.tieedenn.backend.dto.TaskQueryDTO;
import com.tieedenn.backend.entity.Task;
import com.tieedenn.backend.mapper.TaskMapper;
import com.tieedenn.backend.security.UserContext;
import com.tieedenn.backend.service.TaskService;
import com.tieedenn.backend.vo.TaskVO;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TaskServiceImpl implements TaskService {

    private final TaskMapper taskMapper;

    public TaskServiceImpl(TaskMapper taskMapper) {
        this.taskMapper = taskMapper;
    }

    @Override
    public PageBean<TaskVO> page(TaskQueryDTO q) {
        TaskQueryDTO query = q == null ? new TaskQueryDTO() : q;
        String order = "asc".equalsIgnoreCase(query.getSortOrder()) ? "asc" : "desc";

        PageHelper.startPage(query.safePageNum(), query.safePageSize());
        List<TaskVO> list = taskMapper.selectPage(query.getStatus(), query.getKeyword(), order);
        long total = new PageInfo<>(list).getTotal();
        return PageBean.of(total, list);
    }

    @Override
    public TaskVO detail(Long id) {
        TaskVO vo = taskMapper.selectVOById(id);
        if (vo == null) {
            throw new BusinessException("任务不存在");
        }
        return vo;
    }

    @Override
    public Long create(TaskDTO dto) {
        if (dto == null || dto.getTitle() == null || dto.getTitle().trim().isEmpty()) {
            throw new BusinessException("任务标题不能为空");
        }
        // 数据库 title 是 VARCHAR(200)，超长在这里拦下，避免插入时抛数据库异常变成 500
        String title = dto.getTitle().trim();
        if (title.length() > 200) {
            throw new BusinessException("任务标题不能超过 200 个字符");
        }
        if (dto.getDeadline() == null) {
            throw new BusinessException("截止时间不能为空");
        }

        String status = normalizeStatus(dto.getStatus());
        if (status == null) {
            status = dto.getDeadline().isBefore(LocalDateTime.now()) ? "closed" : "open";
        }

        Task task = new Task();
        task.setTitle(title);
        task.setDescription(dto.getDescription());
        task.setDeadline(dto.getDeadline());
        task.setCreatorId(UserContext.userId());
        task.setCategoryId(dto.getCategoryId());
        task.setStatus(status);
        taskMapper.insert(task);
        return task.getId();
    }

    @Override
    public void update(Long id, TaskDTO dto) {
        Task task = taskMapper.selectById(id);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }
        if (dto == null) {
            throw new BusinessException("请求参数不能为空");
        }

        if (dto.getTitle() != null) {
            String title = dto.getTitle().trim();
            if (title.isEmpty()) {
                throw new BusinessException("任务标题不能为空");
            }
            if (title.length() > 200) {
                throw new BusinessException("任务标题不能超过 200 个字符");
            }
            task.setTitle(title);
        }
        if (dto.getDescription() != null) {
            task.setDescription(dto.getDescription());
        }
        if (dto.getDeadline() != null) {
            task.setDeadline(dto.getDeadline());
        }
        if (dto.getCategoryId() != null) {
            task.setCategoryId(dto.getCategoryId());
        }
        String status = normalizeStatus(dto.getStatus());
        if (status != null) {
            task.setStatus(status);
        }

        taskMapper.update(task);
    }

    @Override
    public void delete(Long id) {
        if (taskMapper.selectById(id) == null) {
            throw new BusinessException("任务不存在");
        }
        if (taskMapper.countWorks(id) > 0) {
            throw new BusinessException("该任务下已有作品，不可删除");
        }
        taskMapper.deleteById(id);
    }

    private String normalizeStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            return null;
        }
        String value = status.trim();
        if (!"open".equals(value) && !"closed".equals(value)) {
            throw new BusinessException("任务状态只能是 open 或 closed");
        }
        return value;
    }
}
