package com.cartoonworld;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class DatabaseConnectionTest {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    public void testDatabaseConnection() {
        try (Connection connection = dataSource.getConnection()) {
            assertNotNull(connection, "数据库连接不应为null");
            
            DatabaseMetaData metaData = connection.getMetaData();
            System.out.println("数据库产品名称: " + metaData.getDatabaseProductName());
            System.out.println("数据库产品版本: " + metaData.getDatabaseProductVersion());
            System.out.println("驱动名称: " + metaData.getDriverName());
            System.out.println("驱动版本: " + metaData.getDriverVersion());
            System.out.println("URL: " + metaData.getURL());
            System.out.println("用户名: " + metaData.getUserName());
            
            assertTrue(connection.isValid(5), "数据库连接应该有效");
            System.out.println("✅ 数据库连接成功！");
        } catch (Exception e) {
            System.err.println("❌ 数据库连接失败: " + e.getMessage());
            e.printStackTrace();
            fail("数据库连接测试失败");
        }
    }

    @Test
    public void testDatabaseExists() {
        try {
            String databaseName = jdbcTemplate.queryForObject(
                "SELECT DATABASE()", String.class);
            System.out.println("当前数据库: " + databaseName);
            assertEquals("cartoon_world", databaseName, "数据库名称应该是cartoon_world");
            System.out.println("✅ 数据库名称正确！");
        } catch (Exception e) {
            System.err.println("❌ 数据库不存在或连接失败: " + e.getMessage());
            fail("数据库测试失败");
        }
    }

    @Test
    public void testTablesExist() {
        try {
            // 检查关键表是否存在
            String[] requiredTables = {
                "users", "characters", "movies", 
                "games", "ai_conversations", "messages"
            };
            
            for (String tableName : requiredTables) {
                Integer count = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM information_schema.tables " +
                    "WHERE table_schema = DATABASE() AND table_name = ?",
                    Integer.class, tableName);
                
                assertTrue(count > 0, "表 " + tableName + " 应该存在");
                System.out.println("✅ 表 " + tableName + " 存在");
            }
            
            System.out.println("✅ 所有必需的表都存在！");
        } catch (Exception e) {
            System.err.println("❌ 表检查失败: " + e.getMessage());
            e.printStackTrace();
            fail("表检查失败");
        }
    }
}

