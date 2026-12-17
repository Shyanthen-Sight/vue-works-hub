-- ============================================================
-- Vue-Works-Hub 后端初始化脚本
-- 位置：backend/src/main/resources/db/init.sql
-- 执行：mysql -u vwh -p < init.sql   （需先由管理员执行下面的建库语句）
-- 说明：建库语句注释掉了，因为 vwh 没有全局 CREATE 权限，建库请用 root 执行一次：
--   CREATE DATABASE IF NOT EXISTS vue_works_hub DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
-- 本脚本只负责建表与灌初始数据，可重复执行（表用 IF NOT EXISTS，数据用 INSERT IGNORE）。
-- ============================================================

USE vue_works_hub;

-- 1. 用户表（学生与老师/助教共用）
CREATE TABLE IF NOT EXISTS sys_user (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username    VARCHAR(50)  NOT NULL COMMENT '登录账号：学号/工号',
    password    VARCHAR(100) NOT NULL COMMENT 'BCrypt 密文',
    real_name   VARCHAR(50)  NOT NULL COMMENT '真实姓名',
    role        VARCHAR(20)  NOT NULL DEFAULT 'student' COMMENT 'student/admin',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '用户表';

-- 2. 作业任务表
CREATE TABLE IF NOT EXISTS task (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    title       VARCHAR(200) NOT NULL COMMENT '任务标题',
    description TEXT         NULL COMMENT '作业要求',
    deadline    DATETIME     NULL COMMENT '截止时间',
    creator_id  BIGINT       NULL COMMENT '布置人用户ID',
    category_id BIGINT       NULL COMMENT '默认分类ID',
    status      VARCHAR(20)  NOT NULL DEFAULT 'open' COMMENT 'open/closed',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_creator (creator_id),
    KEY idx_deadline (deadline)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '作业任务表';

-- 3. 作品表
CREATE TABLE IF NOT EXISTS work (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    task_id       BIGINT       NOT NULL COMMENT '所属任务ID',
    title         VARCHAR(200) NOT NULL COMMENT '作品标题',
    description   TEXT         NULL COMMENT '作品简介',
    cover_file_id VARCHAR(64)  NULL COMMENT '封面图文件ID',
    file_id       VARCHAR(64)  NULL COMMENT '作品压缩包文件ID',
    status        VARCHAR(20)  NOT NULL DEFAULT 'pending' COMMENT 'pending/passed/excellent/offline',
    student_id    BIGINT       NOT NULL COMMENT '提交学生ID',
    category_id   BIGINT       NULL COMMENT '分类ID',
    avg_score     DOUBLE       NOT NULL DEFAULT 0 COMMENT '评分均值',
    view_count    INT          NOT NULL DEFAULT 0 COMMENT '浏览量',
    like_count    INT          NOT NULL DEFAULT 0 COMMENT '点赞数',
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
    PRIMARY KEY (id),
    KEY idx_task (task_id),
    KEY idx_student (student_id),
    KEY idx_status (status),
    KEY idx_category (category_id),
    UNIQUE KEY uk_student_task (student_id, task_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '作品表';

-- 4. 作品-标签关联表
CREATE TABLE IF NOT EXISTS work_tag (
    id      BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    work_id BIGINT NOT NULL COMMENT '作品ID',
    tag_id  INT    NOT NULL COMMENT '标签ID',
    PRIMARY KEY (id),
    UNIQUE KEY uk_work_tag (work_id, tag_id),
    KEY idx_tag (tag_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '作品标签关联表';

-- 5. 点赞表
CREATE TABLE IF NOT EXISTS work_like (
    id          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
    work_id     BIGINT   NOT NULL COMMENT '作品ID',
    user_id     BIGINT   NOT NULL COMMENT '点赞用户ID',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_work_user (work_id, user_id),
    KEY idx_user (user_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '点赞表';

-- 6. 评论表
CREATE TABLE IF NOT EXISTS comment (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    work_id     BIGINT       NOT NULL COMMENT '作品ID',
    user_id     BIGINT       NOT NULL COMMENT '评论人ID',
    content     VARCHAR(500) NOT NULL COMMENT '评论内容',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评论时间',
    PRIMARY KEY (id),
    KEY idx_work (work_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '评论表';

-- 7. 分类表（支持两级）
CREATE TABLE IF NOT EXISTS category (
    id        BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    name      VARCHAR(50) NOT NULL COMMENT '分类名称',
    parent_id BIGINT      NOT NULL DEFAULT 0 COMMENT '父分类ID，0为顶级',
    sort      INT         NOT NULL DEFAULT 0 COMMENT '同级排序',
    PRIMARY KEY (id),
    KEY idx_parent (parent_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '分类表';

-- 8. 标签表
CREATE TABLE IF NOT EXISTS tag (
    id   INT         NOT NULL AUTO_INCREMENT COMMENT '主键',
    name VARCHAR(50) NOT NULL COMMENT '标签名称，全局唯一',
    PRIMARY KEY (id),
    UNIQUE KEY uk_name (name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '标签表';

-- 9. 评分表（四维，每人每作品一条）
CREATE TABLE IF NOT EXISTS score_record (
    id           BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
    work_id      BIGINT   NOT NULL COMMENT '作品ID',
    rater_id     BIGINT   NOT NULL COMMENT '评分人ID',
    ui_ux        INT      NOT NULL COMMENT '界面与交互 1-5',
    code_quality INT      NOT NULL COMMENT '代码质量 1-5',
    completeness INT      NOT NULL COMMENT '完成度 1-5',
    innovation   INT      NOT NULL COMMENT '创新性 1-5',
    avg_score    DOUBLE   NOT NULL DEFAULT 0 COMMENT '四维均值',
    create_time  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评分时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_work_rater (work_id, rater_id),
    KEY idx_rater (rater_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '评分表';

-- 10. 文件元数据表
CREATE TABLE IF NOT EXISTS file_meta (
    file_id     VARCHAR(64)  NOT NULL COMMENT '文件标识 f_ 前缀',
    file_name   VARCHAR(255) NOT NULL COMMENT '原始文件名',
    file_path   VARCHAR(500) NOT NULL COMMENT '服务器存储相对路径',
    `size`      BIGINT       NOT NULL DEFAULT 0 COMMENT '字节数',
    `type`      VARCHAR(20)  NOT NULL DEFAULT 'zip' COMMENT 'zip/image',
    task_id     BIGINT       NULL COMMENT '所属任务ID',
    uploader_id BIGINT       NULL COMMENT '上传人ID',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
    PRIMARY KEY (file_id),
    KEY idx_task (task_id),
    KEY idx_uploader (uploader_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '文件元数据表';

-- ============================================================
-- 初始数据
-- 密码规则（见接口文档 1.2）：账号后 6 位，库中以 BCrypt 存储
--   900001 -> 900001（老师）    900002 -> 900002（助教）
--   20210101 -> 210101（学生）  20210102 -> 210102
--   20210103 -> 210103（学生）
-- ============================================================
INSERT IGNORE INTO sys_user (id, username, password, real_name, role) VALUES
(1, '900001',   '$2a$10$UN6kcL6q.Kqtm3zXy3oOOOTxbXM8ohUwz4W5qUYa2Yjxlt0k94TPG', '张明',   'admin'),
(2, '900002',   '$2a$10$UN6kcL6q.Kqtm3zXy3oOOOTxbXM8ohUwz4W5qUYa2Yjxlt0k94TPG', '李静',   'admin'),
(3, '20210101', '$2a$10$WIzSjDiSl6CMF9nsCBMDn.L69l44nDe5XjqKPlNHG/2qyfAZTRylK', '王小明', 'student'),
(4, '20210102', '$2a$10$Gi8Dkv6KmWS3D9fDqB0JF.sKyfZUARDYJfh19YkjKyFNKEAhtzRe6', '李小红', 'student'),
(5, '20210103', '$2a$10$b4X./yOrcGbQgGZwqtEAGe.phHC8gTgOfyZPd3c/IjIqhRKmtUx7q', '赵小刚', 'student');

INSERT IGNORE INTO category (id, name, parent_id, sort) VALUES
(1, 'Web 应用', 0, 1),
(2, '移动应用', 0, 2),
(3, '数据可视化', 0, 3),
(4, '人工智能', 0, 4),
(5, '前端', 1, 1),
(6, '后端', 1, 2);

INSERT IGNORE INTO tag (id, name) VALUES
(1, 'Vue'), (2, 'Spring Boot'), (3, 'MySQL'), (4, 'ECharts'), (5, 'Python');

INSERT IGNORE INTO task (id, title, description, deadline, creator_id, category_id, status) VALUES
(1, '期中作品提交', '提交一个完整可运行的 Web 作品，压缩包内附 README 说明运行方式。', '2026-12-31 23:59:59', 1, 1, 'open'),
(2, '数据可视化专题', '使用任意可视化库完成一个真实数据集的分析展示。', '2027-01-15 23:59:59', 1, 3, 'open');
