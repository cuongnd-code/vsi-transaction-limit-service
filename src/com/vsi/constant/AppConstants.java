package com.vsi.constant;

/**
 * Lớp hằng số nghiệp vụ dùng chung chuẩn Clean Code / SonarQube:
 * - final class (không cho kế thừa)
 * - private constructor (không cho khởi tạo đối tượng)
 * - Tuyệt đối KHÔNG chứa thông tin nhạy cảm / mật khẩu DB (tránh lỗi Hardcoded Credentials).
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
}
