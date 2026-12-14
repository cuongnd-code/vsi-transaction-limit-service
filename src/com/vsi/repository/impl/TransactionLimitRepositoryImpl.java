package com.vsi.repository.impl;

import com.vsi.config.DatabaseConnection;
import com.vsi.repository.ITransactionLimitRepository;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;


@SuppressWarnings({"SqlResolve", "SqlNoDataSourceInspection"})
public class TransactionLimitRepositoryImpl implements ITransactionLimitRepository {

    private static final String CALL_CHECK_EXPIRY_DATE       = "CALL sp_check_expiry_date(?, ?, ?)";
    private static final String CALL_CHECK_TRANSACTION_LIMIT = "CALL sp_check_transaction_limit(?, ?, ?)";
    private static final String CALL_CREATE_TRADING_ORDER    = "CALL sp_create_trading_order(?, ?, ?, ?)";

    @Override
    public String callCheckExpiryDate(String cif, LocalDate orderDate) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement cstmt = conn.prepareCall(CALL_CHECK_EXPIRY_DATE)) {

            cstmt.setString(1, cif);
            cstmt.setObject(2, orderDate, Types.DATE);
            cstmt.setNull(3, Types.VARCHAR);
            cstmt.registerOutParameter(3, Types.VARCHAR);

            cstmt.execute();
            return cstmt.getString(3);
        }
    }

    @Override
    public String callCheckTransactionLimit(String cif, BigDecimal amount) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement cstmt = conn.prepareCall(CALL_CHECK_TRANSACTION_LIMIT)) {

            cstmt.setString(1, cif);
            cstmt.setBigDecimal(2, amount);
            cstmt.setNull(3, Types.VARCHAR);
            cstmt.registerOutParameter(3, Types.VARCHAR);

            cstmt.execute();
            return cstmt.getString(3);
        }
    }

    @Override
    public void callCreateTradingOrder(String orderCode, String cif, BigDecimal amount, LocalDate orderDate) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             CallableStatement cstmt = conn.prepareCall(CALL_CREATE_TRADING_ORDER)) {

            cstmt.setString(1, orderCode);
            cstmt.setString(2, cif);
            cstmt.setBigDecimal(3, amount);
            cstmt.setObject(4, orderDate, Types.DATE);

            cstmt.execute();
        }
    }
}
