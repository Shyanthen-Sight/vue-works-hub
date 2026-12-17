package com.tieedenn.backend.controller;

import com.tieedenn.backend.common.PageBean;
import com.tieedenn.backend.common.Result;
import com.tieedenn.backend.dto.WorkDTO;
import com.tieedenn.backend.dto.WorkQueryDTO;
import com.tieedenn.backend.dto.WorkStatusDTO;
import com.tieedenn.backend.dto.WorkUpdateDTO;
import com.tieedenn.backend.security.RequireRole;
import com.tieedenn.backend.service.WorkService;
import com.tieedenn.backend.vo.WorkVO;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 作品模块接口：列表、详情、提交、编辑、状态流转、删除、浏览、点赞、取消点赞。
 * 统一前缀 /api/works，业务逻辑全部委托给 WorkService。
 * 权限说明：
 *   - submit 仅 student；changeStatus / delete 仅 admin；
 *   - update 不标注解（登录即可进），「是否本人」的校验写在 Service 里，不符抛 403。
 */
@RestController
@RequestMapping("/api/works")
public class WorkController {

    private final WorkService workService;

    public WorkController(WorkService workService) {
        this.workService = workService;
    }

    /** 分页查询作品列表（条件：taskId/categoryId/tagIds/status/keyword/minScore/maxScore + 分页排序） */
    @GetMapping
    public Result<PageBean<WorkVO>> list(WorkQueryDTO q) {
        return Result.success(workService.page(q));
    }

    /** 作品详情（含标签 tags 与当前用户是否点赞 liked） */
    @GetMapping("/{id}")
    public Result<WorkVO> detail(@PathVariable Long id) {
        return Result.success(workService.detail(id));
    }

    /** 学生提交作品，初始状态 pending，返回新作品 id */
    @PostMapping
    @RequireRole("student")
    public Result<Long> submit(@RequestBody WorkDTO dto) {
        return Result.success(workService.submit(dto));
    }

    /** 管理员审核流转作品状态（pending / passed / excellent / offline 之间的合法转换） */
    @PutMapping("/{id}/status")
    @RequireRole("admin")
    public Result<Void> changeStatus(@PathVariable Long id, @RequestBody WorkStatusDTO dto) {
        workService.changeStatus(id, dto);
        return Result.success();
    }

    /** 学生编辑本人作品（字段、文件、标签）；非本人由 Service 抛 403 */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody WorkUpdateDTO dto) {
        workService.update(id, dto);
        return Result.success();
    }

    /** 管理员删除作品（级联删评论、评分、点赞、标签关联） */
    @DeleteMapping("/{id}")
    @RequireRole("admin")
    public Result<Void> delete(@PathVariable Long id) {
        workService.delete(id);
        return Result.success();
    }

    /** 浏览作品：浏览量 +1（同一用户 1 小时内重复访问不累加），返回最新浏览量 */
    @PostMapping("/{id}/view")
    public Result<Integer> view(@PathVariable Long id) {
        return Result.success(workService.addView(id));
    }

    /** 点赞，返回最新点赞数 */
    @PostMapping("/{id}/like")
    public Result<Integer> like(@PathVariable Long id) {
        return Result.success(workService.like(id));
    }

    /** 取消点赞，返回最新点赞数 */
    @DeleteMapping("/{id}/like")
    public Result<Integer> unlike(@PathVariable Long id) {
        return Result.success(workService.unlike(id));
    }
}
