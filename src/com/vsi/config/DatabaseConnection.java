package com.vsi.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Quản lý kết nối JDBC tới PostgreSQL an toàn (không hardcode mật khẩu trong mã nguồn).
 * Thứ tự ưu tiên đọc cấu hình:
 *   1. Biến môi trường (DB_URL, DB_USER, DB_PASSWORD) - chuẩn cho môi trường Server / Docker / CI-CD.
 *   2. File local "db.properties" (được ignore khỏi Git) - tiện cho lập trình viên chạy local.
 */
public final class DatabaseConnection {

    private static final String CONFIG_FILE = "db.properties";

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        Properties props = loadLocalProperties();

        String url = resolveConfig("DB_URL", props.getProperty("db.url"));
        String user = resolveConfig("DB_USER", props.getProperty("db.user"));
        String password = resolveConfig("DB_PASSWORD", props.getProperty("db.password"));

        if (url == null || user == null || password == null) {
            throw new SQLException(
                    "Thiếu cấu hình kết nối DB! Vui lòng tạo file 'db.properties' (từ 'db.properties.example') "
                            + "hoặc thiết lập biến môi trường DB_URL, DB_USER, DB_PASSWORD."
            );
        }

        return DriverManager.getConnection(url, user, password);
    }

    private static Properties loadLocalProperties() {
        Properties props = new Properties();
        try (InputStream input = new FileInputStream(CONFIG_FILE)) {
            props.load(input);
        } catch (IOException ignored) {
            // Không có file local db.properties thì hệ thống sẽ đọc từ biến môi trường (Environment Variables)
        }
        return props;
    }

    private static String resolveConfig(String envKey, String fallbackProperty) {
        String envValue = System.getenv(envKey);
        if (envValue != null && !envValue.isBlank()) {
            return envValue;
        }
        return (fallbackProperty != null && !fallbackProperty.isBlank()) ? fallbackProperty : null;
    }
}
