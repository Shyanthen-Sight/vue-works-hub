package com.tieedenn.backend.service.impl;

import com.tieedenn.backend.common.BusinessException;
import com.tieedenn.backend.entity.FileMeta;
import com.tieedenn.backend.entity.Task;
import com.tieedenn.backend.mapper.FileMetaMapper;
import com.tieedenn.backend.mapper.TaskMapper;
import com.tieedenn.backend.security.UserContext;
import com.tieedenn.backend.service.FileService;
import com.tieedenn.backend.vo.FileUploadResultVO;
import com.tieedenn.backend.vo.PreviewInfoVO;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Comparator;
import java.util.UUID;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * 文件模块实现：负责文件内容校验、磁盘读写和 file_meta 元数据维护。
 * 磁盘根目录来自 application.yml 的 file.upload-path，所有落盘路径都基于 baseDir()。
 */
@Service
public class FileServiceImpl implements FileService {

    /** zip 大小上限 50MB */
    private static final long ZIP_MAX_SIZE = 50L * 1024 * 1024;
    /** 图片大小上限 5MB */
    private static final long IMAGE_MAX_SIZE = 5L * 1024 * 1024;
    /** 预览解压时允许的最大条目数，防止压缩包炸弹 */
    private static final int MAX_ENTRIES = 2000;
    /** 预览解压后允许的总字节上限 200MB */
    private static final long MAX_UNZIPPED_SIZE = 200L * 1024 * 1024;

    private final FileMetaMapper fileMetaMapper;
    private final TaskMapper taskMapper;

    /** 上传根目录，配置值如 ./upload/ */
    @Value("${file.upload-path}")
    private String uploadPath;

    public FileServiceImpl(FileMetaMapper fileMetaMapper, TaskMapper taskMapper) {
        this.fileMetaMapper = fileMetaMapper;
        this.taskMapper = taskMapper;
    }

    /**
     * 上传文件。
     * 流程：校验 type → 校验非空 → 校验任务存在且未截止 → 校验大小 → 校验文件内容 → 覆盖旧文件 → 落盘 → 写元数据。
     */
    @Override
    public FileUploadResultVO upload(MultipartFile file, String type, Long taskId) {
        // 1. 类型只能是 zip 或 image
        if (!"zip".equals(type) && !"image".equals(type)) {
            throw new BusinessException("上传类型只能是 zip 或 image");
        }
        // 2. 空文件直接拒绝
        if (file == null || file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }
        // 2.5 原始文件名长度校验：file_name 是 VARCHAR(255)，在落盘前拦下，避免写完磁盘才抛数据库异常
        String originalName = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().trim();
        if (originalName.length() > 255) {
            throw new BusinessException("文件名不能超过 255 个字符");
        }
        // 3. 任务必须存在且未截止（已 closed 或超过 deadline 都算截止）
        requireOpenTask(taskId);

        // 4. 按类型限制大小
        long limit = "zip".equals(type) ? ZIP_MAX_SIZE : IMAGE_MAX_SIZE;
        if (file.getSize() > limit) {
            throw new BusinessException("文件大小超过限制");
        }

        // 5. 校验文件内容（看魔数/能否解压，不信任文件名后缀），同时确定落盘扩展名
        String ext;
        if ("zip".equals(type)) {
            validateZip(file);
            ext = "zip";
        } else {
            ext = detectImageExt(file);
        }

        // 当前登录学生 id，作为上传人
        Long userId = UserContext.userId();

        // 6. 覆盖语义：同一学生、同一任务、同一类型只保留一份，先删旧文件与旧记录
        FileMeta old = fileMetaMapper.selectLatest(taskId, userId, type);
        if (old != null) {
            Path oldPath = baseDir().resolve(old.getFilePath()).normalize();
            // 旧路径必须在根目录内才允许删，避免异常数据误删其他文件
            if (oldPath.startsWith(baseDir())) {
                deleteQuietly(oldPath);
            }
            fileMetaMapper.deleteById(old.getFileId());
        }

        // 7. 生成文件标识 f_ + 8 位十六进制，相对路径按 类型/任务id/ 分目录存放
        String fileId = "f_" + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        String relativePath = type + "/" + taskId + "/" + fileId + "." + ext;
        Path base = baseDir();
        Path target = base.resolve(relativePath).normalize();
        if (!target.startsWith(base)) {
            throw new BusinessException("文件路径非法");
        }

        // 8. 写入磁盘（目录不存在先创建）
        try {
            Files.createDirectories(target.getParent());
            file.transferTo(target);
        } catch (IOException e) {
            throw new BusinessException("文件保存失败");
        }

        // 9. 写元数据；原始文件名为空时兜底成 fileId.扩展名
        FileMeta meta = new FileMeta();
        meta.setFileId(fileId);
        meta.setFileName(originalName.isEmpty() ? fileId + "." + ext : originalName);
        meta.setFilePath(relativePath);
        meta.setSize(file.getSize());
        meta.setType(type);
        meta.setTaskId(taskId);
        meta.setUploaderId(userId);
        fileMetaMapper.insert(meta);

        // 10. 组装返回给前端的 VO
        FileUploadResultVO vo = new FileUploadResultVO();
        vo.setFileId(fileId);
        vo.setFileName(meta.getFileName());
        vo.setSize(meta.getSize());
        vo.setType(type);
        vo.setTaskId(taskId);
        return vo;
    }

