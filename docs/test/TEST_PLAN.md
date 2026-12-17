# Kế hoạch kiểm thử — BlueMoon

| Mục | Nội dung |
| --- | --- |
| Dự án | BlueMoon — phần mềm quản lý thu phí chung cư (Java 17 Swing + MySQL) |
| Phiên bản kiểm thử | Commit `eecb84c` (HEAD) và working tree ngày 2026-12-17. Working tree gồm thay đổi v2.0 chưa commit (Tạm trú/Tạm vắng, Phương tiện, Hóa đơn điện nước) và đợt sửa 15 lỗi trong `BUG_REPORT.md`. Kết quả từng vòng ghi ở `TEST_REPORT.md` |
| Người lập | TV? (điền tên) |
| Ngày lập | 2026-12-17 |
| Tài liệu liên quan | `TEST_CASES.md`, `TEST_SCENARIOS.md`, `TEST_DATA.md`, `TEST_REPORT.md`, `BUG_REPORT.md`, `REGRESSION_CHECKLIST.md`, `../02_PRODUCT_BACKLOG.md` |

---

## 1. Mục tiêu

1. Xác nhận các luồng nghiệp vụ chính chạy đúng yêu cầu đề bài và Product Backlog (PBI-01 → PBI-21): đăng nhập, quản lý hộ khẩu – nhân khẩu, tạo khoản thu, thu phí, thống kê.
2. Kiểm tra tính toàn vẹn dữ liệu khi thao tác trên CSDL thật: transaction, khoá dòng `SELECT … FOR UPDATE`, ràng buộc khoá ngoại.
3. Phát hiện và ghi nhận lỗi để nhóm sửa trước khi nộp và bảo vệ.

## 2. Phạm vi

### 2.1. Trong phạm vi

| Module | Mã | Chức năng được kiểm thử | PBI |
| --- | --- | --- | --- |
| Đăng nhập | AUTH | Đăng nhập, khoá tài khoản, đổi mật khẩu, băm PBKDF2 | 01, 02 |
| Tài khoản | TK | Đăng ký, sửa, khoá, phân quyền, đặt lại mật khẩu | 03 |
| Hộ khẩu | HK | Thêm/sửa/xoá/tìm hộ, danh mục căn hộ | 04, 05 |
| Nhân khẩu | NK | Thêm/sửa/xoá/tìm nhân khẩu, CCCD | 06 |
| Biến động | BD | Chuyển đến/đi, sinh, tử, tách hộ | 07 |
| Tạm trú/tạm vắng | TTV | Thêm/xoá, đổi trạng thái `TAM_VANG` | 08 |
| Khoản thu | KT | Tạo khoản thu, 3 cách tính, phát sinh `phai_thu`, sửa/xoá | 09, 10, 11 |
| Thu phí | TP | Nộp một phần/đủ, đóng góp, huỷ phiếu, biên lai, đồng thời | 12–16 |
| Thống kê | TKE | Tổng quan, chi tiết, hộ chưa nộp, biểu đồ, xuất CSV | 17–19 |
| Phương tiện | PT | Thêm/sửa/xoá/ngừng gửi xe | 20 |
| Hóa đơn điện nước | HD | Thêm/sửa/xoá hóa đơn điện, nước, internet | 21 |

### 2.2. Ngoài phạm vi

