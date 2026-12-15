package com.vsi.repository.impl;

import com.vsi.config.DatabaseConnection;
import com.vsi.repository.ITransactionLimitRepository;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;

/**
 * Triển khai tầng Repository giao tiếp trực tiếp với PostgreSQL qua JDBC CallableStatement.
 * Tuân thủ Clean Code:
 * - Không hardcode Magic Numbers (1, 2, 3, 4) -> đặt hằng số vị trí tham số rõ nghĩa.
 * - Dùng try-with-resources (không có catch) để tự động đóng Connection/Statement
 *   chống rò rỉ kết nối (Connection Leak) và throws SQLException lên tầng trên.
 */
public class TransactionLimitRepositoryImpl implements ITransactionLimitRepository {

    private static final String CALL_CHECK_EXPIRY_DATE       = "CALL sp_check_expiry_date(?, ?, ?)";
    private static final String CALL_CHECK_TRANSACTION_LIMIT = "CALL sp_check_transaction_limit(?, ?, ?)";
    private static final String CALL_CREATE_TRADING_ORDER    = "CALL sp_create_trading_order(?, ?, ?, ?)";

    // Vị trí tham số cho sp_check_expiry_date & sp_check_transaction_limit
    private static final int PARAM_CHECK_CIF    = 1;
    private static final int PARAM_CHECK_VALUE  = 2;
    private static final int PARAM_CHECK_RESULT = 3;

    // Vị trí tham số cho sp_create_trading_order
    private static final int PARAM_ORDER_CODE   = 1;
    private static final int PARAM_ORDER_CIF    = 2;
    private static final int PARAM_ORDER_AMOUNT = 3;
    private static final int PARAM_ORDER_DATE   = 4;

    @Override
    public String callCheckExpiryDate(String cif, LocalDate orderDate) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement cstmt = conn.prepareCall(CALL_CHECK_EXPIRY_DATE)) {

            cstmt.setString(PARAM_CHECK_CIF, cif);
            cstmt.setObject(PARAM_CHECK_VALUE, orderDate, Types.DATE);
            cstmt.setNull(PARAM_CHECK_RESULT, Types.VARCHAR);
            cstmt.registerOutParameter(PARAM_CHECK_RESULT, Types.VARCHAR);

            cstmt.execute();
            return cstmt.getString(PARAM_CHECK_RESULT);
        }
    }

    @Override
    public String callCheckTransactionLimit(String cif, BigDecimal amount) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement cstmt = conn.prepareCall(CALL_CHECK_TRANSACTION_LIMIT)) {

            cstmt.setString(PARAM_CHECK_CIF, cif);
            cstmt.setBigDecimal(PARAM_CHECK_VALUE, amount);
            cstmt.setNull(PARAM_CHECK_RESULT, Types.VARCHAR);
            cstmt.registerOutParameter(PARAM_CHECK_RESULT, Types.VARCHAR);

            cstmt.execute();
            return cstmt.getString(PARAM_CHECK_RESULT);
        }
    }

    @Override
    public void callCreateTradingOrder(String orderCode, String cif, BigDecimal amount, LocalDate orderDate) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement cstmt = conn.prepareCall(CALL_CREATE_TRADING_ORDER)) {

            cstmt.setString(PARAM_ORDER_CODE, orderCode);
            cstmt.setString(PARAM_ORDER_CIF, cif);
            cstmt.setBigDecimal(PARAM_ORDER_AMOUNT, amount);
            cstmt.setObject(PARAM_ORDER_DATE, orderDate, Types.DATE);

            cstmt.execute();
        }
    }
}
