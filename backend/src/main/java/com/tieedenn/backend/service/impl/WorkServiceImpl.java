package com.tieedenn.backend.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.tieedenn.backend.common.BusinessException;
import com.tieedenn.backend.common.ForbiddenException;
import com.tieedenn.backend.common.PageBean;
import com.tieedenn.backend.dto.WorkDTO;
import com.tieedenn.backend.dto.WorkQueryDTO;
import com.tieedenn.backend.dto.WorkStatusDTO;
import com.tieedenn.backend.dto.WorkUpdateDTO;
import com.tieedenn.backend.entity.FileMeta;
import com.tieedenn.backend.entity.Task;
import com.tieedenn.backend.entity.Work;
import com.tieedenn.backend.entity.WorkLike;
import com.tieedenn.backend.mapper.CategoryMapper;
import com.tieedenn.backend.mapper.CommentMapper;
import com.tieedenn.backend.mapper.FileMetaMapper;
import com.tieedenn.backend.mapper.ScoreRecordMapper;
import com.tieedenn.backend.mapper.TagMapper;
import com.tieedenn.backend.mapper.TaskMapper;
import com.tieedenn.backend.mapper.WorkLikeMapper;
import com.tieedenn.backend.mapper.WorkMapper;
import com.tieedenn.backend.mapper.WorkTagMapper;
import com.tieedenn.backend.security.UserContext;
import com.tieedenn.backend.service.WorkService;
import com.tieedenn.backend.vo.TagVO;
import com.tieedenn.backend.vo.WorkVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 作品模块实现：本项目的核心模块，涉及 work / work_tag / work_like / comment / score_record 多表。
 * 所有写多张表的方法（submit / update / delete / like / unlike）都加了 @Transactional。
 */
@Service
public class WorkServiceImpl implements WorkService {

    /** 排序字段白名单：前端 sortBy → SQL 列名。ORDER BY 用 ${} 拼接，列名只能来自这里，防止注入 */
    private static final Map<String, String> SORT_COLUMNS = Map.of(
            "createTime", "w.create_time",
            "viewCount", "w.view_count",
            "likeCount", "w.like_count",
            "avgScore", "w.avg_score");

    /** 列表默认展示的状态：请求没传 status 时只返回已通过/优秀的作品（不暴露 pending / offline） */
    private static final List<String> DEFAULT_STATUSES = List.of("passed", "excellent");

    /** 四个合法状态 */
    private static final Set<String> ALL_STATUSES = Set.of("pending", "passed", "excellent", "offline");

    /** 状态机：key 是当前状态，value 是允许流转到的目标状态集合 */
    private static final Map<String, Set<String>> STATUS_TRANSITIONS = Map.of(
            "pending", Set.of("passed", "offline"),
            "passed", Set.of("excellent", "offline"),
            "excellent", Set.of("passed", "offline"),
            "offline", Set.of("pending"));

    /** 浏览量去重窗口：同一用户对同一作品 1 小时内重复浏览只计一次 */
    private static final long VIEW_WINDOW_MS = 60L * 60 * 1000;

    /** 浏览记录：key = userId + ":" + workId，value = 上次计数的时间戳（单机内存方案，重启清零） */
    private final ConcurrentHashMap<String, Long> lastViewAt = new ConcurrentHashMap<>();

    private final WorkMapper workMapper;
    private final WorkTagMapper workTagMapper;
    private final WorkLikeMapper workLikeMapper;
    private final CommentMapper commentMapper;
    private final ScoreRecordMapper scoreRecordMapper;
    private final TaskMapper taskMapper;
    private final CategoryMapper categoryMapper;
    private final TagMapper tagMapper;
    private final FileMetaMapper fileMetaMapper;

