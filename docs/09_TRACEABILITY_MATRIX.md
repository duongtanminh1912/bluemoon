# 09 — Ma trận truy vết yêu cầu (Traceability Matrix)

Ma trận nối mỗi hạng mục backlog (PBI) với user story, mã nguồn hiện thực và ca kiểm thử chứng minh. Đọc theo hàng: một yêu cầu → ở đâu trong code → được kiểm bằng gì.

Nguồn: [02_PRODUCT_BACKLOG.md](02_PRODUCT_BACKLOG.md), [03_USER_STORIES.md](03_USER_STORIES.md), [test/TEST_CASES.md](test/TEST_CASES.md), `src/test/java/com/bluemoon/KiemThuNghiepVu.java` (kiểm thử đơn vị, ký hiệu **UT**) và `KiemThuTichHop.java` (kiểm thử tích hợp có CSDL, ký hiệu **IT-…**).

Kết quả lần chạy gần nhất (17/12/2026): UT **105/105 đạt**, IT **272/272 đạt** (log trong [test/ket_qua/](test/ket_qua/)). Ca giao diện (GUI) trong TEST_CASES là kiểm thử thủ công, **chưa chạy**.

## 1. PBI → User story → Mã nguồn → Kiểm thử

| PBI | Tên | User story | Lớp hiện thực chính | Kiểm thử tự động | Ca thủ công (TEST_CASES) | Trạng thái |
|---|---|---|---|---|---|---|
| PBI-01 | Đăng nhập / đăng xuất | US-01, US-02 | `AuthService.dangNhap`, `LoginFrame`, `Session`, `PasswordUtil`, `TaiKhoanDAO` | UT "Băm mật khẩu" (8); IT-AUTH-01..07, IT-AUTH-14 | AUTH-* | Đạt |
| PBI-02 | Đổi mật khẩu | US-03 | `AuthService.doiMatKhau`, `DoiMatKhauDialog` | IT-AUTH-08..13 | AUTH-* | Đạt |
| PBI-03 | Tài khoản & phân quyền | US-04..US-07 | `AuthService` (`dangKy`, `capNhat`, `datLaiMatKhau`), `TaiKhoanPanel`, `TaiKhoanDialog` | IT-TK-01..13 (gồm chặn leo thang quyền) | TK-* | Đạt |
| PBI-04 | Quản lý hộ khẩu | US-08..US-10 | `HoKhauService`, `HoKhauDAO`, `HoKhauPanel`, `HoKhauDialog` | IT-HK-01..17 | HK-* | Đạt |
| PBI-05 | Danh mục căn hộ | US-08 | `CanHoDAO`, `HoKhauService.themCanHo`, `CanHoDialog` | UT "Đọc diện tích căn hộ" (6); IT-HK (căn hộ trống, trùng số) | HK-* | Đạt |
| PBI-06 | Quản lý nhân khẩu | US-11..US-13 | `HoKhauService`, `NhanKhauDAO`, `NhanKhauPanel`, `NhanKhauDialog` | IT-NK-01..13 | NK-* | Đạt |
| PBI-07 | Biến động nhân khẩu | US-14, US-15 | `HoKhauService.ghiNhanBienDong`, `BienDongDAO`, `BienDongDialog` | IT-BD-01..10 | BD-* | Đạt |
| PBI-08 | Tạm trú / tạm vắng | US-16..US-18 | `TamTruTamVangPanel`, `TamTruDialog`, `TamVangDialog`, `HoKhauService` (`themTamTru`, `themTamVang`, `xoaTamVang`), `TamTruTamVangDAO` | UT "Hiệu lực tạm trú" (4); IT-TTV-01..10; IT-BS-06 | TTV-* | Đạt |
| PBI-09 | Tạo khoản thu & phát sinh phải thu | US-19, US-20 | `KhoanThuService.taoKhoanThu`, `KhoanThuDAO`, `PhaiThuDAO.phatSinhHangLoat` | UT "Kiểm tra hợp lệ khi tạo khoản thu" (7); IT-KT-01..20 | KT-* | Đạt |
| PBI-10 | Ba cách tính phí | US-21, US-22 | `KhoanThuService.tinhSoTien`, `HoKhauDAO.findDangO` | UT "Công thức tính số tiền phải nộp" (8); IT-KT | KT-* | Đạt |
| PBI-11 | Sửa / xoá / đóng khoản thu | US-23 | `KhoanThuService` (`capNhat`, `xoa`, `dongKhoanThu`, `moLaiKhoanThu`), `KhoanThuPanel` | IT-KT; IT-BS-01..05 | KT-* | Đạt |
| PBI-12 | Nộp tiền khoản bắt buộc | US-24 | `ThuPhiService.ghiNhanNop`, `PhaiThuDAO`, `PhieuThuDAO` (`khoaSinhMa`, `sinhMaPhieu`), `PhaiThu.tinhTrangThai` | UT "Chuyển trạng thái" (8), "Đọc số tiền và ngày" (11); IT-TP-01..23 (gồm nộp đồng thời) | TP-* | Đạt |
| PBI-13 | Đóng góp tự nguyện | US-25 | `ThuPhiService.ghiNhanDongGop`, `DongGopDialog` | IT-TP; IT-BS-03 | TP-* | Đạt |
| PBI-14 | Huỷ phiếu thu | US-27 | `ThuPhiService.huyPhieu`, `PhieuThuDAO` (`findByIdForUpdate`, `danhDauHuy`) | IT-TP-11 (lý do, người huỷ, ngày huỷ), huỷ hai lần | TP-* | Đạt |
| PBI-15 | Biên lai | US-26 | `BienLaiDialog`, `DocSoUtil`, `CurrencyUtil` | UT "Đọc số tiền thành chữ" (10) | TP-* | Đạt |
| PBI-16 | Công nợ & lịch sử nộp | US-28 | `ThuPhiService` (`layCongNoConLai`, `layLichSuNop`), `CongNoTableModel`, `PhieuThuTableModel` | IT-TP | TP-* | Đạt |
| PBI-17 | Thống kê theo kỳ + biểu đồ | US-29 | `ThongKeService`, `ThongKeDAO`, `ThongKePanel`, `BieuDoCot` | UT "Tỷ lệ hoàn thành" (5); IT-TKE-01..13 | TKE-* | Đạt |
| PBI-18 | Hộ chưa nộp | US-30 | `ThongKeService.hoChuaNop`, `PhaiThuDAO.findHoChuaNop` | IT-TKE | TKE-* | Đạt |
| PBI-19 | Xuất CSV | US-31 | `CsvExporter`, `ThongKeService` (`xuatThongKe`, `xuatHoChuaNop`) | UT "Xuất báo cáo ra CSV" (6); IT-TKE | TKE-* | Đạt |
| PBI-20 | Phương tiện | US-22, US-32 | `PhuongTienPanel`, `PhuongTienDialog`, `DichVuService`, `PhuongTienDAO`, `PhuongTien` | UT "Kiểm tra phương tiện" (19); IT-PT-01..15 | PT-* | Đạt |
| PBI-21 | Hoá đơn điện, nước, internet | US-33 | `HoaDonDichVuPanel`, `HoaDonDialog`, `DichVuService`, `HoaDonDichVuDAO`, `HoaDonDichVu` | UT "Kiểm tra hoá đơn dịch vụ" (13); IT-HD-01..14 | HD-* | Đạt |
| PBI-22 | Kiểm thử tự động | US-34 | `KiemThuNghiepVu`, `KiemThuTichHop` | Chính là hai bộ trên | — | Đạt |
| PBI-23 | Tài liệu, dữ liệu mẫu, đóng gói | — | `README.md`, `docs/`, `database/02_du_lieu_mau.sql`, `AnhManHinh`, `pom.xml` | — | — | Đạt |
| PBI-24 | Xuất `.xlsx` | — | — | — | — | Không làm (Won't) |

## 2. Số ca kiểm thử theo phân hệ

| Phân hệ | Ca thủ công trong TEST_CASES | Ca tích hợp tự động (IT) |
|---|---|---|
| AUTH — đăng nhập, mật khẩu | 14 | 14 |
| TK — tài khoản, phân quyền | 13 | 13 |
| HK — hộ khẩu, căn hộ | 17 | 17 |
| NK — nhân khẩu | 13 | 13 |
| BD — biến động | 10 | 10 |
| TTV — tạm trú / tạm vắng | 10 | 10 |
| KT — khoản thu | 19 | 20 |
| TP — thu phí, phiếu thu | 23 | 23 |
| TKE — thống kê, báo cáo | 12 | 13 |
| PT — phương tiện | 11 | 15 |
| HD — hoá đơn dịch vụ | 10 | 14 |
| BS — bổ sung sau sửa lỗi | — | 6 |

Một ca IT có thể chứa nhiều phép kiểm (assert); tổng số phép kiểm của bộ tích hợp là 272. Bộ đơn vị (UT) có 105 phép kiểm, chia thành 12 nhóm như trong cột "Kiểm thử tự động" ở bảng 1.

## 3. Lỗi → ca kiểm thử chứng minh đã sửa

Chi tiết từng lỗi trong [test/BUG_REPORT.md](test/BUG_REPORT.md). Mỗi lỗi đã sửa có ít nhất một ca tự động chạy lại được để chống tái phát (xem [test/REGRESSION_CHECKLIST.md](test/REGRESSION_CHECKLIST.md)).

## 4. Phạm vi chưa phủ

- Ca giao diện (nhập liệu trên form, bố cục, in biên lai ra máy in thật) chỉ có kịch bản, chưa chạy thủ công.
- Kịch bản đầu-cuối (E2E) trong [test/TEST_SCENARIOS.md](test/TEST_SCENARIOS.md) chưa chạy.
- PBI-24 (xuất `.xlsx`) không nằm trong phạm vi.
