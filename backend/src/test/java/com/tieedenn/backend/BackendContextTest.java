package com.tieedenn.backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.apache.ibatis.session.SqlSessionFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.test.context.ActiveProfiles;

import javax.sql.DataSource;
import java.sql.Connection;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 资源与上下文加载测试：
 * 验证 application.yml、@Value 注入、mapper/*.xml 与 Mapper 接口的绑定、db/init.sql 存在以及数据库能连通。
 * 只读，不写入任何数据；通过 @ActiveProfiles("test") 连接独立测试库 vue_works_hub_test。
 */
@ActiveProfiles("test")
@SpringBootTest
class BackendContextTest {

    @Autowired
    ApplicationContext ctx;

    @Autowired
    DataSource dataSource;

    @Autowired
    SqlSessionFactory sqlSessionFactory;

    @Value("${file.upload-path}")
    String uploadPath;

    private static final String[] MAPPERS = {
            "UserMapper", "TaskMapper", "WorkMapper", "WorkTagMapper", "WorkLikeMapper",
            "CommentMapper", "CategoryMapper", "TagMapper", "ScoreRecordMapper", "FileMetaMapper",
            "NoticeMapper", "NoticeReadMapper", "NoticeAttachmentMapper",
            "LoginLogMapper", "OperationLogMapper"
    };

    @Test
    void contextLoadsAndConfigInjected() {
        assertNotNull(ctx);
        assertNotNull(uploadPath);
        assertFalse(uploadPath.isBlank());
    }

    @Test
    void allMapperXmlAndBeansPresent() {
        for (String mapper : MAPPERS) {
            assertTrue(new ClassPathResource("mapper/" + mapper + ".xml").exists(),
                    "缺少 mapper XML: " + mapper);
            String beanName = Character.toLowerCase(mapper.charAt(0)) + mapper.substring(1);
            assertTrue(ctx.containsBean(beanName), "缺少 Mapper Bean: " + mapper);
        }
        assertTrue(new ClassPathResource("db/init.sql").exists(), "缺少 db/init.sql");
    }

    @Test
    void allMapperMethodsHaveStatements() throws Exception {
        var configuration = sqlSessionFactory.getConfiguration();
        for (String mapper : MAPPERS) {
            Class<?> type = Class.forName("com.tieedenn.backend.mapper." + mapper);
            for (var method : type.getDeclaredMethods()) {
                String statement = type.getName() + "." + method.getName();
                assertTrue(configuration.hasStatement(statement), "缺少 SQL 绑定: " + statement);
            }
        }
    }

    @Test
    void databaseConnectionWorks() throws Exception {
        try (Connection conn = dataSource.getConnection()) {
            assertFalse(conn.isClosed());
        }
    }
}
