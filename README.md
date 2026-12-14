# Transaction Limit Management Service (`vsi-transaction-limit-service`)

Dự án Java JDBC kết hợp **PostgreSQL Stored Procedures** xử lý nghiệp vụ kiểm tra **Thời hạn giao dịch**, **Hạn mức giao dịch (HMGD)** và **Đặt lệnh giao dịch** theo mã định danh khách hàng (`CIF`).

## Kiến trúc dự án (3-Layer Architecture)

```text
vsi-transaction-limit-service/
├── lib/
│   └── postgresql-42.7.11.jar                  # PostgreSQL JDBC Driver
├── sql/
│   └── init_trading_schema.sql                 # DDL tạo bảng, dữ liệu mẫu & 3 Stored Procedures
├── src/com/vsi/
│   ├── MainApplication.java                    # Điểm chạy chương trình & chốt chặn try-catch tổng
│   ├── config/
│   │   └── DatabaseConnection.java             # Quản lý kết nối JDBC tới PostgreSQL
│   ├── constant/
│   │   └── AppConstants.java                   # Lớp hằng số chuẩn Clean Code (final class + private constructor)
│   ├── repository/
│   │   ├── ITransactionLimitRepository.java    # Interface tầng Repository
│   │   └── impl/
│   │       └── TransactionLimitRepositoryImpl.java # Gọi Stored Procedures qua JDBC CallableStatement
│   └── service/
│       ├── ITransactionLimitService.java       # Interface tầng Service
│       └── impl/
│           └── TransactionLimitServiceImpl.java # Xử lý nghiệp vụ thuần túy, Validation & Constructor Injection
└── run.bat                                     # Script biên dịch & chạy nhanh trên Windows
```

## Cấu trúc Cơ sở dữ liệu (`trading_management`)

1. **`transaction_limit_category`** *(Danh mục HMGD)*: `id`, `limit_amount`, `expiry_date`
2. **`customer`** *(Khách hàng)*: `id`, `customer_code`, `cif` (UNIQUE), `total_transaction_amount`, `limit_category_id`
3. **`trading_order`** *(Lệnh giao dịch)*: `id`, `order_code`, `cif`, `transaction_amount`, `order_date`

### Các Stored Procedures
- `sp_check_expiry_date(p_cif, p_order_date, INOUT p_result)`: Kiểm tra `expiry_date >= order_date` (`Pass` / `Fail`).
- `sp_check_transaction_limit(p_cif, p_transaction_amount, INOUT p_result)`: Kiểm tra `TGD + transaction_amount <= limit_amount` (`Pass` / `Fail`).
- `sp_create_trading_order(p_order_code, p_cif, p_transaction_amount, p_order_date)`: Lưu lệnh mới và cộng dồn `total_transaction_amount` trong cùng Transaction khi cả 2 điều kiện đạt `Pass`.

## Hướng dẫn chạy

1. Chạy file `sql/init_trading_schema.sql` trên **PostgreSQL** (`pgAdmin 4` hoặc `psql`).
2. Cấu hình biến môi trường `DB_PASSWORD` (hoặc cập nhật `DB_PASSWORD` trong `AppConstants.java`).
3. Chạy `run.bat` hoặc chạy `com.vsi.MainApplication` từ IntelliJ IDEA.
