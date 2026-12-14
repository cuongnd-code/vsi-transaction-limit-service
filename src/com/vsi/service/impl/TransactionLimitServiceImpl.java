package com.vsi.service.impl;

import com.vsi.constant.AppConstants;
import com.vsi.repository.ITransactionLimitRepository;
import com.vsi.service.ITransactionLimitService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Tầng Service xử lý thuần túy logic nghiệp vụ và kiểm tra dữ liệu đầu vào (Validation):
 * - Không chứa bất kỳ khối try-catch hay code kết nối JDBC nào (ủy quyền cho tầng Repository).
 * - Không lồng if (dùng Guard Clauses thoát sớm).
 * - Tiêm phụ thuộc qua Constructor (Constructor Injection - chuẩn SOLID / Spring).
 * - Đẩy ngoại lệ (throws SQLException) thẳng lên tầng gọi xử lý.
 */
public class TransactionLimitServiceImpl implements ITransactionLimitService {

    private final ITransactionLimitRepository transactionLimitRepository;

    public TransactionLimitServiceImpl(ITransactionLimitRepository transactionLimitRepository) {
        this.transactionLimitRepository = transactionLimitRepository;
    }

    @Override
    public String checkExpiryDate(String cif, LocalDate orderDate) throws SQLException {
        if (cif == null || cif.isBlank() || orderDate == null) {
            throw new IllegalArgumentException("CIF và Ngày đặt lệnh không được để trống!");
        }

        return transactionLimitRepository.callCheckExpiryDate(cif, orderDate);
    }

    @Override
    public String checkTransactionLimit(String cif, BigDecimal amount) throws SQLException {
        if (cif == null || cif.isBlank() || amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("CIF không hợp lệ hoặc Giá trị giao dịch phải > 0!");
        }

        return transactionLimitRepository.callCheckTransactionLimit(cif, amount);
    }

    @Override
    public String processOrder(String orderCode, String cif, BigDecimal amount, LocalDate orderDate) throws SQLException {
        if (orderCode == null || orderCode.isBlank()) {
            throw new IllegalArgumentException("Mã lệnh không được để trống!");
        }

        String expiryCheck = checkExpiryDate(cif, orderDate);
        String limitCheck = checkTransactionLimit(cif, amount);

        // Guard Clause: Chỉ cần 1 điều kiện không đạt Pass => Hủy lệnh ngay
        boolean isBothPassed = AppConstants.RESULT_PASS.equalsIgnoreCase(expiryCheck)
                && AppConstants.RESULT_PASS.equalsIgnoreCase(limitCheck);

        if (!isBothPassed) {
            return AppConstants.ORDER_REJECTED;
        }

        // TH1: Pass, Pass => Yes, Tạo Lệnh
        transactionLimitRepository.callCreateTradingOrder(orderCode, cif, amount, orderDate);
        return AppConstants.ORDER_APPROVED;
    }
}
