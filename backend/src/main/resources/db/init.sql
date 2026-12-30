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
-- 密码规则（见接口文档 1.2）：初始密码 = 账号后 6 位，库中以 BCrypt 存储（每人独立加盐，不能共用一条 hash）
--   管理员：900001 -> 900001（张明，老师）   900002 -> 900002（李静，助教）
--   学生  ：25计科1班共 62 人，学号 250223101101 ~ 250223101162，密码 = 学号后 6 位（如 250223101101 -> 101101）
-- ============================================================

-- 清理旧版脚本里的 3 个占位学生账号（若库是旧脚本初始化过的，重跑本脚本时会一并删掉）
DELETE FROM sys_user WHERE role = 'student' AND username IN ('20210101', '20210102', '20210103');

INSERT IGNORE INTO sys_user (id, username, password, real_name, role) VALUES
(1, '900001', '$2a$10$UN6kcL6q.Kqtm3zXy3oOOOTxbXM8ohUwz4W5qUYa2Yjxlt0k94TPG', '张明', 'admin'),
(2, '900002', '$2a$10$GSAFISXI/C7NsudD7A5Heu/NIGficxKTiZgdLYCJbhEGVtAS6IyY6', '李静', 'admin');

-- 25计科1班学生名单（62 人，与班级名单表逐条一致）
INSERT IGNORE INTO sys_user (id, username, password, real_name, role) VALUES
(6, '250223101101', '$2a$10$38.qPUUk9NCi5lK2kzxbG.BLlzWHNI.0hkdPgzt5r75LKe0RtHw7m', '柏佳亨', 'student'),
(7, '250223101102', '$2a$10$aTTcNXL2U55Xgj9x8KGPou.BZmtvqH0jc10t4LbgHkEhzh7ahLiVi', '陈鸿钰', 'student'),
(8, '250223101103', '$2a$10$qh3Ma.MRWAwjdUvXqx4k4ODRBGEXeI5ta/v21beX0zu46hosAs/bi', '陈丽晴', 'student'),
(9, '250223101104', '$2a$10$2mIRNQqBS.9ZRSSHmUVc8.KYXrWgAfjP0k5yks64Tye7iSy.OxytO', '陈薪宇', 'student'),
(10, '250223101105', '$2a$10$XH9NWIPac/m0BNC6bJQWIOh.4nNvru0XYgsh9zM5Na2CSARL4zqYK', '陈籽李', 'student'),
(11, '250223101106', '$2a$10$inxNzEBrrv8FGu9G2lXvf.7R7i0.Qz4B5TI0ZrawZNl2z1fsfxKuq', '邓捷', 'student'),
(12, '250223101107', '$2a$10$Uppa6dR9o4Bv2NRZdxW8TOl4j7R7O.IFZuL7EVxdXQrarOkAjlvxi', '邓娜娜', 'student'),
(13, '250223101108', '$2a$10$nkr.Qdc.8hMNlp8Mp7IuCOPKw/1q0ZW4ADs6uvkoffhoZ07P2lZg6', '董胜男', 'student'),
(14, '250223101109', '$2a$10$dq0nnnRkNHJrNJCq.oun.ukL8OlLGU9QmfC01D6lpd4XMeCXamb0e', '范词豪', 'student'),
(15, '250223101110', '$2a$10$/JDj9aernsqug/6kzUxMc.jcvIwt9qAeL/aDqDcGlRcfhI8D0jJKS', '范开麒', 'student'),
(16, '250223101111', '$2a$10$u1.NInnqCDxb5Z.8l3OeMuBQAJXfV.UA4lQXLYH9vo/Vfs2rRO0Di', '方浩', 'student'),
(17, '250223101112', '$2a$10$PwwAzItv6joMQF/MWb9N9OU151KPk/7LBF7Zk5UKYYxOjj25LW1BO', '龚昌杰', 'student'),
(18, '250223101113', '$2a$10$hwkNkAg08ffxYR6BirI9cOhwGJEKS15NgW9UFEwtmPOpf/D.dWVW.', '龚治瑞', 'student'),
(19, '250223101114', '$2a$10$MEPu7r31Rprb5W6NVIaDau2EqWlEAgK9JZrVQFEMAWldqn7R8aFYm', '郭川源', 'student'),
(20, '250223101115', '$2a$10$4uH/QnuSZ5DvjmNZ44cJTe/EuEHstYyA0lggNpL71Nv5PF4wp/HGi', '何有涛', 'student'),
(21, '250223101116', '$2a$10$vSzwu9ep1zCFIvCk2k8pd.xHLYmczCbJaFYHmT97NxMwV2Oi5tHMC', '黄纾与', 'student'),
(22, '250223101117', '$2a$10$hJtxBnz/g0shQ7dhYcc4DOzq58Y6Svt9BNOLzKkRM0CJR167B/5HO', '黄胜', 'student'),
(23, '250223101118', '$2a$10$Th3xH/Og6EfWFRh9md8B6uwOk3uMaMTqL1.tqUv2MJzatG7E1kYJe', '黄毅', 'student'),
(24, '250223101119', '$2a$10$XQgKpFCkOu0ULw1dfviivuYGpi58Rcbt1.X2jAQl612COwngqm45K', '姜华成', 'student'),
(25, '250223101120', '$2a$10$ID7sx5GHJhd2HzVx8nW1Iepa98fSZTx9xFpOQ78L0xz1HEYQgXG3K', '姜家楷', 'student'),
(26, '250223101121', '$2a$10$g9NWEpIG4n7XoqV6G6H27eqMYvRg8Bi8AMS2dsJ5ZpzX45tXVedEK', '黎桂森', 'student'),
(27, '250223101122', '$2a$10$/RJVjiS.UxnV9K0T1Xf7feQjftwYWFD3SIBTNRcQ0LIvDrEb3XOgC', '李冰彬', 'student'),
(28, '250223101123', '$2a$10$Im/l8Ml6Rzo9Ni6hRi3j/etuFLTMwH31QtgQGThSrtbuAuRXQ/Hbe', '李晶晶', 'student'),
(29, '250223101124', '$2a$10$y.SpHhSEESaqwq4q6KaZse0K48SYw2odAxXb9zbKNruM7ZY6HX4eu', '李庆佳', 'student'),
(30, '250223101125', '$2a$10$.EQ34gMjYJ8L6zBsaqpvs.MtDXh0fUuZHUmj/td29YcuJUExZ03im', '李庆梅', 'student'),
(31, '250223101126', '$2a$10$GZIP2oGtYXbj0Ywh2XzCXulyeovcKe2pyJMP78EVRk3LdB.LUIKC2', '刘浩瑶', 'student'),
(32, '250223101127', '$2a$10$EF88p8sA.fUHZLpJarJ93evi92.UTxzj7b4IBldZQASOdjszSmFBG', '龙美璇', 'student'),
(33, '250223101128', '$2a$10$LviLtLirWypNY13D/RGCfuipN706TUUjfvW4bX6GR.FA8kStW5Mk.', '罗浩洋', 'student'),
(34, '250223101129', '$2a$10$OqqMZHCTh0Gm0fY4o92j0.VXGfclQrriJjWxsGU90VAsiB4HoUb7C', '毛晓韬', 'student'),
(35, '250223101130', '$2a$10$gLZ2Nj.lxNPG1UI9WKzZyOJAsqKc.a0.BdhKHwJPSxIEV3lNVcKfO', '潘永静', 'student'),
(36, '250223101131', '$2a$10$7gE9tOx5ddp/Hq6m/Rc27Oyqm.DFy3zjP9SGnqapKdcXdW2wcObIm', '彭若轩', 'student'),
(37, '250223101132', '$2a$10$8IrzMN1vXjz6Yw0O1lD8ae7/PsQ1100DIeJw.4Tzdbj5xHKL6LQ4e', '彭宇涵', 'student'),
(38, '250223101133', '$2a$10$MufAuRHqatOK6arHrCNrL.G/DA7P1K1bKD8wZ.TCGiMP8TxvofsFe', '曲梦涵', 'student'),
(39, '250223101134', '$2a$10$jOWwFXBLhPcXPfRVT0U/au4KAuYB2MX41oeN9Vx0j9yS7CfqNGpz6', '冉心宇', 'student'),
(40, '250223101135', '$2a$10$k.AFjoZJW21k0jhZoIH9mOdu2wr0QXZaC1BLUbc6QpsbMjrgiUVjW', '任善雨', 'student'),
(41, '250223101136', '$2a$10$..DxIwQzq/DSowP53ttlVe8gxfR7cFN58I7ll0BGjvH4Uo7RPaQM2', '盛新宇', 'student'),
(42, '250223101137', '$2a$10$9byp1h/48TXb8CiYkVUKFuUzvK0OzcopifZwKihSrEfB7FubY7qgO', '谭俊熙', 'student'),
(43, '250223101138', '$2a$10$GXUAFhmxlHStfBKQwCWRkuQDREPA19D0AuP19w3dr31Sehbqn10TC', '唐文强', 'student'),
(44, '250223101139', '$2a$10$Q0lY1ntxCezdkUqQyxss1eGarBA6rkXDqMU6b5TZgz5K0ggV1eJta', '唐孝婷', 'student'),
(45, '250223101140', '$2a$10$y.21vuMPCexXq54U1IZRTOJHG0nVwIHDKdvXz8aAd2Lxqx8MjVS4K', '田登', 'student'),
(46, '250223101141', '$2a$10$b/7Ozx7sBevTUU502FBjdenAW1DwntfE5aTmidQg832q4v5B34xa6', '田倩', 'student'),
(47, '250223101142', '$2a$10$l30dAPhJgjM7ypT5n27suupAM5tlMm89pEA27IDESN9XKz7bR5DEC', '汪子木', 'student'),
(48, '250223101143', '$2a$10$yhIvrCNcNvI0P4TTZNkz4OAltjeJWlAPjg7V4pRmLIchLn6mnN38K', '王俊翔', 'student'),
(49, '250223101144', '$2a$10$K4tAGQUFa/f4A2.1Y3eWj.V19SOcUjqegDKWFZeLsJBnG5BtEIYFG', '王亿', 'student'),
(50, '250223101145', '$2a$10$9tMMvcAW91wJD1y6Ro.mAev20afsCpepuAqvHA8gCtzwqoSpRLR8a', '王语婷', 'student'),
(51, '250223101146', '$2a$10$yqIn4JaOm5BSAsEM3ebn5.LW0PhPSmsbklRSHlR42IQGlfb9KeZSK', '向惠鑫', 'student'),
(52, '250223101147', '$2a$10$Y3CocYEdiCnlHdGk3eTTneqb44XVdE.aBi1CzccR8IRRmeH55/gmm', '谢陶', 'student'),
(53, '250223101148', '$2a$10$OoG9jWRAc8VMVQ/7lAOUF.NKB2LJHD7NAo3VwsCSCOCrcY.3djWNi', '徐源振', 'student'),
(54, '250223101149', '$2a$10$nCIKBiWiuqwJ97HcY2jHpuMXa/1gjuaAKvcVe5tVRR8k2927lnSNm', '杨健安', 'student'),
(55, '250223101150', '$2a$10$gowatV89HY0HHM478PLSt.Qny09LFVZWic2W5LM712iAnYquUWwma', '杨杰', 'student'),
(56, '250223101151', '$2a$10$JObt2tSOCwK7QlQP/no3Aea51pTQIiIubLUVV/TdT2QJYGkAUkq7y', '杨雅迪', 'student'),
(57, '250223101152', '$2a$10$sem7GC4/TCLRiDr9hE3qL.XkiWTF.SIGvzkP6zvh/09saC.b4yBBS', '杨淞淦', 'student'),
(58, '250223101153', '$2a$10$o.ZEXorAuHRedC9I0IIP0uyneO46/1VDtKl9LVwHgCBb8yKR4yefa', '叶芷怡', 'student'),
(59, '250223101154', '$2a$10$u2RBjTaGZ8Z6WWDRDmdYXuDfQrnbuUP4eLfqSj34l443MITlVInc2', '尹皓民', 'student'),
(60, '250223101155', '$2a$10$gFEtxs1L6thxJ6AUQMaV/eFfjSKH6GSbonpHXEbxrNHjvr7mbpv/m', '余昕阳', 'student'),
(61, '250223101156', '$2a$10$HRGC5ork2e.52aJeyYxOTu18sFm8xGzSH9IKeG/9OssJ.70xclbfG', '张浩', 'student'),
(62, '250223101157', '$2a$10$P2HOlzdCC5H7RMtVyZFaK.MNOibPYbkYRXXTkSm.oBDzbCMn1Xt4.', '张宇羽', 'student'),
(63, '250223101158', '$2a$10$Bm5vW75KqCpQF/TbEOFRle6vCOFTUbZ56TX6E5.P.ASUn3P6sBvyi', '张月秒', 'student'),
(64, '250223101159', '$2a$10$0ElqOYcj2mEZw3Ew9LkWKeyJMX3VpmQlw5HCFW38bW5dtIrd6xYDm', '郑智开', 'student'),
(65, '250223101160', '$2a$10$amVQfaesQj7Fytbnu.cg.eC0sR24zGFC6.Z0MJxyIvyDWEkWmk2pC', '周明伟', 'student'),
(66, '250223101161', '$2a$10$S29BtTo79itY74w4WYsx.OpDncrgOuphsREacKxWWpbGLvjoUUlMC', '周悟', 'student'),
(67, '250223101162', '$2a$10$wJZ0zFr/hmReCvRE/Vsi2ecIwKu3dZASPfteHVsvPkgVWdYj6/.2a', '庹展', 'student');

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

