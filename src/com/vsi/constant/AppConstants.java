package com.vsi.constant;

/**
 * Lớp hằng số dùng chung chuẩn Clean Code / SonarQube:
 * - final class (không cho kế thừa)
 * - private constructor (không cho khởi tạo đối tượng)
 * - Tập trung toàn bộ hằng số nghiệp vụ, thông báo lỗi, tên khóa cấu hình (tránh Magic Strings).
 * - Tuyệt đối KHÔNG chứa giá trị mật khẩu thật.
 */
public final class AppConstants {

    private AppConstants() {
        throw new UnsupportedOperationException("Utility class - không được khởi tạo!");
    }

    // Kết quả kiểm tra điều kiện từ Stored Procedure
    public static final String RESULT_PASS = "Pass";
    public static final String RESULT_FAIL = "Fail";

    // Kết quả xử lý đặt lệnh
    public static final String ORDER_APPROVED = "Yes, Tạo Lệnh";
    public static final String ORDER_REJECTED = "No, Hủy Lệnh";

    // Tên file và các key cấu hình kết nối Database (chỉ lưu tên key, không lưu giá trị mật khẩu)
    public static final String DB_CONFIG_FILE = "db.properties";
    public static final String ENV_DB_URL = "DB_URL";
    public static final String ENV_DB_USER = "DB_USER";
    public static final String ENV_DB_PASSWORD = "DB_PASSWORD";
    public static final String PROP_DB_URL = "db.url";
    public static final String PROP_DB_USER = "db.user";
    public static final String PROP_DB_PASSWORD = "db.password";

    // Thông báo lỗi nghiệp vụ & hệ thống (tránh hardcode chuỗi trực tiếp trong code)
    public static final String ERR_INVALID_CIF_OR_DATE = "CIF và Ngày đặt lệnh không được để trống!";
    public static final String ERR_INVALID_CIF_OR_AMOUNT = "CIF không hợp lệ hoặc Giá trị giao dịch phải > 0!";
    public static final String ERR_EMPTY_ORDER_CODE = "Mã lệnh không được để trống!";
    public static final String ERR_MISSING_DB_CONFIG =
            "Thiếu cấu hình kết nối DB! Vui lòng tạo file 'db.properties' (từ 'db.properties.example') "
                    + "hoặc thiết lập biến môi trường DB_URL, DB_USER, DB_PASSWORD.";
}
