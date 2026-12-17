# Dữ liệu kiểm thử — BlueMoon

Ngày cập nhật: 2026-12-17.

## 1. Nguồn dữ liệu

| Tệp | Vai trò |
| --- | --- |
| `database/01_schema.sql` | `DROP DATABASE IF EXISTS bluemoon` rồi tạo lại 12 bảng, ràng buộc `CHECK`, khoá ngoại, chỉ mục. Đợt sửa lỗi 2026-12-17 đã thêm: cột `phieu_thu.ly_do_huy`, `ngay_huy`, `nguoi_huy_id`; `UNIQUE uq_hokhau_chuho (chu_ho_id)`; khoá ngoại `fk_biendong_hokhau_cu/moi` (ON DELETE SET NULL) |
| `database/02_du_lieu_mau.sql` | Dữ liệu mẫu dùng cho demo, kiểm thử thủ công và làm **trạng thái gốc** cho kiểm thử tích hợp |
| `src/test/java/com/bluemoon/KiemThuTichHop.java` | Trước **mỗi nhóm** ca, gọi `datLaiCsdl()` chạy lại hai script trên → mọi nhóm bắt đầu từ cùng dữ liệu, chạy lặp lại được. Cuối bộ kiểm thử nạp lại dữ liệu mẫu lần nữa để CSDL trở về trạng thái demo |
| `src/test/java/com/bluemoon/KiemThuNghiepVu.java` | Không dùng CSDL; tự tạo đối tượng trong bộ nhớ |

Kiểm tra nhanh sau khi nạp (dòng `SELECT` cuối script): 9 hộ đang ở, 15 nhân khẩu, 4 khoản thu, 27 dòng phải thu, 19 phiếu thu, 7 phương tiện, 16 hoá đơn dịch vụ.

## 2. Mô tả dữ liệu mẫu (`02_du_lieu_mau.sql`)

### 2.1. Tài khoản

| id | Tên đăng nhập | Mật khẩu | Vai trò | Ghi chú |
| --- | --- | --- | --- | --- |
| 1 | admin | admin123 | TRUONG_BAN | Trưởng ban duy nhất → dùng kiểm thử “không khoá Trưởng ban cuối cùng” |
| 2 | ketoan | ketoan123 | KE_TOAN | Người thu của hầu hết phiếu mẫu |

Mật khẩu lưu dạng `pbkdf2$120000$<salt>$<hash>`.

### 2.2. Căn hộ và hộ khẩu

| Căn | Tầng | m² | Loại | Trạng thái | Hộ | Chủ hộ | Số NK |
| --- | --- | --- | --- | --- | --- | --- | --- |
| K101 | 1 | 45,00 | KIOT | DANG_O | HK001 (id 1) | Lê Văn Hùng | 1 |
| 0601 | 6 | 75,50 | CAN_HO | DANG_O | HK002 (id 2) | Phạm Minh Tuấn | 3 |
| 0602 | 6 | 92,00 | CAN_HO | DANG_O | HK003 (id 3) | Trần Quốc Bảo | 2 |
| 0603 | 6 | 68,00 | CAN_HO | DANG_O | HK004 (id 4) | Vũ Thị Mai | 2 (1 tạm vắng) |
| 1201 | 12 | 75,50 | CAN_HO | DANG_O | HK005 (id 5) | Hoàng Văn Nam | 1 |
| 1202 | 12 | 92,00 | CAN_HO | DANG_O | HK006 (id 6) | Bùi Thị Thu | 2 |
| 1203 | 12 | 68,33 | CAN_HO | DANG_O | HK007 (id 7) | Đặng Hữu Phước | 1 |
| 1801 | 18 | 110,00 | CAN_HO | DANG_O | HK008 (id 8) | Lý Thị Kim | 1 |
| 1802 | 18 | 85,00 | CAN_HO | **TRONG** | — | — | — |
| 3001 | 30 | 180,00 | PENTHOUSE | DANG_O | HK009 (id 9) | Trịnh Đại Dương | 2 |

Điểm đáng chú ý cho kiểm thử:

