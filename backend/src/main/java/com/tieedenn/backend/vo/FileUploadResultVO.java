package com.tieedenn.backend.vo;

import lombok.Data;

/**
 * 上传结果对象
 */
@Data
public class FileUploadResultVO {

    /** 文件标识 */
    private String fileId;

    /** 原始文件名 */
    private String fileName;

    /** 字节数 */
    private Long size;

    /** zip / image */
    private String type;

    /** 所属任务 */
    private Integer taskId;
}
