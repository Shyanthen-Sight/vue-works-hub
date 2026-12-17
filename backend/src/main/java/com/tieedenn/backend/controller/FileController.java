package com.tieedenn.backend.controller;

import com.tieedenn.backend.common.Result;
import com.tieedenn.backend.security.RequireRole;
import com.tieedenn.backend.service.FileService;
import com.tieedenn.backend.vo.FileUploadResultVO;
import com.tieedenn.backend.vo.PreviewInfoVO;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * 文件模块接口：上传、下载、预览、删除。
 * 统一前缀 /api/files，业务逻辑全部委托给 FileService。
 */
@RestController
@RequestMapping("/api/files")
public class FileController {

    private final FileService fileService;

    public FileController(FileService fileService) {
        this.fileService = fileService;
    }

    /**
     * 学生上传 zip 或图片。
     * 注意：三个参数名 file / type / taskId 必须和前端 multipart 表单字段一致。
     *
     * @param file   上传的文件（表单字段名 file）
     * @param type   上传类型，只能是 zip 或 image
     * @param taskId 所属任务 id
     * @return 含 fileId、文件名、大小、类型、任务 id 的结果对象
     */
    @PostMapping("/upload")
    @RequireRole("student")   // 只有学生能上传；管理员精确匹配不到这个角色，会 403
    public Result<FileUploadResultVO> upload(@RequestParam("file") MultipartFile file,
                                             @RequestParam String type,
                                             @RequestParam Long taskId) {
        return Result.success(fileService.upload(file, type, taskId));
    }

    /**
     * 下载原始文件。
     * 返回 void、直接写 HttpServletResponse，所以不走 Result 包装；
     * 文件不存在时 Service 会把状态码设为 404 并直接返回。
     */
    @GetMapping("/download")
    public void download(@RequestParam String fileId, HttpServletResponse response) throws IOException {
        fileService.download(fileId, response);
    }

    /**
     * 获取 zip 作品预览信息（入口页地址、sandbox、有效期）。
     * 登录即可访问，不限制角色。
     */
    @GetMapping("/preview")
    public Result<PreviewInfoVO> preview(@RequestParam String fileId) {
        return Result.success(fileService.preview(fileId));
    }

    /**
     * 管理员删除文件：被作品引用时拒绝删除。
     */
    @DeleteMapping("/{fileId}")
    @RequireRole("admin")
    public Result<Void> delete(@PathVariable String fileId) {
        fileService.delete(fileId);
        return Result.success();
    }
}