    public WorkServiceImpl(WorkMapper workMapper,
                           WorkTagMapper workTagMapper,
                           WorkLikeMapper workLikeMapper,
                           CommentMapper commentMapper,
                           ScoreRecordMapper scoreRecordMapper,
                           TaskMapper taskMapper,
                           CategoryMapper categoryMapper,
                           TagMapper tagMapper,
                           FileMetaMapper fileMetaMapper) {
        this.workMapper = workMapper;
        this.workTagMapper = workTagMapper;
        this.workLikeMapper = workLikeMapper;
        this.commentMapper = commentMapper;
        this.scoreRecordMapper = scoreRecordMapper;
        this.taskMapper = taskMapper;
        this.categoryMapper = categoryMapper;
        this.tagMapper = tagMapper;
        this.fileMetaMapper = fileMetaMapper;
    }

    /**
     * 分页查询作品列表。
     * 步骤：预处理筛选条件（状态集合/标签列表/排序白名单）→ PageHelper 分页 → 查主列表（SQL 算 liked）
     *       → 拿到总数 → 逐条查标签回填 tags → 组装 PageBean。
     */
    @Override
    public PageBean<WorkVO> page(WorkQueryDTO q) {
        WorkQueryDTO query = q == null ? new WorkQueryDTO() : q;

        // 1. 预处理：status 逗号串转状态列表（为空用默认 passed+excellent）；tagIds 逗号串转去重整数列表
        List<String> statusList = parseStatuses(query.getStatus());
        List<Integer> tagIdList = parseTagIds(query.getTagIds());
        int tagCount = tagIdList.size();

        // 2. 排序字段走白名单，非 asc 一律当 desc。
        //    注意 Map.of 返回的是不可变 Map，getOrDefault(null, ...) 会抛 NPE，必须先判 null
        String sortBy = query.getSortBy();
        String sortColumn = sortBy == null ? "w.create_time" : SORT_COLUMNS.getOrDefault(sortBy, "w.create_time");
        String sortOrder = "asc".equalsIgnoreCase(query.getSortOrder()) ? "asc" : "desc";

        // 3. PageHelper.startPage 必须紧挨着查询语句，中间不能插别的 SQL
        PageHelper.startPage(query.safePageNum(), query.safePageSize());
        List<WorkVO> list = workMapper.selectPage(query, statusList, tagIdList, tagCount,
                sortColumn, sortOrder, UserContext.userId());
        long total = new PageInfo<>(list).getTotal();

        // 4. 标签不是 work 表字段：逐条查 work_tag 回填（每页最多 100 条，N+1 可接受）
        for (WorkVO vo : list) {
            fillTags(vo);
        }
        return PageBean.of(total, list);
    }

    /** 作品详情：查 VO（SQL 同时算出 liked），再把标签补进 tags */
    @Override
    public WorkVO detail(Long id) {
        WorkVO vo = workMapper.selectVOById(id, UserContext.userId());
        if (vo == null) {
            throw new BusinessException("作品不存在");
        }
        fillTags(vo);
        return vo;
    }

