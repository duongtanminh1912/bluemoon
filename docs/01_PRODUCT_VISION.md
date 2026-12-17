# Tầm nhìn sản phẩm — BlueMoon

> Học phần IT3180 — Nhập môn Công nghệ phần mềm
> Sản phẩm: Phần mềm quản lý thu phí chung cư BlueMoon (Java Swing + MySQL)

## 1. Tuyên bố tầm nhìn

**Dành cho** Ban quản trị chung cư BlueMoon (Trưởng ban và Kế toán),
**những người** đang phải theo dõi hộ khẩu, nhân khẩu và hàng loạt khoản phí bằng sổ sách, Excel rời rạc,
**BlueMoon** là một ứng dụng desktop
**giúp** lập khoản thu một lần cho toàn bộ hộ đang ở, ghi nhận nộp tiền chính xác, biết ngay hộ nào còn nợ và xuất báo cáo theo kỳ.
**Khác với** việc ghi chép thủ công hay bảng tính,
**sản phẩm của chúng tôi** tự tính số tiền phải nộp theo diện tích, số phương tiện hoặc mức cố định, giữ vết mọi phiếu thu (kể cả phiếu đã huỷ) và bảo đảm số liệu nhất quán bằng transaction.

## 2. Vấn đề cần giải quyết

| # | Vấn đề hiện tại | Hệ quả |
| --- | --- | --- |
| 1 | Mỗi kỳ phải tính tay số tiền cho từng hộ theo diện tích, số xe | Tốn thời gian, dễ sai, khó đối chiếu |
| 2 | Không có danh sách "nghĩa vụ phải nộp" độc lập với tiền đã thu | Không trả lời được "hộ nào chưa nộp đồng nào" |
| 3 | Phiếu thu viết tay, sửa xoá không để lại dấu vết | Khó giải quyết khiếu nại, rủi ro thất thoát |
| 4 | Thông tin hộ khẩu, nhân khẩu, tạm trú/tạm vắng nằm rải rác | Báo cáo dân cư sai, không cập nhật kịp biến động |
| 5 | Khoản đóng góp tự nguyện bị trộn với khoản bắt buộc | Tỷ lệ hoàn thành bị báo sai (0%) |
| 6 | Điện, nước, internet, gửi xe thu hộ không được ghi nhận tập trung | Thiếu số liệu theo hộ, theo kỳ |

## 3. Người dùng mục tiêu và persona

| Persona | Vai trò hệ thống | Mô tả | Nhu cầu chính |
| --- | --- | --- | --- |
| Ông Minh, 55 tuổi | `TRUONG_BAN` (Trưởng ban quản trị) | Điều hành Ban quản trị, chịu trách nhiệm trước cư dân và tổ dân phố | Quản lý tài khoản thành viên Ban quản trị, nắm tổng quan tỷ lệ thu, quản lý hộ khẩu/nhân khẩu |
| Chị Lan, 32 tuổi | `KE_TOAN` (Kế toán) | Thu tiền trực tiếp tại văn phòng, quen dùng Excel | Lập khoản thu, ghi nhận nộp tiền nhanh, in biên lai, xuất danh sách hộ còn nợ để đi nhắc |

Phân quyền thực tế trong mã nguồn (`Session.laTruongBan()`, `TaiKhoanPanel`, `AuthService`):

- Chỉ `TRUONG_BAN` được thêm, sửa (đổi vai trò, khoá/mở) tài khoản và đặt lại mật khẩu cho người khác.
- Không được khoá hoặc hạ cấp Trưởng ban **duy nhất** đang hoạt động (`AuthService.capNhat`).
- Cả hai vai trò dùng được mọi nghiệp vụ còn lại (hộ khẩu, nhân khẩu, khoản thu, thu phí, thống kê, tạm trú/tạm vắng, phương tiện, hoá đơn điện nước) và tự đổi mật khẩu của mình.

## 4. Tính năng chính

