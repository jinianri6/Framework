package com.lite;

import cn.hutool.crypto.digest.BCrypt;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;

import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * 数据库连接测试 —— 验证 MySQL 8 数据源配置是否正确
 */
@SpringBootTest
class DataSourceTest {

    @Autowired
    private DataSource dataSource;

    @Test
    void testConnection() throws Exception {
        assertNotNull(dataSource, "数据源不应为空");
        try (Connection conn = dataSource.getConnection()) {
            assertNotNull(conn, "数据库连接不应为空");
            DatabaseMetaData meta = conn.getMetaData();
            System.out.println("========================================");
            System.out.println("数据库连接成功！");
            System.out.println("  数据库产品：" + meta.getDatabaseProductName());
            System.out.println("  数据库版本：" + meta.getDatabaseProductVersion());
            System.out.println("  JDBC驱动：" + meta.getDriverName());
            System.out.println("  URL：" + meta.getURL());
            System.out.println("========================================");
        }
    }
    @Test
    void code() {
        System.out.println(new BCryptPasswordEncoder().matches("admin123","$2a$10$3l.ETrdOxqYsZrgtkyIp.Oq.YnIsYRkbDYQCpRsSB68CRQNp4Khsi"));
    }
}