    /**
     * 学生提交作品。
     * 校验顺序：必填字段 → 任务存在且未截止 → 未重复提交 → 分类存在 → 文件类型 → 标签存在，
     * 全部通过后才写 work 和 work_tag（任何一步异常整个事务回滚）。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submit(WorkDTO dto) {
        if (dto == null) {
            throw new BusinessException("请求参数不能为空");
        }
        // 1. 必填字段校验（哪个缺说哪个）
        if (dto.getTaskId() == null) {
            throw new BusinessException("任务不能为空");
        }
        if (dto.getTitle() == null || dto.getTitle().trim().isEmpty()) {
            throw new BusinessException("标题不能为空");
        }
        // 数据库 title 是 VARCHAR(200)，超长在这里拦下，避免插入时抛数据库异常变成 500
        String title = dto.getTitle().trim();
        if (title.length() > 200) {
            throw new BusinessException("标题不能超过 200 个字符");
        }
        if (dto.getCategoryId() == null) {
            throw new BusinessException("分类不能为空");
        }
        if (dto.getFileId() == null || dto.getFileId().trim().isEmpty()) {
            throw new BusinessException("作品文件不能为空");
        }

        // 2. 任务必须存在且未截止（文案用「任务已截止，不可提交」，和编辑换文件区分开）
        requireOpenTask(dto.getTaskId());

        // 3. 同一学生同一任务只能有一份作品
        Long userId = UserContext.userId();
        if (workMapper.selectByStudentAndTask(userId, dto.getTaskId()) != null) {
            throw new BusinessException("该任务已提交过作品");
        }

        // 4. 分类必须存在
        if (categoryMapper.selectById(dto.getCategoryId()) == null) {
            throw new BusinessException("分类不存在");
        }

        // 5. 作品文件必须是已上传的 zip；封面可选，传了就必须是 image
        requireFileType(dto.getFileId(), "zip", "作品文件不存在或类型不符");
        String coverFileId = blankToNull(dto.getCoverFileId());
        if (coverFileId != null) {
            requireFileType(coverFileId, "image", "封面文件不存在或类型不符");
        }

        // 6. 标签（若传了）必须都存在，顺带去重
        List<Integer> tagIds = validateTagIds(dto.getTagIds());

        // 7. 组装作品：新提交固定 pending、均分/浏览/点赞清零、作者是当前登录学生
        Work work = new Work();
        work.setTaskId(dto.getTaskId());
        work.setTitle(title);
        work.setDescription(dto.getDescription());
        work.setCoverFileId(coverFileId);
        work.setFileId(dto.getFileId());
        work.setStatus("pending");
        work.setStudentId(userId);
        work.setCategoryId(dto.getCategoryId());
        work.setAvgScore(0.0);
        work.setViewCount(0);
        work.setLikeCount(0);
        workMapper.insert(work);

        // 8. 有标签就批量写关联表
        if (!tagIds.isEmpty()) {
            workTagMapper.insertBatch(work.getId(), tagIds);
        }
        return work.getId();
    }

    /**
     * 学生编辑本人作品（部分更新）。
     * 边界：非本人（或非学生）抛 ForbiddenException → HTTP 403；
     * 只要 dto 带了 fileId 或 coverFileId，就要重新校验任务是否截止；
     * 普通字段 null=不改；tagIds null=不改、空数组=清空。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, WorkUpdateDTO dto) {
        Work work = workMapper.selectById(id);
        if (work == null) {
            throw new BusinessException("作品不存在");
        }

        // 1. 本人校验：只有学生本人能改自己的作品
        if (!"student".equals(UserContext.role()) || !work.getStudentId().equals(UserContext.userId())) {
            throw new ForbiddenException("无权限");
        }
        if (dto == null) {
            throw new BusinessException("请求参数不能为空");
        }

        // 2. 涉及换文件时，所属任务必须还没截止
        if (dto.getFileId() != null || dto.getCoverFileId() != null) {
            Task task = taskMapper.selectById(work.getTaskId());
            if (task == null) {
                throw new BusinessException("任务不存在");
            }
            if (isClosed(task)) {
                throw new BusinessException("任务已截止，不可更换文件");
            }
        }

        // 3. 普通字段：null 跳过，非 null 覆盖到原记录上
        if (dto.getTitle() != null) {
            String title = dto.getTitle().trim();
            if (title.isEmpty()) {
                throw new BusinessException("标题不能为空");
            }
            if (title.length() > 200) {
                throw new BusinessException("标题不能超过 200 个字符");
            }
            work.setTitle(title);
        }
        if (dto.getDescription() != null) {
            work.setDescription(dto.getDescription());
        }
        if (dto.getCategoryId() != null) {
            if (categoryMapper.selectById(dto.getCategoryId()) == null) {
                throw new BusinessException("分类不存在");
            }
            work.setCategoryId(dto.getCategoryId());
        }
        // 4. 文件字段：传了就校验类型再覆盖
        if (dto.getFileId() != null) {
            requireFileType(dto.getFileId(), "zip", "作品文件不存在或类型不符");
            work.setFileId(dto.getFileId());
        }
        if (dto.getCoverFileId() != null) {
            requireFileType(dto.getCoverFileId(), "image", "封面文件不存在或类型不符");
            work.setCoverFileId(dto.getCoverFileId());
        }
        workMapper.update(work);

        // 5. 标签：null 不动；非 null 先全部删掉，再按需插回（空数组 = 清空）
        if (dto.getTagIds() != null) {
            List<Integer> tagIds = validateTagIds(dto.getTagIds());
            workTagMapper.deleteByWorkId(id);
            if (!tagIds.isEmpty()) {
                workTagMapper.insertBatch(id, tagIds);
            }
        }
    }

    /**
     * 管理员审核流转作品状态（状态机）。
     * 先校验目标状态合法，再查作品，再看「当前状态 → 目标状态」是否在允许表里。
     */
    @Override
    public void changeStatus(Long id, WorkStatusDTO dto) {
        String target = dto == null || dto.getStatus() == null ? null : dto.getStatus().trim();
        if (target == null || !ALL_STATUSES.contains(target)) {
            throw new BusinessException("作品状态非法");
        }
        Work work = workMapper.selectById(id);
        if (work == null) {
            throw new BusinessException("作品不存在");
        }
        Set<String> allowed = STATUS_TRANSITIONS.getOrDefault(work.getStatus(), Set.of());
        if (!allowed.contains(target)) {
            throw new BusinessException("非法状态转换：" + work.getStatus() + " 不可直接变为 " + target);
        }
        workMapper.updateStatus(id, target);
    }

