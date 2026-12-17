package com.tieedenn.backend.mapper;

import com.tieedenn.backend.entity.FileMeta;
import org.apache.ibatis.annotations.Param;

/**
 * file_meta 表的数据访问接口，SQL 写在 resources/mapper/FileMetaMapper.xml。
 */
public interface FileMetaMapper {

    /** 按 fileId 查询文件元数据（下载、预览、删除时用） */
    FileMeta selectById(String fileId);

    /** 查询某学生、某任务、某类型最新的一条记录（上传时判断是否需要覆盖旧文件） */
    FileMeta selectLatest(@Param("taskId") Long taskId,
                          @Param("uploaderId") Long uploaderId,
                          @Param("type") String type);

    /** 统计引用该文件的作品数：work.file_id 或 work.cover_file_id 任一指向它都算 */
    int countWorkRef(String fileId);

    /** 新增文件元数据（fileId 由 Service 生成，不是自增主键） */
    int insert(FileMeta meta);

    /** 按 fileId 删除元数据 */
    int deleteById(String fileId);
}
