# Product Backlog — BlueMoon

Quy ước:

- **Độ ưu tiên (MoSCoW):** Must — bắt buộc có; Should — nên có; Could — có thì tốt; Won't — không làm trong phát hành này.
- **Story point:** thang Fibonacci (1, 2, 3, 5, 8, 13), ước lượng bằng Planning Poker.
- **Trạng thái:** Hoàn thành = đã đạt Definition of Done (xem `04_SPRINT_BACKLOG.md`).

## 1. Danh sách PBI

| ID | Tiêu đề | Mô tả | Ưu tiên | SP | Sprint | Trạng thái |
| --- | --- | --- | --- | --- | --- | --- |
| PBI-01 | Đăng nhập / đăng xuất | Đăng nhập bằng tên đăng nhập + mật khẩu băm PBKDF2; chặn tài khoản bị khoá; thông báo lỗi gộp chung; đăng xuất quay về màn hình đăng nhập. | Must | 3 | 1 | Hoàn thành |
| PBI-02 | Đổi mật khẩu | Người dùng tự đổi mật khẩu: kiểm tra mật khẩu cũ, mật khẩu mới ≥ 8 ký tự, nhập lại khớp, khác mật khẩu cũ. | Must | 2 | 1 | Hoàn thành |
| PBI-03 | Quản lý tài khoản & phân quyền | Trưởng ban thêm, sửa (vai trò, khoá/mở) tài khoản, đặt lại mật khẩu; Kế toán chỉ xem; không khoá/hạ cấp Trưởng ban cuối cùng. | Must | 5 | 1 | Hoàn thành |
| PBI-04 | Quản lý hộ khẩu | Thêm, sửa, xoá, tìm kiếm hộ (theo số căn hộ, mã hộ, tên chủ hộ); xem nhân khẩu trong hộ; chặn xoá hộ đã có giao dịch hoặc còn nhân khẩu. | Must | 5 | 1 | Hoàn thành |
| PBI-05 | Danh mục căn hộ | Căn hộ (số, tầng 1–30, diện tích > 0, loại) là căn cứ tính phí; khi lập hộ chỉ chọn căn hộ còn trống. Thêm căn hộ qua nút "Thêm căn hộ" ở tab Hộ khẩu (`CanHoDialog` → `HoKhauService.themCanHo`, chặn trùng số căn hộ). | Should | 2 | 1 | Hoàn thành (màn hình thêm căn hộ bổ sung ở Sprint 2) |
| PBI-06 | Quản lý nhân khẩu | Thêm, sửa, xoá, tìm kiếm nhân khẩu (theo tên, CCCD, căn hộ); CCCD 12 số, không trùng; không xoá người đang là chủ hộ. | Must | 5 | 1 | Hoàn thành |
| PBI-07 | Biến động nhân khẩu | Ghi nhận chuyển đến, chuyển đi, sinh, tử, tách hộ; tự cập nhật trạng thái nhân khẩu; xem lịch sử biến động. | Should | 3 | 1 | Hoàn thành |
| PBI-08 | Tạm trú / tạm vắng | Tab riêng liệt kê, thêm, xoá tạm trú (người ngoài ở nhờ một hộ) và tạm vắng; đăng ký tạm vắng đổi trạng thái nhân khẩu sang `TAM_VANG`. | Should | 5 | 2 | Hoàn thành |
| PBI-09 | Tạo khoản thu & phát sinh phải thu | Tạo khoản thu theo kỳ; khoản bắt buộc tự sinh dòng `phai_thu` cho mọi hộ đang ở trong một transaction (`executeBatch`); khoản tự nguyện không sinh dòng nào; tên không trùng trong cùng kỳ. | Must | 8 | 1 | Hoàn thành |
| PBI-10 | Ba cách tính phí | `THEO_DIEN_TICH` = diện tích × đơn giá; `THEO_SO_LUONG` = số xe (theo loại `XE_MAY`/`O_TO`) × đơn giá; `SO_TIEN_CO_DINH` = đơn giá; làm tròn đến đồng. | Must | 5 | 1 | Hoàn thành |
| PBI-11 | Sửa / xoá khoản thu | Chỉ cho sửa hoặc xoá khi khoản thu chưa có phiếu thu nào. | Should | 2 | 1 | Hoàn thành |
| PBI-12 | Ghi nhận nộp tiền khoản bắt buộc | Chọn hộ → chọn khoản còn nợ → nhập số tiền, ngày, hình thức; cho phép nộp một phần; không vượt số còn nợ; `SELECT … FOR UPDATE`; sinh mã phiếu `PTyyyyMM-nnnn`. | Must | 8 | 1 | Hoàn thành |
| PBI-13 | Ghi nhận đóng góp tự nguyện | Ghi nhận số tiền hộ tự nguyện đóng cho khoản tự nguyện đang thu; không kiểm tra công nợ. | Must | 3 | 1 | Hoàn thành |
| PBI-14 | Huỷ phiếu thu | Huỷ mềm (`da_huy = 1`) bắt buộc nhập lý do; trừ lại số đã nộp và tính lại trạng thái trong cùng transaction. | Should | 3 | 1 | Hoàn thành |
| PBI-15 | Xem và in biên lai | Hiển thị biên lai của phiếu thu với số tiền bằng chữ (`DocSoUtil`), in qua máy in hệ thống. | Should | 3 | 1 | Hoàn thành |
| PBI-16 | Tra cứu công nợ & lịch sử nộp | Xem các khoản còn nợ, tổng nợ và lịch sử phiếu thu của một hộ (tab Thu phí và tab Công nợ trong Hộ khẩu). | Must | 3 | 1 | Hoàn thành |
| PBI-17 | Thống kê theo kỳ + biểu đồ | Tổng phải thu, đã thu, còn nợ, tỷ lệ hoàn thành; bảng chi tiết theo khoản; biểu đồ cột phải thu/đã thu; thống kê riêng khoản tự nguyện (tỷ lệ hiển thị "—"). | Must | 5 | 1 | Hoàn thành |
| PBI-18 | Danh sách hộ chưa nộp | Từ bảng thống kê, xem danh sách hộ chưa nộp đủ một khoản bắt buộc, có đánh dấu quá hạn. | Should | 3 | 1 | Hoàn thành |
| PBI-19 | Xuất báo cáo CSV | Xuất bảng thống kê (kèm dòng tổng cộng) và danh sách hộ chưa nộp ra CSV UTF-8 có BOM, dấu `;`, mở đúng tiếng Việt trong Excel. | Should | 3 | 1 | Hoàn thành |
| PBI-20 | Quản lý phương tiện | Tab Phương tiện: thêm, sửa, xoá xe (biển số duy nhất, `XE_MAY`/`O_TO`, ngày đăng ký, ngày ngừng) theo hộ; xe còn hoạt động được đếm khi tính phí gửi xe `THEO_SO_LUONG`. | Should | 5 | 2 | Hoàn thành |
| PBI-21 | Hoá đơn điện, nước, internet | Tab Hoá đơn điện nước: ghi nhận hoá đơn `DIEN`/`NUOC`/`INTERNET` theo hộ và kỳ (bảng `hoa_don_dich_vu`, mỗi hộ–loại–kỳ một hoá đơn). | Could | 5 | 2 | Hoàn thành |
| PBI-22 | Kiểm thử nghiệp vụ tự động | Bộ kiểm thử chạy không cần CSDL: băm mật khẩu, công thức tính phí, chuyển trạng thái, đọc tiền/ngày, kiểm tra khoản thu, tỷ lệ hoàn thành, đọc số thành chữ, xuất CSV, phương tiện, hoá đơn dịch vụ, tạm trú, đọc diện tích (105 ca); cộng bộ kiểm thử tích hợp với MySQL `KiemThuTichHop`. | Must | 3 | 2 | Hoàn thành |
| PBI-23 | Tài liệu, dữ liệu mẫu, đóng gói | README, tài liệu Scrum, script dữ liệu mẫu, công cụ chụp ảnh màn hình cho báo cáo, đóng gói `bluemoon.jar`. | Should | 3 | 2 | Hoàn thành |
| PBI-24 | Xuất báo cáo `.xlsx` gốc | Xuất bằng Apache POI thay cho CSV (đã có hướng dẫn trong README). | Won't | 3 | — | Chưa làm |

