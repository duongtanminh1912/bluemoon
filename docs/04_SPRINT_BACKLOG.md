# Sprint Backlog — BlueMoon

Nhóm 4 thành viên (TV1–TV4), sprint dài 5 tuần, năng lực ước tính khoảng 10 giờ/người/tuần (≈ 200 giờ/sprint, dành 20% cho họp Scrum và dự phòng).

| Sự kiện Scrum | Thời điểm |
| --- | --- |
| Sprint Planning | Thứ Hai đầu sprint, 2 giờ |
| Daily Scrum | 15 phút, trực tuyến, các ngày Thứ Hai / Thứ Tư / Thứ Sáu |
| Sprint Review | Thứ Bảy cuối sprint, demo với giảng viên hướng dẫn |
| Sprint Retrospective | Ngay sau Sprint Review, 45 phút |

---

## Sprint 1 — v1.0 (lõi nghiệp vụ)

- **Thời gian:** 05/10/2026 – 08/11/2026
- **Sprint Goal:** Ban quản trị đăng nhập được, quản lý hộ khẩu/nhân khẩu, tạo khoản thu (3 cách tính, bắt buộc/tự nguyện), thu tiền có biên lai và xem thống kê theo kỳ, chạy trên dữ liệu mẫu.
- **PBI cam kết:** PBI-01 → PBI-07, PBI-09 → PBI-19 (71 SP)

### Bảng công việc