1. **Xác thực & tài khoản:** đăng nhập/đăng xuất, đổi mật khẩu, mật khẩu băm PBKDF2 có salt (`PasswordUtil`), quản lý tài khoản theo vai trò.
2. **Dân cư:** hộ khẩu (gắn căn hộ, chủ hộ), nhân khẩu, biến động nhân khẩu (chuyển đến, chuyển đi, sinh, tử, tách hộ), tạm trú/tạm vắng.
3. **Khoản thu:** bắt buộc hoặc tự nguyện; 3 cách tính `THEO_DIEN_TICH`, `THEO_SO_LUONG`, `SO_TIEN_CO_DINH`; tự phát sinh bảng `phai_thu` cho mọi hộ đang ở trong một transaction.
4. **Thu phí:** ghi nhận nộp đủ/nộp một phần, đóng góp tự nguyện, mã phiếu tự sinh `PTyyyyMM-nnnn`, xem/in biên lai có số tiền bằng chữ, huỷ phiếu mềm (`da_huy = 1`).
5. **Công nợ & thống kê:** công nợ theo hộ, thống kê theo kỳ (phải thu, đã thu, còn nợ, tỷ lệ), biểu đồ cột, danh sách hộ chưa nộp, xuất CSV mở được bằng Excel.
6. **v2.0:** quản lý phương tiện (phục vụ phí gửi xe `THEO_SO_LUONG`), hoá đơn điện/nước/internet theo hộ và kỳ.

## 5. Tiêu chí thành công

| Tiêu chí | Chỉ số đo |
| --- | --- |
| Tính phí chính xác | 100% ca kiểm thử công thức trong `KiemThuNghiepVu` đạt (105/105 ca) |
| Nhất quán dữ liệu | Không có phiếu thu nào làm lệch `phai_thu.so_tien_da_nop`; tạo khoản thu hoặc thu tiền lỗi giữa chừng đều rollback toàn bộ |
| Hiệu quả | Tạo một khoản thu cho toàn bộ hộ đang ở chỉ bằng một thao tác; ghi nhận một lần nộp tiền dưới 30 giây |
| Truy vết | Mọi phiếu thu (kể cả đã huỷ) vẫn xem được trong lịch sử kèm lý do huỷ |
| Dễ dùng | Người dùng mới thực hiện được 4 luồng chính (đăng nhập, tạo khoản thu, thu phí, thống kê) sau 15 phút hướng dẫn |
| Bảo mật | Không lưu mật khẩu dạng rõ; thông báo đăng nhập sai không tiết lộ tài khoản có tồn tại hay không |

## 6. Phạm vi phát hành

| Phiên bản | Sprint | Phạm vi |
| --- | --- | --- |
| **v1.0** | Sprint 1 | Đăng nhập, đổi mật khẩu, quản lý tài khoản; hộ khẩu, nhân khẩu, biến động, căn hộ; khoản thu (3 cách tính, bắt buộc/tự nguyện); thu phí, huỷ phiếu, biên lai, công nợ; thống kê + biểu đồ; xuất CSV. Giao diện 6 tab: Hộ khẩu, Nhân khẩu, Khoản thu, Thu phí, Thống kê, Tài khoản. |
| **v2.0** | Sprint 2 | Thêm 3 tab: Tạm trú / Tạm vắng (`TamTruTamVangPanel`), Phương tiện (`PhuongTienPanel`), Hoá đơn điện nước (`HoaDonDichVuPanel`); hoàn thiện bộ kiểm thử, tài liệu Scrum, dữ liệu mẫu. |

**Ngoài phạm vi:** ứng dụng web/di động, cổng thanh toán trực tuyến, gửi thông báo cho cư dân, xuất `.xlsx` gốc (hiện xuất `.csv`, có hướng dẫn mở rộng bằng Apache POI trong `README.md`).

## 7. Ràng buộc

| Loại | Ràng buộc |
| --- | --- |
| Nền tảng | Ứng dụng desktop Java Swing, chạy trên Windows/macOS/Linux có JRE |
| Ngôn ngữ | Java 17 (dùng `record`, `switch` biểu thức, text block) |
| CSDL | MySQL 8.0.16 trở lên (dùng ràng buộc `CHECK`), bảng mã `utf8mb4`, 12 bảng (`database/01_schema.sql`) |
| Thư viện | Chỉ một phụ thuộc ngoài: MySQL Connector/J; băm mật khẩu, CSV, biểu đồ, in đều dùng thư viện chuẩn JDK |
| Kiến trúc | 3 lớp `view` → `service` → `dao`; **không có câu SQL nào ngoài package `dao`** |
| Build | Maven (`mvn clean package` → `target/bluemoon.jar`) |
| Thời hạn | Bảo vệ đồ án trước 17/12/2026 |
