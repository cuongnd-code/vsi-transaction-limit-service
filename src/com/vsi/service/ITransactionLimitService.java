package com.vsi.service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Interface định nghĩa các nghiệp vụ kiểm tra hạn mức, thời hạn và đặt lệnh giao dịch.
 */
public interface ITransactionLimitService {

    /**
     * Gọi Stored Procedure kiểm tra Thời hạn giao dịch của khách hàng.
     *
     * @param cif         Mã định danh duy nhất của khách hàng
     * @param orderDate   Ngày đặt lệnh
     * @return "Pass" hoặc "Fail"
     * @throws SQLException Đẩy lỗi kết nối/truy vấn lên tầng trên xử lý
     */
    String checkExpiryDate(String cif, LocalDate orderDate) throws SQLException;

    /**
     * Gọi Stored Procedure kiểm tra Hạn mức giao dịch của khách hàng.
     * Dùng BigDecimal chuẩn Ngân hàng cho tiền tệ (không dùng double/float).
     *
     * @param cif         Mã định danh duy nhất của khách hàng
     * @param amount      Giá trị giao dịch
     * @return "Pass" hoặc "Fail"
     * @throws SQLException Đẩy lỗi kết nối/truy vấn lên tầng trên xử lý
     */
    String checkTransactionLimit(String cif, BigDecimal amount) throws SQLException;

    /**
     * Kiểm tra cả Thời hạn và Hạn mức giao dịch:
     * - TH1: Pass, Pass => Yes, Tạo Lệnh (lưu vào bảng Lệnh & cộng dồn TGD)
     * - TH2: Chỉ một điều kiện Fail => No, Hủy Lệnh
     *
     * @param orderCode   Mã lệnh
     * @param cif         Mã CIF khách hàng
     * @param amount      Giá trị giao dịch
     * @param orderDate   Ngày đặt lệnh
     * @return Kết quả xử lý lệnh
     * @throws SQLException Đẩy lỗi lên tầng trên xử lý
     */
    String processOrder(String orderCode, String cif, BigDecimal amount, LocalDate orderDate) throws SQLException;
}
