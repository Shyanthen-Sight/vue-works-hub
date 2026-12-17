package com.tieedenn.backend.service;

import com.tieedenn.backend.vo.FileUploadResultVO;
import com.tieedenn.backend.vo.PreviewInfoVO;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * 文件模块业务接口。
 */
public interface FileService {

    /** 上传文件：校验类型/大小/内容 → 覆盖旧文件 → 写入磁盘 → 保存元数据 → 返回结果 */
    FileUploadResultVO upload(MultipartFile file, String type, Long taskId);

    /** 下载文件：查询元数据、校验路径后把文件内容写入响应流（文件不存在时直接 404） */
    void download(String fileId, HttpServletResponse response) throws IOException;

    /** 预览 zip：解压到 preview/{fileId}（有缓存），返回入口页地址 */
    PreviewInfoVO preview(String fileId);

    /** 删除文件：被作品引用时拒绝，否则删除磁盘文件与元数据 */
    void delete(String fileId);
}
