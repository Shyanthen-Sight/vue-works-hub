package com.tieedenn.backend.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 服务器资源对象
 */
@Data
public class ResourceItemVO {

    /** 资源标识 */
    private String id;

    /** 展示名称 */
    private String name;

    /** document / image / video / archive / other */
    private String type;

    /** 后端代理后的地址 */
    private String url;

    /** 字节数 */
    private Long size;

    /** 资源说明 */
    private String description;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
}
