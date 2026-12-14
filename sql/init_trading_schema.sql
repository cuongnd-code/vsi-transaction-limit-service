-- =============================================================================
-- PROJECT : TRANSACTION LIMIT MANAGEMENT SERVICE
-- DATABASE: PostgreSQL
-- DESCRIPTION:
--   Script khởi tạo cấu trúc bảng (DDL), dữ liệu mẫu (DML) và các Stored Procedure
--   kiểm tra Thời hạn giao dịch, Hạn mức giao dịch và Xử lý đặt lệnh theo CIF.
-- =============================================================================

DROP SCHEMA IF EXISTS trading_management CASCADE;
CREATE SCHEMA trading_management;
SET search_path TO trading_management;

-- =============================================================================
-- PHẦN 1: KHỞI TẠO CẤU TRÚC BẢNG (TABLES)
-- =============================================================================

/**
 * Bảng 1: transaction_limit_category (Danh mục Hạn mức giao dịch - HMGD)
 * - id           : Khóa chính tự tăng định danh gói hạn mức.
 * - limit_amount : Giá trị hạn mức giao dịch tối đa cho phép (dùng NUMERIC chuẩn tiền tệ).
 * - expiry_date  : Thời hạn hiệu lực của hạn mức giao dịch.
 */
CREATE TABLE transaction_limit_category (
    id           SERIAL PRIMARY KEY,
    limit_amount NUMERIC(18, 2) NOT NULL,
    expiry_date  DATE           NOT NULL
);

/**
 * Bảng 2: customer (Khách hàng)
 * - id                       : Khóa chính tự tăng.
 * - customer_code            : Mã khách hàng hiển thị (VD: CUST_001).
 * - cif                      : Mã định danh duy nhất của khách hàng trong ngân hàng (UNIQUE).
 * - total_transaction_amount : Tổng giá trị giao dịch (TGD) lũy kế hiện tại của khách hàng.
 * - limit_category_id        : Khóa ngoại tham chiếu tới Danh mục HMGD (transaction_limit_category.id).
 */
CREATE TABLE customer (
    id                       SERIAL PRIMARY KEY,
    customer_code            VARCHAR(50)    NOT NULL UNIQUE,
    cif                      VARCHAR(50)    NOT NULL UNIQUE,
    total_transaction_amount NUMERIC(18, 2) NOT NULL DEFAULT 0,
    limit_category_id        INT            NOT NULL REFERENCES transaction_limit_category(id)
);

/**
 * Bảng 3: trading_order (Lệnh giao dịch)
 * - id                 : Khóa chính tự tăng.
 * - order_code         : Mã lệnh giao dịch duy nhất (VD: LENH_001).
 * - cif                : Mã CIF của khách hàng đặt lệnh (tham chiếu customer.cif).
 * - transaction_amount : Giá trị tiền của lệnh giao dịch lần này.
 * - order_date         : Ngày khách hàng đặt lệnh.
 */
CREATE TABLE trading_order (
    id                 SERIAL PRIMARY KEY,
    order_code         VARCHAR(50)    NOT NULL UNIQUE,
    cif                VARCHAR(50)    NOT NULL REFERENCES customer(cif),
    transaction_amount NUMERIC(18, 2) NOT NULL,
    order_date         DATE           NOT NULL
);


-- =============================================================================
-- PHẦN 2: KHỞI TẠO DỮ LIỆU MẪU (SEED DATA)
-- =============================================================================

-- Gói 1: Hạn mức 100.000.000, thời hạn đến 2026-12-31 (còn hiệu lực)
-- Gói 2: Hạn mức  50.000.000, thời hạn đến 2026-06-30 (đã hết hạn)
INSERT INTO transaction_limit_category (limit_amount, expiry_date) VALUES
(100000000.00, '2026-12-31'),
(50000000.00,  '2026-06-30');

-- Khách CIF001: Tổng GD (TGD) đang là 60.000.000, dùng gói 1 (còn dư hạn mức 40.000.000)
-- Khách CIF002: Tổng GD (TGD) đang là 10.000.000, dùng gói 2 (đã quá hạn ngày 30/06/2026)
INSERT INTO customer (customer_code, cif, total_transaction_amount, limit_category_id) VALUES
('CUST_001', 'CIF001', 60000000.00, 1),
('CUST_002', 'CIF002', 10000000.00, 2);


-- =============================================================================
-- PHẦN 3: CÁC STORED PROCEDURE NGHIỆP VỤ
-- =============================================================================

/**
 * Stored Procedure 1: sp_check_expiry_date
 * Nghiệp vụ: Kiểm tra Thời hạn giao dịch của khách hàng dựa trên Danh mục HMGD.
 * Quy tắc:
 *   - Thời hạn HMGD >= Ngày đặt lệnh => 'Pass'
 *   - Thời hạn HMGD <  Ngày đặt lệnh (hoặc không tìm thấy CIF) => 'Fail'
 *
 * Tham số (Parameters):
 *   @param p_cif        (IN)    Mã định danh duy nhất của khách hàng cần kiểm tra.
 *   @param p_order_date (IN)    Ngày đặt lệnh giao dịch.
 *   @param p_result     (INOUT) Biến trả kết quả kiểm tra ('Pass' hoặc 'Fail') về tầng Java.
 *
 * Biến cục bộ (Local Variables):
 *   - v_expiry_date : Lưu giá trị cột "Thời hạn" (expiry_date) truy vấn từ bảng Danh mục HMGD.
 */