- Căn **1203 = 68,33 m²** tạo số lẻ để kiểm tra làm tròn (68,33 × 8.500 = 580.805; × 7.000 = 478.310).
- Căn **1802** là căn trống duy nhất → dùng cho ca thêm hộ.
- Tổng diện tích các căn đang ở = **806,33 m²**.

### 2.3. Nhân khẩu, biến động, tạm trú/tạm vắng

- 15 nhân khẩu; 2 trẻ em không có CCCD (id 4 Phạm Minh Anh, id 11 Bùi Gia Bảo) → kiểm tra CCCD NULL.
- Vũ Đức Thành (id 8, HK004) đang `TAM_VANG` (đi học TP.HCM, 2025-09-01 → 2026-06-30).
- 3 biến động: SINH (id 11), CHUYEN_DEN (id 13), CHUYEN_DI (id 8 — lưu ý dữ liệu mẫu ghi CHUYEN_DI nhưng trạng thái người này là TAM_VANG).
- 2 tạm trú: Nguyễn Thị Hoa ở HK005, Lê Quang Huy ở HK009.
- CCCD dùng để thử trùng: `001078001234` (Lê Văn Hùng), `001085002345` (Phạm Minh Tuấn).

### 2.4. Phương tiện

| Hộ | Xe máy | Ô tô |
| --- | --- | --- |
| HK002 | 29A1-12345, 29A1-12346 | 30G-88888 |
| HK003 | 29B2-23456 | — |
| HK005 | 29C3-34567 | — |
| HK009 | 29D4-45678 | 30H-99999 |

Tổng 5 xe máy, 2 ô tô, tất cả đang gửi (`ngay_ngung` NULL).

### 2.5. Khoản thu, phải thu, phiếu thu

| id | Khoản | Loại | Cách tính | Đơn giá | Kỳ | Trạng thái | Phải thu |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | Phí dịch vụ | BAT_BUOC | THEO_DIEN_TICH | 8.500 | 2026-09 | DANG_THU | 9 dòng (`phai_thu` id 1–9), tổng 6.853.805 |
| 2 | Phí quản lý | BAT_BUOC | THEO_DIEN_TICH | 7.000 | 2026-09 | DANG_THU | 9 dòng (id 10–18), tổng 5.644.310 |
| 3 | Quỹ vì người nghèo | TU_NGUYEN | SO_TIEN_CO_DINH | 0 | 2026-09 | DANG_THU | không có dòng |
| 4 | Phí dịch vụ | BAT_BUOC | THEO_DIEN_TICH | 8.500 | 2026-08 | DA_DONG | 9 dòng (id 19–27), tất cả DA_NOP_DU |

`phai_thu` id = (khoản − 1) × 9 + id hộ, ví dụ id 5 = Phí dịch vụ 09 của HK005; id 13 = Phí quản lý 09 của HK004 (476.000).

Trạng thái kỳ 2026-09:

| Hộ | Phí dịch vụ (khoản 1) | Phí quản lý (khoản 2) | Đóng góp (khoản 3) |
| --- | --- | --- | --- |
| HK002 | Đã nộp đủ 641.750 | Đã nộp đủ 528.500 | 500.000 |
| HK003 | Đã nộp đủ 782.000 | Đã nộp đủ 644.000 | 200.000 |
| HK004 | Nộp một phần 300.000 / 578.000 | Chưa nộp | — |
| HK006 | Chưa nộp | Chưa nộp | 300.000 |
| HK009 | Đã nộp đủ 1.530.000 | Chưa nộp | 2.000.000 |
| HK001, 005, 007, 008 | Chưa nộp | Chưa nộp | — |

19 phiếu thu: `PT202609-0001` → `0010` (10 phiếu tháng 9, gồm 4 phiếu đóng góp) và `PT202608-0001` → `0009` (tháng 8).

**Số liệu chuẩn để đối chiếu thống kê kỳ 2026-09** (đã kiểm chứng bằng IT-TKE-01..09):