| Task | PBI | Mô tả | Ước lượng (giờ) | Người thực hiện | Trạng thái |
| --- | --- | --- | --- | --- | --- |
| T1.01 | — | Thiết kế CSDL 12 bảng, ràng buộc, chỉ mục (`database/01_schema.sql`) | 8 | TV1 | Hoàn thành |
| T1.02 | — | Khung dự án Maven, `DatabaseConnection`, `db.properties`, `DaoUtil` | 4 | TV1 | Hoàn thành |
| T1.03 | — | Khung giao diện: `MainFrame` (JTabbedPane), `UiUtil` (`chayNen`, `dongDangChon`), `Form`, `BangModel` | 6 | TV2 | Hoàn thành |
| T1.04 | PBI-01 | `PasswordUtil` (PBKDF2, salt, 120.000 vòng), `Session` | 4 | TV1 | Hoàn thành |
| T1.05 | PBI-01 | `TaiKhoanDAO`, `AuthService.dangNhap`, `LoginFrame`, đăng xuất trong `MainFrame` | 6 | TV1 | Hoàn thành |
| T1.06 | PBI-02 | `AuthService.doiMatKhau`, `DoiMatKhauDialog` | 3 | TV1 | Hoàn thành |
| T1.07 | PBI-03 | `AuthService` (`dangKy`, `capNhat`, `datLaiMatKhau`), chặn hạ cấp Trưởng ban cuối cùng | 5 | TV1 | Hoàn thành |
| T1.08 | PBI-03 | `TaiKhoanPanel`, `TaiKhoanDialog`, `TaiKhoanTableModel`, vô hiệu nút theo `Session.laTruongBan()` | 5 | TV2 | Hoàn thành |
| T1.09 | PBI-04, 05 | `CanHoDAO`, `HoKhauDAO` (tìm kiếm, `coGiaoDich`, `findDangO`) | 6 | TV3 | Hoàn thành |
| T1.10 | PBI-04 | `HoKhauService` phần hộ khẩu + kiểm tra hợp lệ, ràng buộc xoá | 4 | TV3 | Hoàn thành |
| T1.11 | PBI-04 | `HoKhauPanel` (danh sách, chi tiết nhân khẩu, tab Công nợ), `HoKhauDialog` | 8 | TV2 | Hoàn thành |
| T1.12 | PBI-06 | `NhanKhauDAO`, `HoKhauService` phần nhân khẩu (CCCD 12 số, không trùng, chủ hộ) | 5 | TV3 | Hoàn thành |
| T1.13 | PBI-06 | `NhanKhauPanel`, `NhanKhauDialog`, `NhanKhauTableModel` | 6 | TV2 | Hoàn thành |
| T1.14 | PBI-07 | `BienDongDAO`, `HoKhauService.ghiNhanBienDong`, `BienDongDialog`, tab Lịch sử biến động | 6 | TV3 | Hoàn thành |
| T1.15 | PBI-10 | `KhoanThuService.tinhSoTien`, `kiemTraHopLe` (hàm static, không chạm CSDL) | 4 | TV4 | Hoàn thành |
| T1.16 | PBI-09 | `KhoanThuDAO`, `PhaiThuDAO.phatSinhHangLoat` (`executeBatch`), `KhoanThuService.taoKhoanThu` trong transaction | 8 | TV4 | Hoàn thành |
| T1.17 | PBI-09, 11 | `KhoanThuPanel`, `KhoanThuDialog`, `KhoanThuTableModel`; sửa/xoá khi chưa có phiếu thu | 7 | TV2 | Hoàn thành |
| T1.18 | PBI-12 | `PhieuThuDAO` (`sinhMaPhieu`), `PhaiThuDAO.findByIdForUpdate`, `ThuPhiService.ghiNhanNop` | 8 | TV4 | Hoàn thành |
| T1.19 | PBI-12, 16 | `ThuPhiPanel`, `ThuTienDialog`, `CongNoTableModel`, `PhieuThuTableModel` | 8 | TV2 | Hoàn thành |
| T1.20 | PBI-13 | `ThuPhiService.ghiNhanDongGop`, `DongGopDialog` | 4 | TV4 | Hoàn thành |
| T1.21 | PBI-14 | `ThuPhiService.huyPhieu`, `PhieuThuDAO.danhDauHuy`, nút huỷ phiếu | 4 | TV4 | Hoàn thành |
| T1.22 | PBI-15 | `BienLaiDialog` (in bằng Swing), `DocSoUtil`, `CurrencyUtil` | 5 | TV3 | Hoàn thành |
| T1.23 | PBI-17 | `ThongKeDAO`, `ThongKeService`, `ThongKeRow` (tỷ lệ `null` cho khoản tự nguyện) | 6 | TV1 | Hoàn thành |
| T1.24 | PBI-17 | `ThongKePanel` (4 ô số liệu, bảng), `BieuDoCot` (vẽ bằng Java2D) | 7 | TV1 | Hoàn thành |
| T1.25 | PBI-18 | Danh sách hộ chưa nộp (`PhaiThuDAO.findHoChuaNop`, hộp thoại trong `ThongKePanel`) | 3 | TV1 | Hoàn thành |
| T1.26 | PBI-19 | `CsvExporter` (BOM UTF-8, dấu `;`), `xuatThongKe`, `xuatHoChuaNop` | 4 | TV3 | Hoàn thành |
| T1.27 | — | Dữ liệu mẫu `02_du_lieu_mau.sql` (9 hộ, 15 nhân khẩu, 4 khoản thu, 19 phiếu thu) | 3 | TV3 | Hoàn thành |
| T1.28 | — | Kiểm thử thủ công 4 luồng chính, sửa lỗi | 8 | TV1–TV4 | Hoàn thành |
| | | **Tổng** | **155** | | |

### Definition of Done (Sprint 1)

- Mã biên dịch được bằng `mvn clean package`, chạy được `target/bluemoon.jar`.
- Không có câu SQL nào ngoài package `dao`; mọi truy vấn dùng `PreparedStatement`.
- Thao tác ghi nhiều bảng (tạo khoản thu, thu tiền, huỷ phiếu) nằm trong một transaction, có rollback.
- Truy vấn CSDL chạy nền qua `UiUtil.chayNen`, giao diện không bị đơ.
- Dữ liệu nhập được kiểm tra ở tầng service, thông báo lỗi bằng tiếng Việt có dấu.
- Đạt toàn bộ tiêu chí chấp nhận của user story liên quan; đã demo trên dữ liệu mẫu.
- Được ít nhất một thành viên khác review mã trước khi gộp vào `main`.