CREATE OR REPLACE PROCEDURE sp_check_expiry_date(
    IN    p_cif        VARCHAR,
    IN    p_order_date DATE,
    INOUT p_result     VARCHAR DEFAULT NULL
)
LANGUAGE plpgsql
AS $$
DECLARE
    v_expiry_date DATE;
BEGIN
    -- Truy vấn Thời hạn HMGD của khách hàng theo mã CIF
    SELECT tlc.expiry_date
    INTO v_expiry_date
    FROM customer c
    INNER JOIN transaction_limit_category tlc ON c.limit_category_id = tlc.id
    WHERE c.cif = p_cif;

    -- Guard Clause: Không tồn tại CIF hoặc Thời hạn HMGD < Ngày đặt lệnh => Fail
    IF v_expiry_date IS NULL OR v_expiry_date < p_order_date THEN
        p_result := 'Fail';
        RETURN;
    END IF;

    -- Thời hạn HMGD >= Ngày đặt lệnh => Pass
    p_result := 'Pass';
END;
$$;


/**
 * Stored Procedure 2: sp_check_transaction_limit
 * Nghiệp vụ: Kiểm tra Hạn mức giao dịch còn lại của khách hàng.
 * Quy tắc:
 *   - Tổng giao dịch (TGD) + Giá trị Giao Dịch <= Hạn mức giao dịch => 'Pass'
 *   - Tổng giao dịch (TGD) + Giá trị Giao Dịch >  Hạn mức giao dịch (hoặc sai CIF) => 'Fail'
 *
 * Tham số (Parameters):
 *   @param p_cif                (IN)    Mã định danh duy nhất của khách hàng.
 *   @param p_transaction_amount (IN)    Giá trị của lệnh giao dịch mới muốn đặt.
 *   @param p_result             (INOUT) Biến trả kết quả kiểm tra ('Pass' hoặc 'Fail') về tầng Java.
 *
 * Biến cục bộ (Local Variables):
 *   - v_total_transaction : Lưu Tổng giao dịch (TGD) hiện tại lấy từ bảng customer.
 *   - v_limit_amount      : Lưu Hạn mức tối đa ("Giá Trị") lấy từ bảng transaction_limit_category.
 */
CREATE OR REPLACE PROCEDURE sp_check_transaction_limit(
    IN    p_cif                VARCHAR,
    IN    p_transaction_amount NUMERIC,
    INOUT p_result             VARCHAR DEFAULT NULL
)
LANGUAGE plpgsql
AS $$
DECLARE
    v_total_transaction NUMERIC(18, 2);
    v_limit_amount      NUMERIC(18, 2);
BEGIN
    -- Truy vấn Tổng giao dịch hiện tại (TGD) và Hạn mức tối đa của khách hàng theo mã CIF
    SELECT c.total_transaction_amount, tlc.limit_amount
    INTO v_total_transaction, v_limit_amount
    FROM customer c
    INNER JOIN transaction_limit_category tlc ON c.limit_category_id = tlc.id
    WHERE c.cif = p_cif;

    -- Guard Clause: Không tồn tại CIF hoặc (TGD + Giá trị GD mới > Hạn mức) => Fail
    IF v_limit_amount IS NULL OR (v_total_transaction + p_transaction_amount) > v_limit_amount THEN
        p_result := 'Fail';
        RETURN;
    END IF;

    -- TGD + Giá trị GD mới <= Hạn mức => Pass
    p_result := 'Pass';
END;
$$;


/**
 * Stored Procedure 3: sp_create_trading_order
 * Nghiệp vụ: Thực hiện tạo lệnh giao dịch mới và cộng dồn Tổng giao dịch (TGD)
 *            trong cùng một Transaction khi cả 2 điều kiện Thời hạn & Hạn mức đều đạt 'Pass'.
 *
 * Tham số (Parameters):
 *   @param p_order_code         (IN) Mã lệnh giao dịch cần tạo.
 *   @param p_cif                (IN) Mã định danh duy nhất của khách hàng đặt lệnh.
 *   @param p_transaction_amount (IN) Giá trị tiền của lệnh giao dịch.
 *   @param p_order_date         (IN) Ngày đặt lệnh.
 */
CREATE OR REPLACE PROCEDURE sp_create_trading_order(
    IN p_order_code         VARCHAR,
    IN p_cif                VARCHAR,
    IN p_transaction_amount NUMERIC,
    IN p_order_date         DATE
)
LANGUAGE plpgsql
AS $$
BEGIN
    -- 1. Lưu bản ghi lệnh mới vào bảng Lệnh (trading_order)
    INSERT INTO trading_order (order_code, cif, transaction_amount, order_date)
    VALUES (p_order_code, p_cif, p_transaction_amount, p_order_date);

    -- 2. Cập nhật cộng dồn Giá trị giao dịch vào Tổng giao dịch (TGD) của khách hàng
    UPDATE customer
    SET total_transaction_amount = total_transaction_amount + p_transaction_amount
    WHERE cif = p_cif;
END;
$$;
