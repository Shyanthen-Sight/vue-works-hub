package com.tieedenn.backend.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.List;
import java.time.LocalDateTime;

/**
 * 作品对象
 */
@Data
public class WorkVO {

    /** 作品 ID */
    private Long id;

    /** 所属任务 */
    private Integer taskId;

    /** 任务标题冗余字段 */
    private String taskTitle;

    /** 作品标题 */
    private String title;

    /** 作品简介 */
    private String description;

    /** 封面文件 ID */
    private String coverFileId;

    /** zip 文件 ID */
    private String fileId;

    /** pending / passed / excellent / offline */
    private String status;

    /** 作者 ID */
    private Long studentId;

    /** 作者姓名 */
    private String studentName;

    /** 分类 ID */
    private Integer categoryId;

    /** 标签列表 */
    private List<TagVO> tags;

    /** 平均分 */
    private Double avgScore;

    /** 浏览量 */
    private Integer viewCount;

    /** 点赞数 */
    private Integer likeCount;

    /** 当前用户是否已点赞 */
    private Boolean liked;

    /** 提交时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