### Sprint Review

- Demo đủ 4 luồng: đăng nhập → tạo khoản thu bắt buộc theo diện tích → thu tiền một phần rồi đủ → xem thống kê, xuất CSV.
- 18/18 PBI cam kết đạt DoD (71 SP). Velocity Sprint 1: **71 SP**.
- Phản hồi của giảng viên: cần giao diện cho tạm trú/tạm vắng (đã có ở tầng service nhưng chưa có màn hình), phí gửi xe cần dữ liệu phương tiện, nên bổ sung hoá đơn điện nước theo đề bài v2.0 → đưa vào Sprint 2.

### Sprint Retrospective

| Điều làm tốt | Điều cần cải thiện | Hành động cho Sprint 2 |
| --- | --- | --- |
| Tách hàm tính phí thành `static` giúp kiểm thử sớm | Lỗi chọn nhầm dòng sau khi sắp xếp bảng phát hiện muộn | Luôn lấy dòng qua `UiUtil.dongDangChon`; thêm vào checklist review |
| Thống nhất quy tắc "SQL chỉ ở `dao`" từ đầu | Ước lượng phần giao diện thấp hơn thực tế ~20% | Cộng thêm 20% cho task giao diện khi lập kế hoạch |
| Dùng transaction ngay từ thiết kế | Kiểm thử chủ yếu thủ công | Viết bộ kiểm thử tự động `KiemThuNghiepVu` trong Sprint 2 |

---

## Sprint 2 — v2.0 (mở rộng và hoàn thiện)

- **Thời gian:** 09/11/2026 – 13/12/2026
- **Sprint Goal:** Bổ sung 3 tab Tạm trú / Tạm vắng, Phương tiện, Hoá đơn điện nước; có bộ kiểm thử tự động (105 ca logic + kiểm thử tích hợp với MySQL) đạt 100% và bộ tài liệu Scrum hoàn chỉnh để bảo vệ trước 17/12/2026.
- **PBI cam kết:** PBI-08, PBI-20, PBI-21, PBI-22, PBI-23 (21 SP)

### Bảng công việc

| Task | PBI | Mô tả | Ước lượng (giờ) | Người thực hiện | Trạng thái |
| --- | --- | --- | --- | --- | --- |
| T2.01 | PBI-08 | Rà soát `TamTruTamVangDAO`, `HoKhauService` (`themTamTru`, `themTamVang` đổi trạng thái `TAM_VANG`, xoá) | 3 | TV3 | Hoàn thành |
| T2.02 | PBI-08 | `TamTruTamVangPanel`: danh sách, thêm, xoá tạm trú và tạm vắng; đăng ký tab trong `MainFrame` | 10 | TV2 | Hoàn thành |
| T2.03 | PBI-20 | Tầng DAO/service cho bảng `phuong_tien` (biển số duy nhất, loại `XE_MAY`/`O_TO`, ngày ngừng) | 6 | TV4 | Hoàn thành |
| T2.04 | PBI-20 | `PhuongTienPanel`: thêm, sửa, xoá phương tiện theo hộ; đăng ký tab | 8 | TV2 | Hoàn thành |
| T2.05 | PBI-20 | Kiểm tra tích hợp phí gửi xe `THEO_SO_LUONG` với `HoKhauDAO.findDangO` (chỉ đếm xe chưa ngừng) | 3 | TV4 | Hoàn thành |
| T2.06 | PBI-21 | Tầng DAO/service cho bảng `hoa_don_dich_vu` (ràng buộc `uq_ho_loai_ky`) | 5 | TV3 | Hoàn thành |
| T2.07 | PBI-21 | `HoaDonDichVuPanel`: ghi nhận hoá đơn `DIEN`/`NUOC`/`INTERNET` theo hộ và kỳ; đăng ký tab | 8 | TV1 | Hoàn thành |
| T2.08 | PBI-22 | `KiemThuNghiepVu`: băm mật khẩu, công thức tính phí, chuyển trạng thái, đọc tiền/ngày | 6 | TV4 | Hoàn thành |
| T2.09 | PBI-22 | `KiemThuNghiepVu`: kiểm tra khoản thu, tỷ lệ hoàn thành, đọc số thành chữ, xuất CSV, phương tiện, hoá đơn, tạm trú, diện tích (tổng 105 ca) | 5 | TV1 | Hoàn thành |
| T2.10 | PBI-22 | Kiểm thử hồi quy thủ công theo checklist README mục 6 (thu tiền 2 lần, kỳ rỗng, tìm sau khi sắp xếp) theo `docs/test/REGRESSION_CHECKLIST.md` | 6 | TV1–TV4 | Chưa thực hiện |
| T2.11 | PBI-23 | Bổ sung dữ liệu mẫu cho phương tiện, hoá đơn, tạm trú/tạm vắng | 3 | TV3 | Hoàn thành |
| T2.12 | PBI-23 | `AnhManHinh`: chụp ảnh các màn hình cho báo cáo | 3 | TV2 | Hoàn thành |
| T2.13 | PBI-23 | Tài liệu `docs/01`–`04` (Vision, Product Backlog, User Stories, Sprint Backlog), cập nhật `README.md` | 8 | TV1 | Hoàn thành |
| T2.14 | PBI-23 | Đóng gói `mvn clean package`, chạy thử `.jar`; đổi mật khẩu mặc định trước khi nộp | 3 | TV4 | Một phần (đã build jar, chưa đổi mật khẩu mặc định) |
| | | **Tổng** | **77** | | |