    /**
     * 管理员删除作品。
     * 数据库没有 ON DELETE CASCADE，必须手动按顺序删四张子表再删作品；磁盘文件不删（契约如此）。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        if (workMapper.selectById(id) == null) {
            throw new BusinessException("作品不存在");
        }
        commentMapper.deleteByWorkId(id);
        scoreRecordMapper.deleteByWorkId(id);
        workLikeMapper.deleteByWorkId(id);
        workTagMapper.deleteByWorkId(id);
        workMapper.deleteById(id);
    }

    /**
     * 浏览作品：浏览量 +1。
     * 同一用户对同一作品 1 小时内重复调用不累加，直接返回当前浏览量。
     */
    @Override
    public Integer addView(Long id) {
        if (workMapper.selectById(id) == null) {
            throw new BusinessException("作品不存在");
        }
        String key = UserContext.userId() + ":" + id;
        long now = System.currentTimeMillis();
        Long last = lastViewAt.get(key);
        if (last != null && now - last < VIEW_WINDOW_MS) {
            return currentViewCount(id);
        }
        lastViewAt.put(key, now);
        workMapper.increaseViewCount(id);
        return currentViewCount(id);
    }

    /** 点赞：work_like 插记录 + work.like_count 加 1 必须在同一事务里，返回最新点赞数 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer like(Long id) {
        if (workMapper.selectById(id) == null) {
            throw new BusinessException("作品不存在");
        }
        Long userId = UserContext.userId();
        if (workLikeMapper.selectByWorkAndUser(id, userId) != null) {
            throw new BusinessException("已点赞，请勿重复操作");
        }
        WorkLike like = new WorkLike();
        like.setWorkId(id);
        like.setUserId(userId);
        workLikeMapper.insert(like);
        workMapper.increaseLikeCount(id);
        return currentLikeCount(id);
    }

    /** 取消点赞：work_like 删记录 + work.like_count 减 1 在同一事务里，返回最新点赞数 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer unlike(Long id) {
        if (workMapper.selectById(id) == null) {
            throw new BusinessException("作品不存在");
        }
        Long userId = UserContext.userId();
        if (workLikeMapper.selectByWorkAndUser(id, userId) == null) {
            throw new BusinessException("尚未点赞，无法取消");
        }
        workLikeMapper.deleteByWorkAndUser(id, userId);
        workMapper.decreaseLikeCount(id);
        return currentLikeCount(id);
    }

    // ==================== 私有辅助方法 ====================

    /** 把 WorkVO.tags 补上：查不到时兜成空 List，避免前端拿到 null */
    private void fillTags(WorkVO vo) {
        List<TagVO> tags = workMapper.selectTagsByWorkId(vo.getId());
        vo.setTags(tags == null ? new ArrayList<>() : tags);
    }

