package com.tieedenn.backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.core.io.ClassPathResource;

import javax.sql.DataSource;
import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 资源与上下文加载测试：
 * 验证 application.yml、@Value 注入、mapper/*.xml 与 Mapper 接口的绑定、db/init.sql 存在以及数据库能连通。
 * 只读，不写入任何数据；当前复用开发库 vue_works_hub，建好 vue_works_hub_test 后可加 @ActiveProfiles("test") 切换。
 */
@SpringBootTest
class BackendContextTest {

    @Autowired
    ApplicationContext ctx;

    @Autowired
    DataSource dataSource;

    @Value("${file.upload-path}")
    String uploadPath;

    private static final String[] MAPPERS = {
            "UserMapper", "TaskMapper", "WorkMapper", "WorkTagMapper", "WorkLikeMapper",
            "CommentMapper", "CategoryMapper", "TagMapper", "ScoreRecordMapper", "FileMetaMapper"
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
    void databaseConnectionWorks() throws Exception {
        try (Connection conn = dataSource.getConnection()) {
            assertFalse(conn.isClosed());
        }
    }
}