### Definition of Done (Sprint 2)

Kế thừa toàn bộ DoD Sprint 1, bổ sung:

- `java -cp target/classes com.bluemoon.KiemThuNghiepVu` in `=== KET QUA: 105 dat, 0 truot ===`.
- Mỗi tab mới nạp lại dữ liệu khi được chọn và không văng lỗi khi bảng rỗng.
- Ràng buộc CSDL (`UNIQUE`, `CHECK`, khoá ngoại) được báo lỗi thân thiện trên giao diện thay vì hiện ngoại lệ SQL thô.
- Tài liệu trong `docs/` khớp với mã nguồn (tên lớp, tên màn hình, quy tắc nghiệp vụ).
- Checklist "trước khi nộp bài" trong `README.md` được đánh dấu đủ.

### Sprint Review

- Demo 9 tab: 6 tab v1.0 và 3 tab mới (Tạm trú / Tạm vắng, Phương tiện, Hoá đơn điện nước).
- Demo phí gửi xe: đăng ký 2 xe máy cho một hộ ở tab Phương tiện → tạo khoản `THEO_SO_LUONG` loại `XE_MAY` → hộ phải nộp đúng 2 × đơn giá.
- 5/5 PBI cam kết đạt DoD (21 SP). Velocity Sprint 2: **21 SP** (sprint có khối lượng tài liệu và kiểm thử lớn, ít story point chức năng).
- PBI-24 (xuất `.xlsx`) giữ ở trạng thái Won't, ghi nhận làm hướng phát triển.

### Sprint Retrospective

| Điều làm tốt | Điều cần cải thiện | Hành động tiếp theo |
| --- | --- | --- |
| Thiết kế `khoan_thu.cach_tinh` từ Sprint 1 giúp phí gửi xe chạy ngay, không sửa cấu trúc bảng | Ba tab mới làm song song dễ xung đột ở `MainFrame` | Một người phụ trách gộp thay đổi vào `MainFrame`, các panel độc lập |
| Bộ kiểm thử chạy không cần MySQL, chạy được trên mọi máy | Chưa có kiểm thử tự động cho tầng DAO | Hướng phát triển: kiểm thử tích hợp với CSDL thử nghiệm |
| Tài liệu Scrum viết bám mã nguồn | Viết tài liệu dồn về cuối sprint | Cập nhật backlog ngay sau mỗi Daily Scrum |
