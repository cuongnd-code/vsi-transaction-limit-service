package com.vsi;

import com.vsi.repository.ITransactionLimitRepository;
import com.vsi.repository.impl.TransactionLimitRepositoryImpl;
import com.vsi.service.ITransactionLimitService;
import com.vsi.service.impl.TransactionLimitServiceImpl;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;

public class MainApplication {

    public static void main(String[] args) {
        // Khởi tạo theo đúng kiến trúc 3 tầng: Repository -> tiêm vào Service (Constructor Injection)
        ITransactionLimitRepository repository = new TransactionLimitRepositoryImpl();
        ITransactionLimitService transactionService = new TransactionLimitServiceImpl(repository);

        System.out.println("=================================================================");
        System.out.println("   KIỂM TRA ĐẶT LỆNH GIAO DỊCH TỪ JAVA -> POSTGRESQL PROCEDURE   ");
        System.out.println("=================================================================");
        System.out.println("Dữ liệu ban đầu trong DB:");
        System.out.println("- CIF001: Tổng GD hiện tại = 60.000.000 | Hạn mức = 100.000.000 | Hạn = 2026-12-31");
        System.out.println("- CIF002: Tổng GD hiện tại = 10.000.000 | Hạn mức =  50.000.000 | Hạn = 2026-06-30\n");

        // Chốt chặn ngoài cùng duy nhất dùng try-catch để bắt lỗi tổng và thông báo rõ ràng
        try {
            // KỊCH BẢN 1: CIF001 đặt lệnh 30 triệu vào ngày 2026-12-14 (Pass, Pass => Yes, Tạo Lệnh)
            LocalDate orderDate = LocalDate.of(2026, 12, 14);
            BigDecimal amount1 = new BigDecimal("30000000");
            System.out.println("1. [Test TH1 - Cả 2 cùng Pass] CIF001 đặt lệnh 30.000.000 ngày 2026-12-14:");
            System.out.printf("   -> Thời hạn: %-4s | Hạn mức: %-4s%n",
                    transactionService.checkExpiryDate("CIF001", orderDate),
                    transactionService.checkTransactionLimit("CIF001", amount1));
            String res1 = transactionService.processOrder("LENH_001", "CIF001", amount1, orderDate);
            System.out.println("   => KẾT QUẢ: " + res1 + "\n");

            // KỊCH BẢN 2: CIF001 đặt tiếp lệnh 20 triệu (TGD đã lên 90tr + 20tr = 110tr > 100tr => Fail hạn mức)
            BigDecimal amount2 = new BigDecimal("20000000");
            System.out.println("2. [Test TH2 - Vượt hạn mức GD] CIF001 đặt tiếp lệnh 20.000.000 ngày 2026-12-14:");
            System.out.printf("   -> Thời hạn: %-4s | Hạn mức: %-4s%n",
                    transactionService.checkExpiryDate("CIF001", orderDate),
                    transactionService.checkTransactionLimit("CIF001", amount2));
            String res2 = transactionService.processOrder("LENH_002", "CIF001", amount2, orderDate);
            System.out.println("   => KẾT QUẢ: " + res2 + "\n");

            // KỊCH BẢN 3: CIF002 đặt lệnh 5 triệu (Hạn mức Pass, nhưng Thời hạn 2026-06-30 < 2026-12-14 => Fail)
            BigDecimal amount3 = new BigDecimal("5000000");
            System.out.println("3. [Test TH2 - Quá thời hạn GD] CIF002 đặt lệnh 5.000.000 ngày 2026-12-14:");
            System.out.printf("   -> Thời hạn: %-4s | Hạn mức: %-4s%n",
                    transactionService.checkExpiryDate("CIF002", orderDate),
                    transactionService.checkTransactionLimit("CIF002", amount3));
            String res3 = transactionService.processOrder("LENH_003", "CIF002", amount3, orderDate);
            System.out.println("   => KẾT QUẢ: " + res3 + "\n");

        } catch (SQLException e) {
            System.err.println("Lỗi kết nối / thực thi CSDL: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.err.println("Dữ liệu đầu vào không hợp lệ: " + e.getMessage());
        }
    }
}