- Hiệu năng với khối lượng lớn (hàng nghìn hộ), kiểm thử tải.
- Bảo mật chuyên sâu (pentest), SQL injection ngoài phạm vi các câu lệnh `PreparedStatement` đã dùng.
- Xuất `.xlsx` (PBI-24 — Won't).
- Tương thích nhiều hệ điều hành ngoài macOS (nhóm chỉ chạy trên máy phát triển).

## 3. Các mức kiểm thử

| Mức | Mục đích | Cách làm | Công cụ / tệp |
| --- | --- | --- | --- |
| Unit (đơn vị) | Kiểm tra hàm thuần không cần CSDL: công thức tính phí, chuyển trạng thái, đọc tiền/ngày, đọc số thành chữ, kiểm tra hợp lệ, CSV | Tự động, chạy bằng `main` | `src/test/java/com/bluemoon/KiemThuNghiepVu.java` |
| Integration (tích hợp) | Gọi tầng `service` → `dao` → MySQL thật; kiểm tra transaction, khoá dòng, ràng buộc, số liệu thống kê | Tự động, mỗi nhóm ca tự dựng lại CSDL từ script | `src/test/java/com/bluemoon/KiemThuTichHop.java` + MySQL 8.4 Docker |
| System (hệ thống) | Chạy ứng dụng Swing hoàn chỉnh, thao tác qua giao diện theo ca kiểm thử | Thủ công | `TEST_CASES.md` (các ca giao diện), `TEST_SCENARIOS.md` |
| Acceptance (chấp nhận) | Đối chiếu với yêu cầu đề bài và tiêu chí chấp nhận của PBI; demo với giảng viên/“khách hàng” | Thủ công, theo kịch bản end-to-end | `TEST_SCENARIOS.md`, `../02_PRODUCT_BACKLOG.md` |

## 4. Môi trường kiểm thử

| Thành phần | Cấu hình |
| --- | --- |
| Máy | macOS (Darwin 27), Apple Silicon (aarch64) |
| JDK | Temurin OpenJDK 25.0.4.1 (mã nguồn biên dịch được với JDK ≥ 17 theo `pom.xml`) |
| CSDL | MySQL 8.4.13 trong Docker, container `bluemoon-mysql-test`, cổng `3307`, mật khẩu root `test` |
| Driver | `mysql-connector-j-8.3.0.jar` (trong `~/.m2`) |
| Cấu hình kết nối kiểm thử | File `db.properties` riêng đặt ở thư mục tạm, đưa lên đầu classpath. **Không sửa** `src/main/resources/db.properties` (giữ mật khẩu rỗng khi nộp). |
| Dữ liệu | `database/01_schema.sql` + `database/02_du_lieu_mau.sql` (xem `TEST_DATA.md`) |
| Ngày hệ thống | 2026-12-17 (các kiểm tra “ngày không được ở tương lai” dựa trên `LocalDate.now()`) |

## 5. Công cụ

- `javac` / `java` (không cần Maven để chạy kiểm thử); Maven `mvn clean package` để đóng gói.
- Docker Desktop, image `mysql:8.4`.
- MySQL CLI trong container (`docker exec … mysql`) để đối chiếu dữ liệu.
- Bộ kiểm thử tự viết dạng `main` (không dùng JUnit để project chỉ phụ thuộc một thư viện ngoài là driver JDBC).

## 6. Tiêu chí bắt đầu (entry criteria)

- Mã nguồn biên dịch không lỗi bằng `javac -encoding UTF-8`.
- Script `01_schema.sql` và `02_du_lieu_mau.sql` chạy thành công trên MySQL 8.0.16+.
- `KiemThuNghiepVu` đạt 100% (không cần CSDL) — làm “smoke test” trước khi chạy tích hợp.
- Container MySQL kiểm thử đã sẵn sàng (`mysqladmin ping` trả về `mysqld is alive`).

## 7. Tiêu chí kết thúc (exit criteria)

- 100% ca unit đạt.
- 100% ca tích hợp đã được chạy; mọi ca trượt đều có BUG tương ứng trong `BUG_REPORT.md`.
- Không còn lỗi mức **Cao** ở trạng thái Mở trước ngày nộp/bảo vệ (hoặc có quyết định chấp nhận rủi ro bằng văn bản của nhóm).
- Các ca thủ công mức ưu tiên Must đã chạy ít nhất một lần trên bản phát hành cuối.
- `TEST_REPORT.md` được cập nhật với kết quả thực tế.

## 8. Tiêu chí tạm dừng / tiếp tục

- Tạm dừng nếu không biên dịch được hoặc không kết nối được CSDL kiểm thử; tiếp tục khi build xanh trở lại.
- Tạm dừng kiểm thử module nếu có lỗi chặn (blocker) làm không vào được màn hình.

## 9. Rủi ro và biện pháp

| # | Rủi ro | Ảnh hưởng | Biện pháp |
| --- | --- | --- | --- |
| R1 | Chạy nhầm bộ tích hợp vào CSDL thật (bộ này `DROP DATABASE bluemoon`) | Mất dữ liệu | Bộ kiểm thử từ chối chạy nếu thiếu `-Dbluemoon.tichhop.choPhepReset=true`; dùng cổng 3307 riêng; README cảnh báo |
| R2 | Mã nguồn đang được thành viên khác sửa cùng lúc | Build vỡ tạm thời, kết quả không ổn định | Chạy lại sau khi build xanh; ghi rõ phiên bản (HEAD hay working tree) trong báo cáo |
| R3 | Lỗi tương tranh chỉ xuất hiện ngẫu nhiên | Bỏ sót lỗi | Dùng `CyclicBarrier` cho 2 luồng xuất phát cùng lúc, lặp 5 vòng; chạy bộ tích hợp 3 lần |
| R4 | Kiểm thử phụ thuộc ngày hệ thống | Kết quả khác khi chạy tháng khác | Mã phiếu kỳ vọng được tính từ `LocalDate.now()`; dữ liệu kỳ 2026-09 cố định |
| R5 | Không có người kiểm thử giao diện độc lập | Bỏ sót lỗi GUI | Mỗi thành viên chạy chéo ca GUI của module người khác |
| R6 | Thiếu thời gian trước hạn nộp | Ca thủ công chưa chạy | Ưu tiên ca Must; ghi trung thực “Chưa chạy” trong báo cáo |

## 10. Lịch trình (dự kiến)

| Giai đoạn | Thời gian | Kết quả |
| --- | --- | --- |
| Lập kế hoạch, viết ca kiểm thử | 2026-12-17 | `TEST_PLAN.md`, `TEST_CASES.md`, `TEST_SCENARIOS.md` |
| Kiểm thử unit + tích hợp tự động (vòng 1) | 2026-12-17 (đã làm: 250/11) | `TEST_REPORT.md`, `BUG_REPORT.md` |
| Sửa lỗi + kiểm thử lại tự động (vòng 2) | 2026-12-17 (đã làm: 272/0, chưa commit) | Bản sửa trong working tree |
| Commit bản sửa, chạy lại trên commit | 2026-12-18 | Mã commit trong `TEST_REPORT.md` |
| Kiểm thử hệ thống thủ công (GUI) | 2026-12-21 → 2026-12-22 | Cập nhật cột “Kết quả thực tế” |
| Kiểm thử hồi quy + chấp nhận | 2026-12-23 | `REGRESSION_CHECKLIST.md` tích đủ |
| Chốt báo cáo | 2026-12-24 | Bản cuối `TEST_REPORT.md` |

## 11. Vai trò

| Thành viên | Vai trò | Module phụ trách kiểm thử |
| --- | --- | --- |
| TV1 (điền tên) | Trưởng nhóm kiểm thử, duyệt kế hoạch và báo cáo | AUTH, TK, TKE |
| TV2 (điền tên) | Kiểm thử viên | HK, NK, BD, TTV |
| TV3 (điền tên) | Kiểm thử viên | KT, TP |
| TV4 (điền tên) | Kiểm thử viên, phụ trách môi trường Docker/CSDL | PT, HD, hồi quy |

## 12. Sản phẩm bàn giao

`TEST_PLAN.md`, `TEST_CASES.md`, `TEST_SCENARIOS.md`, `TEST_DATA.md`, `TEST_REPORT.md`, `BUG_REPORT.md`, `REGRESSION_CHECKLIST.md`, nhật ký chạy trong `ket_qua/`, mã nguồn kiểm thử `KiemThuNghiepVu.java`, `KiemThuTichHop.java`.