    /**
     * 下载文件。
     * 不返回 Result：任何“找不到”的情况都直接把响应状态设为 404 后结束；
     * 正常情况写 Content-Type、Content-Disposition（中文名 URL 编码）、Content-Length，再拷贝流。
     */
    @Override
    public void download(String fileId, HttpServletResponse response) throws IOException {
        FileMeta meta = fileMetaMapper.selectById(fileId);
        if (meta == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        Path base = baseDir();
        // 路径穿越校验：解析后的真实路径必须仍在 upload 根目录内
        Path path = base.resolve(meta.getFilePath()).normalize();
        if (!path.startsWith(base) || !Files.isRegularFile(path)) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        // 中文文件名直接放响应头会乱码，用 UTF-8 编码后放进 filename*=UTF-8''，空格编码成 %20
        String rawName = meta.getFileName() == null ? fileId : meta.getFileName();
        String encodedName = URLEncoder.encode(rawName, StandardCharsets.UTF_8).replace("+", "%20");

        response.setContentType(contentType(meta));
        response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + encodedName);
        response.setContentLengthLong(Files.size(path));
        Files.copy(path, response.getOutputStream());
        response.flushBuffer();
    }

    /**
     * 预览 zip：解压到 upload/preview/{fileId}/，返回入口页地址、sandbox、有效期 3600 秒。
     * 预览目录已存在直接复用（缓存）；非 zip 文件不允许预览。
     */
    @Override
    public PreviewInfoVO preview(String fileId) {
        // 1. 元数据检查
        FileMeta meta = fileMetaMapper.selectById(fileId);
        if (meta == null) {
            throw new BusinessException("文件不存在");
        }
        if (!"zip".equals(meta.getType())) {
            throw new BusinessException("仅作品压缩包支持预览");
        }
        // 2. 磁盘上的 zip 必须存在且路径合法
        Path base = baseDir();
        Path zipPath = base.resolve(meta.getFilePath()).normalize();
        if (!zipPath.startsWith(base) || !Files.isRegularFile(zipPath)) {
            throw new BusinessException("文件不存在");
        }

        // 3. 预览目录固定为 upload/preview/{fileId}，同样校验在 preview 根目录内
        Path previewRoot = base.resolve("preview").normalize();
        Path previewDir = previewRoot.resolve(fileId).normalize();
        if (!previewDir.startsWith(previewRoot)) {
            throw new BusinessException("文件不存在");
        }

        // 4. 已解压过就直接找入口页，否则解压并返回入口页相对路径
        String entryRel;
        if (Files.isDirectory(previewDir)) {
            entryRel = findEntry(previewDir);
            if (entryRel == null) {
                throw new BusinessException("压缩包内未找到可预览的页面");
            }
        } else {
            entryRel = extractZip(zipPath, previewDir);
        }

        // 5. entryUrl 对应静态资源映射 /preview/**，由 WebMvcConfig 指向 upload/preview/
        PreviewInfoVO vo = new PreviewInfoVO();
        vo.setEntryUrl("/preview/" + fileId + "/" + entryRel);
        vo.setSandbox(true);      // 前端 iframe 需要加 sandbox 属性
        vo.setExpiresIn(3600);
        return vo;
    }

