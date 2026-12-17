package com.tieedenn.backend.service;

import com.tieedenn.backend.common.PageBean;
import com.tieedenn.backend.dto.WorkDTO;
import com.tieedenn.backend.dto.WorkQueryDTO;
import com.tieedenn.backend.dto.WorkStatusDTO;
import com.tieedenn.backend.dto.WorkUpdateDTO;
import com.tieedenn.backend.vo.WorkVO;

/**
 * 作品模块业务接口（9 个接口对应 9 个方法）。
 */
public interface WorkService {

    /** 分页查询作品（预处理筛选条件/排序白名单），逐条回填 tags */
    PageBean<WorkVO> page(WorkQueryDTO q);

    /** 查作品详情，回填 tags；不存在抛「作品不存在」 */
    WorkVO detail(Long id);

    /** 学生提交作品：校验任务未截止/未重复提交/分类/文件/标签，插入作品与标签关联，返回作品 id */
    Long submit(WorkDTO dto);

    /** 本人编辑作品：本人校验（403）、换文件校验任务未截止、字段合并、标签全删全插 */
    void update(Long id, WorkUpdateDTO dto);

    /** 管理员状态流转：按状态机校验本次转换是否合法 */
    void changeStatus(Long id, WorkStatusDTO dto);

    /** 管理员删除作品：级联删评论/评分/点赞/标签关联后再删作品 */
    void delete(Long id);

    /** 浏览量 +1（内存 1 小时去重），返回最新浏览量 */
    Integer addView(Long id);

    /** 点赞：写 work_like 并 like_count +1，返回最新点赞数 */
    Integer like(Long id);

    /** 取消点赞：删 work_like 并 like_count -1，返回最新点赞数 */
    Integer unlike(Long id);
}
