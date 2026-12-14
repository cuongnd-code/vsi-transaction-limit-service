package com.vsi.repository;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Interface tầng Repository chuyên trách giao tiếp với Database.
 */
public interface ITransactionLimitRepository {

    /**
     * Gọi Stored Procedure sp_check_expiry_date kiểm tra thời hạn HMGD.
     *
     * @param cif       Mã định danh khách hàng
     * @param orderDate Ngày đặt lệnh
     * @return "Pass" hoặc "Fail"
     * @throws SQLException Lỗi truy cập CSDL
     */
    String callCheckExpiryDate(String cif, LocalDate orderDate) throws SQLException;

    /**
     * Gọi Stored Procedure sp_check_transaction_limit kiểm tra hạn mức giao dịch.
     *
     * @param cif    Mã định danh khách hàng
     * @param amount Giá trị giao dịch
     * @return "Pass" hoặc "Fail"
     * @throws SQLException Lỗi truy cập CSDL
     */
    String callCheckTransactionLimit(String cif, BigDecimal amount) throws SQLException;

    /**
     * Gọi Stored Procedure sp_create_trading_order lưu lệnh mới và cộng dồn Tổng giao dịch (TGD).
     *
     * @param orderCode Mã lệnh giao dịch
     * @param cif       Mã định danh khách hàng
     * @param amount    Giá trị giao dịch
     * @param orderDate Ngày đặt lệnh
     * @throws SQLException Lỗi truy cập CSDL
     */
    void callCreateTradingOrder(String orderCode, String cif, BigDecimal amount, LocalDate orderDate) throws SQLException;
}
