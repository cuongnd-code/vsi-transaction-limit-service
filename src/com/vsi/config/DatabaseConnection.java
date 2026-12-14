package com.vsi.config;

import com.vsi.constant.AppConstants;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Quản lý kết nối JDBC tới PostgreSQL.
 */
public final class DatabaseConnection {

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        // Ưu tiên đọc từ biến môi trường DB_PASSWORD nếu có, nếu không dùng mặc định trong AppConstants
        String envPassword = System.getenv("DB_PASSWORD");
        String password = (envPassword != null && !envPassword.isEmpty())
                ? envPassword
                : AppConstants.DB_PASSWORD;

        return DriverManager.getConnection(
                AppConstants.DB_URL,
                AppConstants.DB_USER,
                password
        );
    }
}
