package com.tieedenn.backend.mapper;

import com.tieedenn.backend.dto.WorkQueryDTO;
import com.tieedenn.backend.entity.Work;
import com.tieedenn.backend.vo.TagVO;
import com.tieedenn.backend.vo.WorkVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * work 表（作品）的数据访问接口，SQL 写在 resources/mapper/WorkMapper.xml。
 */
public interface WorkMapper {

    /**
     * 动态条件分页查询作品列表（PageHelper 会自动拼接 LIMIT）。
     * 动态条件包括：任务、分类（含子分类）、关键词、分数区间、状态集合、标签全包含；
     * 排序列与方向由 Service 白名单计算后传入；currentUserId 用来在 SQL 里算出 liked。
     */
    List<WorkVO> selectPage(@Param("q") WorkQueryDTO q,
                            @Param("statusList") List<String> statusList,
                            @Param("tagIdList") List<Integer> tagIdList,
                            @Param("tagCount") int tagCount,
                            @Param("sortColumn") String sortColumn,
                            @Param("sortOrder") String sortOrder,
                            @Param("currentUserId") Long currentUserId);

    /** 按 id 查单个作品展示对象（字段与 liked 计算方式和 selectPage 一致） */
    WorkVO selectVOById(@Param("id") Long id, @Param("currentUserId") Long currentUserId);

    /** 查某作品的全部标签（Service 回填 WorkVO.tags 用） */
    List<TagVO> selectTagsByWorkId(Long workId);

    /** 按 id 查作品实体（校验存在、本人判断、状态机、级联删前都要用） */
    Work selectById(Long id);

    /** 查某学生是否已提交过该任务的作品（防重复提交） */
    Work selectByStudentAndTask(@Param("studentId") Long studentId, @Param("taskId") Long taskId);

    /** 新增作品，自增主键回填到 work.id */
    int insert(Work work);

    /** 按 id 全字段更新作品（load-merge-update 套路用） */
    int update(Work work);

    /** 只更新作品状态（审核流转用） */
    int updateStatus(@Param("id") Long id, @Param("status") String status);

    /** 只更新作品平均分（评分模块提交/改分后重算回写用） */
    int updateAvgScore(@Param("id") Long id, @Param("avgScore") Double avgScore);

    /** 浏览量 +1 */
    int increaseViewCount(Long id);

    /** 点赞数 +1 */
    int increaseLikeCount(Long id);

    /** 点赞数 -1（GREATEST 保证不会减成负数） */
    int decreaseLikeCount(Long id);

    /** 查当前浏览量（每次浏览后返回给前端） */
    Integer selectViewCount(Long id);

    /** 查当前点赞数（点赞/取消后返回给前端） */
    Integer selectLikeCount(Long id);

    /** 看板：全部作品数 */
    int countAll();

    /** 看板：按状态集合统计作品数（已通过数要传 passed + excellent） */
    int countByStatuses(@Param("statuses") List<String> statuses);

    /** 看板：最近 12 个月每月作品数（month / count） */
    List<Map<String, Object>> countMonthly();

    /** 看板：按分类统计作品数（name / value，未分类的归到「未分类」） */
    List<Map<String, Object>> countByCategory();

    /** 看板：热度排行前 limit 名（workId / title / viewCount / likeCount） */
    List<Map<String, Object>> selectHotRanking(@Param("limit") int limit);

    /** 按 id 删除作品（调用前 Service 已级联删完子表） */
    int deleteById(Long id);
}