CREATE TABLE IF NOT EXISTS notice (
                                      id BIGINT NOT NULL AUTO_INCREMENT COMMENT '公告ID',
                                      title VARCHAR(200) NOT NULL COMMENT '公告标题',
                                      content MEDIUMTEXT NOT NULL COMMENT '富文本 HTML（白名单过滤后）',
                                      is_pinned TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否置顶 0否1是',
                                      creator_id BIGINT NOT NULL COMMENT '发布人 sys_user.id',
                                      deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否1是',
                                      create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
                                      update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后编辑时间',
                                      PRIMARY KEY (id), KEY idx_pinned_time (is_pinned, create_time), KEY idx_creator (creator_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '公告表';

CREATE TABLE IF NOT EXISTS notice_read (
                                           id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
                                           notice_id BIGINT NOT NULL COMMENT '公告ID',
                                           user_id BIGINT NOT NULL COMMENT '确认用户ID',
                                           confirm_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '确认时间',
                                           PRIMARY KEY (id), UNIQUE KEY uk_notice_user (notice_id, user_id), KEY idx_user (user_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '公告已读确认表';

CREATE TABLE IF NOT EXISTS notice_attachment (
                                                 id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
                                                 notice_id BIGINT NOT NULL COMMENT '公告ID',
                                                 file_id VARCHAR(64) NOT NULL COMMENT 'file_meta.file_id',
                                                 file_name VARCHAR(255) NOT NULL COMMENT '原始文件名',
                                                 `type` VARCHAR(20) NOT NULL COMMENT 'image/attachment',
                                                 `size` BIGINT NOT NULL DEFAULT 0 COMMENT '字节数',
                                                 create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '关联时间',
                                                 PRIMARY KEY (id), KEY idx_notice (notice_id), KEY idx_file (file_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '公告附件关联表';

CREATE TABLE IF NOT EXISTS login_log (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id     BIGINT       NULL COMMENT '用户ID，登录失败时为 NULL',
    username    VARCHAR(50)  NOT NULL DEFAULT '' COMMENT '登录账号（失败时为尝试的账号）',
    real_name   VARCHAR(50)  NULL COMMENT '真实姓名，失败时为 NULL',
    role        VARCHAR(20)  NULL COMMENT 'student/admin，失败时为 NULL',
    `type`      VARCHAR(20)  NOT NULL COMMENT 'login/logout',
    success     TINYINT(1)   NOT NULL DEFAULT 1 COMMENT '1成功 0失败',
    msg         VARCHAR(255) NOT NULL DEFAULT 'success' COMMENT '该次 Result.msg',
    ip          VARCHAR(64)  NULL COMMENT '客户端IP',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '时间',
    PRIMARY KEY (id),
    KEY idx_type_time (`type`, create_time),
    KEY idx_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '登录日志';

CREATE TABLE IF NOT EXISTS operation_log (
    id          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id     BIGINT        NOT NULL COMMENT '操作人ID',
    username    VARCHAR(50)   NOT NULL COMMENT '操作人账号',
    real_name   VARCHAR(50)   NULL COMMENT '操作人姓名',
    role        VARCHAR(20)   NULL COMMENT '操作人角色',
    module      VARCHAR(20)   NOT NULL COMMENT '任务/作品/文件/评论/分类标签/评分/公告/角色',
    action      VARCHAR(50)   NOT NULL COMMENT '中文动作描述',
    method      VARCHAR(10)   NOT NULL COMMENT 'POST/PUT/DELETE',
    uri         VARCHAR(255)  NOT NULL COMMENT '不含查询串的路径',
    params      VARCHAR(4000) NULL COMMENT 'query+body 合并脱敏后的 JSON',
    success     TINYINT(1)    NOT NULL DEFAULT 0 COMMENT 'httpStatus=200 且 code=1 才为 1',
    code        INT           NOT NULL DEFAULT 0 COMMENT '该次 Result.code',
    msg         VARCHAR(255)  NULL COMMENT '该次 Result.msg',
    http_status INT           NOT NULL DEFAULT 200 COMMENT 'HTTP 状态码',
    duration_ms BIGINT        NOT NULL DEFAULT 0 COMMENT '耗时毫秒',
    ip          VARCHAR(64)   NULL COMMENT '客户端IP',
    create_time DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '时间',
    PRIMARY KEY (id),
    KEY idx_module_time (module, create_time),
    KEY idx_operator (username),
    KEY idx_success (success)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '操作日志';
