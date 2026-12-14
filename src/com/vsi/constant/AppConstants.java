package com.vsi.constant;

/**
 * Lớp hằng số dùng chung chuẩn Clean Code / SonarQube:
 * - final class (không cho kế thừa)
 * - private constructor (không cho khởi tạo đối tượng)
 */
public final class AppConstants {

    private AppConstants() {
        throw new UnsupportedOperationException("Utility class - không được khởi tạo!");
    }

    // Kết quả kiểm tra điều kiện
    public static final String RESULT_PASS = "Pass";
    public static final String RESULT_FAIL = "Fail";

    // Kết quả xử lý đặt lệnh
    public static final String ORDER_APPROVED = "Yes, Tạo Lệnh";
    public static final String ORDER_REJECTED = "No, Hủy Lệnh";

    // Kết nối thẳng vào schema nghiệp vụ trading_management qua tham số currentSchema
    public static final String DB_URL = "jdbc:postgresql://localhost:5432/postgres?currentSchema=trading_management";
    public static final String DB_USER = "postgres";
    public static final String DB_PASSWORD = "123";
}
