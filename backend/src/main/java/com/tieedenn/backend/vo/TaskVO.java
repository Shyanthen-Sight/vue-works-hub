package com.tieedenn.backend.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TaskVO {

    /** 任务 ID */
    private Long id;

    /** 标题 */
    private String title;

    /** 作业要求 */
    private String description;

    /** 截止时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime deadline;

    /** 布置人 ID */
    private Long creatorId;

    /** 布置人姓名 */
    private String creatorName;

    /** 默认分类 */
    private Integer categoryId;

    /** open / closed */
    private String status;

    /** 已提交作品数 */
    private Integer workCount;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
