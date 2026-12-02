package com.community.common;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

/**
 * HikariCP 连接池单例。
 *
 * 配置来源（优先级从高到低）：
 *   1. 环境变量 DB_URL / DB_USER / DB_PASSWORD
 *   2. classpath 下的 db.properties（本地开发用，已被 .gitignore 忽略）
 *
 * 用法：try (Connection conn = DBUtil.getConnection()) { ... }
 */
public final class DBUtil {

    private static final HikariDataSource DATA_SOURCE;

    static {
        try {
            Properties props = new Properties();
            try (InputStream in = DBUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
                if (in != null) {
                    props.load(in);
                }
            }

            String url = firstNonBlank(System.getenv("DB_URL"), props.getProperty("jdbcUrl"));
            String username = firstNonBlank(System.getenv("DB_USER"), props.getProperty("username"));
            String password = firstNonBlank(System.getenv("DB_PASSWORD"), props.getProperty("password"));
            String driverClassName = firstNonBlank(System.getenv("DB_DRIVER"), props.getProperty("driverClassName"));

            if (isBlank(url)) {
                throw new IllegalStateException(
                        "缺少数据库配置：请复制 src/main/resources/db.properties.example 为 db.properties 并填写 jdbcUrl");
            }
            if (isBlank(driverClassName)) {
                driverClassName = "com.mysql.cj.jdbc.Driver";
            }

            HikariConfig config = new HikariConfig();
            // Tomcat 的 DriverManager 看不到 WEB-INF/lib 里的 JDBC SPI，必须显式指定驱动类
            config.setDriverClassName(driverClassName);
            config.setJdbcUrl(url);
            config.setUsername(username);
            config.setPassword(password == null ? "" : password);
            config.setMaximumPoolSize(intProperty(props, "maximumPoolSize", 10));
            config.setConnectionTimeout(longProperty(props, "connectionTimeout", 30000L));
            config.setPoolName(props.getProperty("poolName", "community-aid-pool"));

            DATA_SOURCE = new HikariDataSource(config);
        } catch (Exception e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private DBUtil() {
    }

    public static Connection getConnection() throws SQLException {
        return DATA_SOURCE.getConnection();
    }

    /** 供 ServletContextListener 在应用关闭时调用。 */
    public static void shutdown() {
        if (DATA_SOURCE != null && !DATA_SOURCE.isClosed()) {
            DATA_SOURCE.close();
        }
    }

    private static int intProperty(Properties props, String key, int defaultValue) {
        String value = props.getProperty(key);
        if (isBlank(value)) {
            return defaultValue;
        }
        return Integer.parseInt(value.trim());
    }

    private static long longProperty(Properties props, String key, long defaultValue) {
        String value = props.getProperty(key);
        if (isBlank(value)) {
            return defaultValue;
        }
        return Long.parseLong(value.trim());
    }

    private static String firstNonBlank(String first, String second) {
        return isBlank(first) ? second : first;
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