    /** 解析 status 参数：空 → 默认 passed+excellent；逗号分隔逐个校验，出现非法状态直接抛错 */
    private List<String> parseStatuses(String status) {
        if (status == null || status.trim().isEmpty()) {
            return DEFAULT_STATUSES;
        }
        Set<String> result = new LinkedHashSet<>();
        for (String part : status.split(",")) {
            String value = part.trim();
            if (value.isEmpty()) {
                continue;
            }
            if (!ALL_STATUSES.contains(value)) {
                throw new BusinessException("作品状态非法");
            }
            result.add(value);
        }
        return result.isEmpty() ? DEFAULT_STATUSES : new ArrayList<>(result);
    }

    /** 解析 tagIds 参数（"1,2" 这种逗号串）→ 去重后的整数列表；空则返回空列表 */
    private List<Integer> parseTagIds(String tagIds) {
        List<Integer> result = new ArrayList<>();
        if (tagIds == null || tagIds.trim().isEmpty()) {
            return result;
        }
        Set<Integer> seen = new LinkedHashSet<>();
        for (String part : tagIds.split(",")) {
            String value = part.trim();
            if (value.isEmpty()) {
                continue;
            }
            try {
                seen.add(Integer.valueOf(value));
            } catch (NumberFormatException e) {
                throw new BusinessException("标签ID格式错误");
            }
        }
        result.addAll(seen);
        return result;
    }

    /** 校验 tagIds 里每个标签都存在（去重后返回）；不存在抛「标签不存在」 */
    private List<Integer> validateTagIds(List<Integer> input) {
        List<Integer> result = new ArrayList<>();
        if (input == null || input.isEmpty()) {
            return result;
        }
        Set<Integer> seen = new HashSet<>();
        for (Integer tagId : input) {
            if (tagId == null || tagMapper.selectById(tagId) == null) {
                throw new BusinessException("标签不存在");
            }
            if (seen.add(tagId)) {
                result.add(tagId);
            }
        }
        return result;
    }

    /** 校验文件存在且类型匹配（fileId 不存在、或 type 不符都抛业务异常） */
    private void requireFileType(String fileId, String expectedType, String message) {
        FileMeta meta = fileId == null ? null : fileMetaMapper.selectById(fileId);
        if (meta == null || !expectedType.equals(meta.getType())) {
            throw new BusinessException(message);
        }
    }

    /** 任务存在且未截止，否则抛「任务不存在」/「任务已截止，不可提交」 */
    private void requireOpenTask(Long taskId) {
        Task task = taskId == null ? null : taskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }
        if (isClosed(task)) {
            throw new BusinessException("任务已截止，不可提交");
        }
    }

    /** 任务是否已截止：状态为 closed，或 deadline 已经过了 */
    private boolean isClosed(Task task) {
        return "closed".equals(task.getStatus())
                || (task.getDeadline() != null && task.getDeadline().isBefore(LocalDateTime.now()));
    }

    /** 空字符串 / 纯空白统一转成 null（封面这类可选字符串字段用） */
    private String blankToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private Integer currentViewCount(Long id) {
        Integer count = workMapper.selectViewCount(id);
        return count == null ? 0 : count;
    }

    private Integer currentLikeCount(Long id) {
        Integer count = workMapper.selectLikeCount(id);
        return count == null ? 0 : count;
    }
}