## 2. Tổng hợp

| Sprint | Số PBI | Tổng story point |
| --- | --- | --- |
| Sprint 1 (v1.0) | 18 (PBI-01 → PBI-07, PBI-09 → PBI-19) | 71 |
| Sprint 2 (v2.0) | 5 (PBI-08, PBI-20 → PBI-23) | 21 |
| **Tổng đã phát hành** | **23** | **92** |

## 3. Ánh xạ PBI → lớp cài đặt chính

| PBI | Lớp / file cài đặt chính |
| --- | --- |
| PBI-01 | `service/AuthService.dangNhap`, `view/LoginFrame`, `util/Session`, `util/PasswordUtil`, `view/MainFrame` (đăng xuất), `dao/TaiKhoanDAO` |
| PBI-02 | `service/AuthService.doiMatKhau`, `view/dialog/DoiMatKhauDialog`, `view/MainFrame`, `view/panel/TaiKhoanPanel` |
| PBI-03 | `service/AuthService` (`dangKy`, `capNhat`, `datLaiMatKhau`), `view/panel/TaiKhoanPanel`, `view/dialog/TaiKhoanDialog`, `dao/TaiKhoanDAO`, `view/table/TaiKhoanTableModel` |
| PBI-04 | `service/HoKhauService`, `view/panel/HoKhauPanel`, `view/dialog/HoKhauDialog`, `dao/HoKhauDAO`, `view/table/HoKhauTableModel` |
| PBI-05 | `dao/CanHoDAO`, `model/CanHo`, `service/HoKhauService` (`layCanHoTrong`, `themCanHo`), `view/dialog/HoKhauDialog`, `view/dialog/CanHoDialog` |
| PBI-06 | `service/HoKhauService`, `view/panel/NhanKhauPanel`, `view/dialog/NhanKhauDialog`, `dao/NhanKhauDAO`, `view/table/NhanKhauTableModel` |
| PBI-07 | `service/HoKhauService.ghiNhanBienDong`, `view/dialog/BienDongDialog`, `dao/BienDongDAO`, `view/table/BienDongTableModel` |
| PBI-08 | `view/panel/TamTruTamVangPanel`, `service/HoKhauService` (`themTamTru`, `xoaTamTru`, `themTamVang`, `xoaTamVang`), `dao/TamTruTamVangDAO` |
| PBI-09 | `service/KhoanThuService.taoKhoanThu`, `view/panel/KhoanThuPanel`, `view/dialog/KhoanThuDialog`, `dao/KhoanThuDAO`, `dao/PhaiThuDAO.phatSinhHangLoat` |
| PBI-10 | `service/KhoanThuService.tinhSoTien`, `dao/HoKhauDAO.findDangO` |
| PBI-11 | `service/KhoanThuService` (`capNhat`, `xoa`), `view/panel/KhoanThuPanel` |
| PBI-12 | `service/ThuPhiService.ghiNhanNop`, `view/panel/ThuPhiPanel`, `view/dialog/ThuTienDialog`, `dao/PhaiThuDAO`, `dao/PhieuThuDAO`, `model/PhaiThu.tinhTrangThai` |
| PBI-13 | `service/ThuPhiService.ghiNhanDongGop`, `view/dialog/DongGopDialog`, `view/panel/ThuPhiPanel` |
| PBI-14 | `service/ThuPhiService.huyPhieu`, `dao/PhieuThuDAO.danhDauHuy`, `view/panel/ThuPhiPanel` |
| PBI-15 | `view/dialog/BienLaiDialog`, `util/DocSoUtil`, `util/CurrencyUtil` |
| PBI-16 | `service/ThuPhiService` (`layCongNoConLai`, `layLichSuNop`), `view/panel/ThuPhiPanel`, `view/panel/HoKhauPanel`, `view/table/CongNoTableModel`, `view/table/PhieuThuTableModel` |
| PBI-17 | `service/ThongKeService`, `dao/ThongKeDAO`, `view/panel/ThongKePanel`, `view/BieuDoCot`, `model/ThongKeRow`, `view/table/ThongKeTableModel` |
| PBI-18 | `service/ThongKeService.hoChuaNop`, `dao/PhaiThuDAO.findHoChuaNop`, `view/panel/ThongKePanel` |
| PBI-19 | `util/CsvExporter`, `service/ThongKeService` (`xuatThongKe`, `xuatHoChuaNop`), `view/panel/ThongKePanel` |
| PBI-20 | `view/panel/PhuongTienPanel`, `view/dialog/PhuongTienDialog`, `service/DichVuService`, `dao/PhuongTienDAO`, `model/PhuongTien`, `dao/HoKhauDAO.findDangO` (đếm xe khi tính phí) |
| PBI-21 | `view/panel/HoaDonDichVuPanel`, `view/dialog/HoaDonDialog`, `service/DichVuService`, `dao/HoaDonDichVuDAO`, `model/HoaDonDichVu` |
| PBI-22 | `src/test/java/com/bluemoon/KiemThuNghiepVu.java`, `src/test/java/com/bluemoon/KiemThuTichHop.java` |
| PBI-23 | `README.md`, `docs/`, `database/02_du_lieu_mau.sql`, `src/test/java/com/bluemoon/AnhManHinh.java`, `pom.xml` |