| Chỉ tiêu | Giá trị |
| --- | --- |
| Tổng phải thu (bắt buộc) | 12.498.115 |
| Tổng đã thu (bắt buộc) | 4.426.250 |
| Còn nợ | 8.071.865 |
| Tỷ lệ hoàn thành | 35,4% |
| Đóng góp tự nguyện | 4 hộ, 3.000.000, trung bình 750.000, tham gia “4 / 9 hộ (44%)” |
| Thu theo tháng (phiếu chưa huỷ) | 2026-08: 6.853.805; 2026-09: 7.426.250 |
| Hộ chưa nộp đủ Phí dịch vụ 09 | 6 hộ |

### 2.6. Hoá đơn dịch vụ (v2.0)

16 hoá đơn kỳ 2026-10 (9) và 2026-11 (7):

| Kỳ | Điện | Nước | Internet |
| --- | --- | --- | --- |
| 2026-10 | 4.537.500 | 441.000 | 550.000 |
| 2026-11 | 4.720.000 | 149.000 | 220.000 |

## 3. Fixture do bộ tích hợp tự tạo

Mỗi nhóm bắt đầu từ dữ liệu mẫu, sau đó tạo thêm:

| Nhóm | Dữ liệu tạo thêm |
| --- | --- |
| AUTH | Khoá/mở `ketoan` bằng SQL; đổi mật khẩu ketoan → `matkhaumoi1` |
| TK | Tài khoản `thuquy / thuquy123` (sau đặt lại `datlai1234`); thử tạo `hacker1` |
| HK | Hộ HK010 (căn 1802), HK011, HK012 + 1 nhân khẩu CCCD `001200000099`; khoản “Phí vệ sinh” 30.000 kỳ 2026-12; căn hộ 2001 (tầng 20, 88,8 m²) |
| NK | Đặng Thị Hoa `001200000001` và 3 trẻ không CCCD trong HK007 |
| BD | Biến động trên nhân khẩu id 2, 3, 4, 5, 15. Từ vòng 2, TACH_HO/CHUYEN_DEN phải có hộ mới (ví dụ người id 4 tách sang HK005) |
| TTV | Tạm trú Hồ Văn Khách (HK003); tạm vắng Đỗ Thị Hạnh (id 6) |
| BS | Đóng/mở khoản 1 và 3; hai khoản “Phí thử …” để thử sửa trùng tên; tạm vắng cho người không thường trú |
| KT | Các khoản kỳ 2026-12: Phí dịch vụ 10.000 đ/m², Phí lẻ 1.234,5, Phí thang máy 50.000, Phí gửi xe máy 70.000, Phí gửi ô tô 1.200.000, Quỹ khuyến học, Phí bảo trì 10.000; Phí dịch vụ kỳ 2026-10; 1 xe máy đã ngừng `29Z9-00000` cho HK001 |
| TP | Phiếu ngày hôm nay (`PT202612-…`) và một phiếu ngày 2026-09-25 (`PT202609-0011`) |
| TP đồng thời | Nhiều phiếu 1.000 đ trên `phai_thu` 1, 5–8, 14–18; phiếu 200.000 + 50.000 trên `phai_thu` 10 |
| TKE | Nộp `phai_thu` 1 (382.500), 4 (278.000), 10 (100.000, sau huỷ); đóng góp 100.000 của HK005 |
| PT | Xe `29E5-56789` (sau đổi thành ô tô `30E-555.55`) cho HK004; ngừng xe `29A1-12346` |
| HD | Hoá đơn HK004 kỳ 2026-12: điện 450.000 (sau 480.000), nước 90.000 |

Mã phiếu kỳ vọng được tính từ ngày chạy (`LocalDate.now()`), nên bộ kiểm thử chạy đúng ở bất kỳ tháng nào; số liệu kỳ 2026-09 là cố định.

## 4. Cấu hình kết nối kiểm thử

Tệp `db.properties` **riêng cho kiểm thử** (không commit), đặt ở thư mục tạm và để lên đầu classpath:

```properties
db.url=jdbc:mysql://localhost:3307/bluemoon?createDatabaseIfNotExist=true&useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Ho_Chi_Minh
db.user=root
db.password=test
```

`src/main/resources/db.properties` giữ nguyên mật khẩu rỗng.