    /**
     * 管理员删除文件：先查存在、再查是否被作品引用，最后删磁盘文件 + 预览缓存 + 元数据。
     */
    @Override
    public void delete(String fileId) {
        FileMeta meta = fileMetaMapper.selectById(fileId);
        if (meta == null) {
            throw new BusinessException("文件不存在");
        }
        if (fileMetaMapper.countWorkRef(fileId) > 0) {
            throw new BusinessException("文件已被作品引用，不可删除");
        }

        // 删原始文件（路径合法才删，文件不存在也忽略）
        Path base = baseDir();
        Path path = base.resolve(meta.getFilePath()).normalize();
        if (path.startsWith(base)) {
            deleteQuietly(path);
        }
        // 顺带清掉该文件的预览解压缓存
        Path previewDir = base.resolve("preview").resolve(fileId).normalize();
        if (previewDir.startsWith(base.resolve("preview").normalize())) {
            deleteRecursively(previewDir);
        }
        fileMetaMapper.deleteById(fileId);
    }

    /** 上传根目录的绝对规范路径；所有磁盘路径都以它为基准 */
    private Path baseDir() {
        return Paths.get(uploadPath).toAbsolutePath().normalize();
    }

    /** 校验任务存在且未截止：状态 closed 或 deadline 早于当前时间都抛“任务已截止” */
    private void requireOpenTask(Long taskId) {
        if (taskId == null) {
            throw new BusinessException("任务不存在");
        }
        Task task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }
        if ("closed".equals(task.getStatus())) {
            throw new BusinessException("任务已截止");
        }
        if (task.getDeadline() != null && task.getDeadline().isBefore(LocalDateTime.now())) {
            throw new BusinessException("任务已截止");
        }
    }

    /** 校验 zip：前 4 字节必须是 PK\x03\x04，并且能真正读出一个条目和内容 */
    private void validateZip(MultipartFile file) {
        byte[] head = readHead(file, 4);
        boolean magicOk = head.length >= 4
                && (head[0] & 0xFF) == 0x50 && (head[1] & 0xFF) == 0x4B
                && (head[2] & 0xFF) == 0x03 && (head[3] & 0xFF) == 0x04;
        if (!magicOk) {
            throw new BusinessException("文件不是有效的 zip 压缩包");
        }
        try (ZipInputStream zis = new ZipInputStream(file.getInputStream())) {
            ZipEntry entry = zis.getNextEntry();
            if (entry == null) {
                throw new BusinessException("文件不是有效的 zip 压缩包");
            }
            byte[] buf = new byte[1024];
            // 读一点内容，确认压缩数据本身能解开，而不只是文件头像 zip
            while (zis.read(buf) > 0) {
                // 丢弃内容，只做校验
            }
        } catch (IOException e) {
            throw new BusinessException("文件不是有效的 zip 压缩包");
        }
    }

    /** 根据文件头判断图片真实格式，返回扩展名 jpg/png/webp；都不是抛异常 */
    private String detectImageExt(MultipartFile file) {
        byte[] head = readHead(file, 12);
        // JPEG: FF D8 FF
        if (head.length >= 3
                && (head[0] & 0xFF) == 0xFF && (head[1] & 0xFF) == 0xD8 && (head[2] & 0xFF) == 0xFF) {
            return "jpg";
        }
        // PNG: 89 50 4E 47
        if (head.length >= 4
                && (head[0] & 0xFF) == 0x89 && (head[1] & 0xFF) == 0x50
                && (head[2] & 0xFF) == 0x4E && (head[3] & 0xFF) == 0x47) {
            return "png";
        }
        // WEBP: 前 4 字节 RIFF，第 8~11 字节 WEBP
        if (head.length >= 12
                && (head[0] & 0xFF) == 'R' && (head[1] & 0xFF) == 'I'
                && (head[2] & 0xFF) == 'F' && (head[3] & 0xFF) == 'F'
                && (head[8] & 0xFF) == 'W' && (head[9] & 0xFF) == 'E'
                && (head[10] & 0xFF) == 'B' && (head[11] & 0xFF) == 'P') {
            return "webp";
        }
        throw new BusinessException("仅支持 jpg / png / webp 图片");
    }

    /** 读取文件头部最多 len 个字节；文件比 len 短就返回实际读到的部分 */
    private byte[] readHead(MultipartFile file, int len) {
        byte[] buf = new byte[len];
        try (InputStream in = file.getInputStream()) {
            int read = 0;
            while (read < len) {
                int n = in.read(buf, read, len - read);
                if (n < 0) {
                    break;
                }
                read += n;
            }
            return read == len ? buf : Arrays.copyOf(buf, read);
        } catch (IOException e) {
            throw new BusinessException("文件读取失败");
        }
    }

    /**
     * 解压 zip 到 previewDir，并返回入口页的相对路径。
     * 安全限制：单条目路径不能跳出 previewDir（防 zip slip）、条目数 ≤ 2000、解压总量 ≤ 200MB；
     * 任何失败都会先清理已解压的临时目录再抛异常。
     */
    private String extractZip(Path zipPath, Path previewDir) {
        try (ZipInputStream zis = new ZipInputStream(Files.newInputStream(zipPath))) {
            ZipEntry entry;
            int count = 0;
            long total = 0;
            byte[] buf = new byte[8192];
            while ((entry = zis.getNextEntry()) != null) {
                count++;
                if (count > MAX_ENTRIES) {
                    throw new BusinessException("压缩包内容过大，无法预览");
                }
                if (entry.isDirectory()) {
                    continue;
                }
                // 防 zip slip：条目名可能包含 ../，归一化后必须仍在预览目录内
                Path target = previewDir.resolve(entry.getName()).normalize();
                if (!target.startsWith(previewDir)) {
                    throw new BusinessException("压缩包内路径非法");
                }
                Files.createDirectories(target.getParent());
                try (OutputStream out = Files.newOutputStream(target)) {
                    int n;
                    while ((n = zis.read(buf)) > 0) {
                        total += n;
                        if (total > MAX_UNZIPPED_SIZE) {
                            throw new BusinessException("压缩包内容过大，无法预览");
                        }
                        out.write(buf, 0, n);
                    }
                }
            }
        } catch (BusinessException e) {
            deleteRecursively(previewDir);
            throw e;
        } catch (IOException e) {
            deleteRecursively(previewDir);
            throw new BusinessException("压缩包解析失败");
        }

        String entryRel = findEntry(previewDir);
        if (entryRel == null) {
            deleteRecursively(previewDir);
            throw new BusinessException("压缩包内未找到可预览的页面");
        }
        return entryRel;
    }

    /** 找入口页：优先根目录 index.html，否则第一个 .html（按路径排序），返回相对 previewDir 的路径 */
    private String findEntry(Path previewDir) {
        if (Files.isRegularFile(previewDir.resolve("index.html"))) {
            return "index.html";
        }
        try (Stream<Path> stream = Files.walk(previewDir)) {
            return stream.filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().toLowerCase().endsWith(".html"))
                    .sorted()
                    .map(p -> previewDir.relativize(p).toString().replace('\\', '/'))
                    .findFirst()
                    .orElse(null);
        } catch (IOException e) {
            return null;
        }
    }

    /** 按文件扩展名/类型推断下载时的 Content-Type */
    private String contentType(FileMeta meta) {
        String path = meta.getFilePath() == null ? "" : meta.getFilePath().toLowerCase();
        if ("zip".equals(meta.getType()) || path.endsWith(".zip")) {
            return "application/zip";
        }
        if (path.endsWith(".jpg") || path.endsWith(".jpeg")) {
            return "image/jpeg";
        }
        if (path.endsWith(".png")) {
            return "image/png";
        }
        if (path.endsWith(".webp")) {
            return "image/webp";
        }
        return "application/octet-stream";
    }

    /** 删单个文件，失败（如文件本就不存在）不抛异常 */
    private void deleteQuietly(Path path) {
        try {
            Files.deleteIfExists(path);
        } catch (IOException ignored) {
        }
    }

    /** 递归删目录：先按路径逆序排（先删子文件再删目录），不存在直接返回 */
    private void deleteRecursively(Path dir) {
        if (dir == null || !Files.exists(dir)) {
            return;
        }
        try (Stream<Path> stream = Files.walk(dir)) {
            stream.sorted(Comparator.reverseOrder()).forEach(p -> {
                try {
                    Files.deleteIfExists(p);
                } catch (IOException ignored) {
                }
            });
        } catch (IOException ignored) {
        }
    }
}
