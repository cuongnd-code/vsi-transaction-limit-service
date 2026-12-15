package com.vsi.config;

import com.vsi.constant.AppConstants;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Quản lý kết nối JDBC tới PostgreSQL an toàn (không hardcode thông tin kết nối hay key chuỗi).
 * Thứ tự ưu tiên đọc cấu hình:
 *   1. Biến môi trường (DB_URL, DB_USER, DB_PASSWORD) - chuẩn cho môi trường Server / Docker / CI-CD.
 *   2. File local "db.properties" (được ignore khỏi Git) - tiện cho lập trình viên chạy local.
 */
public final class DatabaseConnection {

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        Properties props = loadLocalProperties();

        String url = resolveConfig(AppConstants.ENV_DB_URL, props.getProperty(AppConstants.PROP_DB_URL));
        String user = resolveConfig(AppConstants.ENV_DB_USER, props.getProperty(AppConstants.PROP_DB_USER));
        String password = resolveConfig(AppConstants.ENV_DB_PASSWORD, props.getProperty(AppConstants.PROP_DB_PASSWORD));

        if (url == null || user == null || password == null) {
            throw new SQLException(AppConstants.ERR_MISSING_DB_CONFIG);
        }

        return DriverManager.getConnection(url, user, password);
    }

    private static Properties loadLocalProperties() {
        Properties props = new Properties();
        try (InputStream input = new FileInputStream(AppConstants.DB_CONFIG_FILE)) {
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
