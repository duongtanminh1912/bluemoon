# Báo cáo lỗi — BlueMoon

Ngày lập: 2026-12-17. Cập nhật lần cuối: 2026-12-17, sau đợt sửa lỗi.

Lỗi được tìm bằng bộ kiểm thử tích hợp `KiemThuTichHop` (chạy trên MySQL 8.4 Docker) và bằng đọc mã (code review).

**Mức độ**
- **Cao**: sai dữ liệu tiền hoặc có lỗ hổng phân quyền.
- **Trung bình**: sai nghiệp vụ, hoặc lộ lỗi hệ thống ra người dùng nhưng có cách tránh.
- **Thấp**: bất tiện, hoặc thiếu sót thiết kế.

**Trạng thái**
- **Mở**: chưa sửa.
- **Đã sửa (chờ commit)**: đã sửa trong working tree và kiểm thử lại đạt, nhưng **chưa commit** lên `main` (HEAD vẫn là `eecb84c`).

## Lịch sử kiểm thử

| Vòng | Thời điểm | Phiên bản | `KiemThuTichHop` | Lỗi Mở |
| --- | --- | --- | --- | --- |
| 0 | 2026-12-17 ~15:40 | HEAD `eecb84c`, bộ kiểm thử bản đầu (209 kiểm tra) | 200 đạt / 9 trượt | — |
| 1 | 2026-12-17 ~15:50 | Working tree (v2.0 + 3 bản sửa đầu) | **250 đạt / 11 trượt** (261 kiểm tra, 162 mã ca) | 12 |
| 2 | 2026-12-17 ~16:05 | Working tree sau đợt sửa 12 lỗi | **272 đạt / 0 trượt** (272 kiểm tra, 168 mã ca) | 0 |

Kết quả vòng 2 do lập trình viên chính chạy 3 lần liên tiếp và ghi trong `ket_qua/KiemThuTichHop_2026-12-17_sau-sua-loi.txt`. Người kiểm thử đã **chạy lại độc lập** lúc 16:04 (biên dịch lại toàn bộ mã nguồn, chạy trên container `bluemoon-mysql-test`) và cũng được 272/0; nhật ký ở `ket_qua/KiemThuTichHop_2026-12-17_sau-sua-loi_chay-kiem-chung.txt`.

Trong đợt sửa, một số ca cũ phải chỉnh lại cho đúng quy tắc mới:
- IT-BD-06/07: TACH_HO và CHUYEN_DEN giờ bắt buộc chọn hộ mới.
- IT-BD-08: tổng số biến động giảm từ 7 xuống 6.
- IT-TP-11: lý do huỷ nay được lưu ở cột riêng.

Ngoài ra có thêm nhóm ca IT-BS-01..06 cho các hành vi mới.

## Tổng hợp

| ID | Tiêu đề | Module | Mức độ | Ca phát hiện | Ca xác nhận đã sửa | Trạng thái |
| --- | --- | --- | --- | --- | --- | --- |
| BUG-01 | Thu tiền đồng thời cho hai hộ khác nhau bị trùng mã phiếu | TP | Cao | IT-TP-22 | IT-TP-22 | Đã sửa (chờ commit) |
| BUG-02 | Huỷ cùng một phiếu từ hai máy làm trừ tiền hai lần | TP | Cao | IT-TP-23 | IT-TP-23 | Đã sửa (chờ commit) |
| BUG-03 | Sửa đơn giá khoản thu không cập nhật số phải nộp đã phát sinh | KT | Trung bình | IT-KT-18 | IT-KT-18, IT-BS-05 | Đã sửa (chờ commit) |
| BUG-04 | Xoá hộ đã có dòng phải thu (chưa nộp) lộ lỗi SQL khoá ngoại | HK | Trung bình | IT-HK-13 (trên HEAD) | IT-HK-13 | Đã sửa (chờ commit) |
| BUG-05 | Khoản gửi xe sinh dòng 0 đ “Chưa nộp” cho hộ không có xe | KT, TKE | Trung bình | IT-KT-07 | IT-KT-07 | Đã sửa (chờ commit) |
| BUG-06 | Xoá hộ không trả căn hộ về trạng thái Trống | HK | Thấp | IT-HK-12 | IT-HK-12 | Đã sửa (chờ commit) |
| BUG-07 | Xoá tạm vắng không trả nhân khẩu về Thường trú | TTV | Trung bình | IT-TTV-10 (trên HEAD) | IT-TTV-10 | Đã sửa (chờ commit) |
| BUG-08 | Thêm căn hộ trùng số lộ lỗi SQL Duplicate | HK | Thấp | IT-HK-15 (trên HEAD) | IT-HK-15 | Đã sửa (chờ commit) |
| BUG-09 | Phân quyền tạo/sửa tài khoản chỉ có ở giao diện | TK | Cao | IT-TK-12, 13 | IT-TK-12, 13 | Đã sửa (chờ commit) |
| BUG-10 | Một người có thể làm chủ hộ của nhiều hộ | HK | Trung bình | IT-HK-17 | IT-HK-17 | Đã sửa (chờ commit) |
| BUG-11 | Tách hộ / chuyển đến không đổi hộ khẩu của nhân khẩu | BD | Trung bình | IT-BD-09 | IT-BD-06, 07, 09 | Đã sửa (chờ commit) |
| BUG-12 | Biến động có thể trỏ tới hộ không tồn tại | BD | Thấp | IT-BD-10 | IT-BD-10 | Đã sửa (chờ commit) |
| BUG-13 | Biến động / tạm vắng ghi hai bảng không cùng transaction | BD, TTV | Trung bình | Đọc mã | Đọc mã + IT-BD-*, IT-TTV-*, IT-BS-06 đạt (xem ghi chú) | Đã sửa (chờ commit) |
| BUG-14 | Không có chức năng đóng khoản thu | KT | Thấp | Đọc mã | IT-BS-01..04 | Đã sửa (chờ commit) |
| BUG-15 | Không có cột lý do huỷ; lý do bị nối vào `ghi_chu` | TP | Thấp | Đọc mã, IT-TP-11 | IT-TP-11 | Đã sửa (chờ commit) |

**Thống kê**
- Tổng: 15 lỗi, gồm 3 Cao, 7 Trung bình, 5 Thấp.
- Trạng thái: 0 Mở, 15 Đã sửa (chờ commit).
- **Chưa kiểm tra trên giao diện**: nút “Đóng / Mở lại” trong `KhoanThuPanel` và dòng “Đã huỷ: <lý do>” trong `PhieuThuTableModel` (TC-KT-19, TC-TP-18 đều “Chưa chạy”).

---

## BUG-01 — Thu tiền đồng thời cho hai hộ khác nhau bị trùng mã phiếu

- **Mức độ**: Cao. **Trạng thái**: Đã sửa (chờ commit). **Ca kiểm thử**: IT-TP-22 / TC-TP-13.
- **Nguyên nhân**: `PhieuThuDAO.sinhMaPhieu` tính mã phiếu bằng `COUNT(*)` phiếu trong tháng + 1, không khoá. `SELECT … FOR UPDATE` chỉ khoá **dòng `phai_thu`**, nên hai giao dịch trên hai dòng khác nhau đọc được cùng một giá trị `COUNT`.
- **Cách tái hiện**: đăng nhập `ketoan`. Cho hai luồng chạy cùng lúc (dùng `CyclicBarrier`): `ghiNhanNop(1, 1000, hôm nay)` và `ghiNhanNop(14, 1000, hôm nay)`. Lặp 5 vòng.
- **Kết quả vòng 1**: 5/10 lần thất bại với `Duplicate entry 'PT202612-0008' for key 'phieu_thu.ma_phieu'`. Lỗi lặp lại ở cả 3 lần chạy.
- **Cách sửa**:
  - `sinhMaPhieu` dùng `MAX(phần số) + 1`.
  - Mọi transaction tạo phiếu (nộp, đóng góp) lấy khoá MySQL `GET_LOCK('bluemoon.sinh_ma_phieu')` qua `PhieuThuDAO.khoaSinhMa` trước khi sinh mã, và nhả khoá trong `finally` qua `moKhoaSinhMa`.
- **Kiểm thử lại**: IT-TP-22 đạt (10/10 lần thành công, không có mã trùng).

## BUG-02 — Huỷ cùng một phiếu từ hai máy làm trừ tiền hai lần

- **Mức độ**: Cao. **Trạng thái**: Đã sửa (chờ commit). **Ca kiểm thử**: IT-TP-23 / TC-TP-14.
- **Nguyên nhân**: `huyPhieu` kiểm tra `da_huy` **trước khi** mở transaction, và `danhDauHuy` cập nhật không kèm điều kiện.
- **Kết quả vòng 1**: cả hai lần huỷ đều thành công. `so_tien_da_nop` còn 150.000 thay vì 200.000, tức bị trừ 50.000 hai lần.
  - Nhận định trong code review rằng “khoá `phai_thu` giữ phép tính tiền an toàn” là **không đúng**. Khoá chỉ bắt luồng thứ hai chờ; khi được chạy, luồng đó đọc số đã nộp mới rồi vẫn trừ thêm một lần nữa.
- **Cách sửa**:
  - `huyPhieu` đọc phiếu bằng `PhieuThuDAO.findByIdForUpdate` (`SELECT … FOR UPDATE OF p`) **trong** transaction.
  - `danhDauHuy` chỉ cập nhật khi `da_huy = 0`.
- **Kiểm thử lại**: IT-TP-23 đạt. Đúng một lần huỷ thành công, lần còn lại báo “Phiếu thu này đã bị huỷ”; số đã nộp còn 200.000.

## BUG-03 — Sửa đơn giá khoản thu không cập nhật số phải nộp đã phát sinh

- **Mức độ**: Trung bình. **Trạng thái**: Đã sửa (chờ commit). **Ca kiểm thử**: IT-KT-18 / TC-KT-13.
- **Kết quả vòng 1**: đổi đơn giá của một khoản cố định từ 50.000 sang 60.000. Bảng `khoan_thu` đổi theo, nhưng `phai_thu` vẫn giữ 50.000.
- **Cách sửa**: `KhoanThuService.capNhat` (chỉ cho phép khi khoản chưa có phiếu) chạy trong một transaction gồm các bước:
  1. Cập nhật khoản thu.
  2. Xoá các dòng `phai_thu` của khoản.
  3. Phát sinh lại theo đơn giá, cách tính và loại mới.
  4. Kiểm tra trùng tên trong kỳ.
- **Kiểm thử lại**: IT-KT-18 đạt. IT-BS-05 (sửa thành tên đã có trong cùng kỳ thì bị chặn) cũng đạt.

## BUG-04 — Xoá hộ đã có dòng phải thu lộ lỗi SQL khoá ngoại

- **Mức độ**: Trung bình. **Trạng thái**: Đã sửa (chờ commit). **Ca kiểm thử**: IT-HK-13 / TC-HK-09.
- **Kết quả trên HEAD**: xoá hộ ném `SQLIntegrityConstraintViolationException … fk_phaithu_hokhau`.
- **Cách sửa**: `HoKhauDAO.coGiaoDich` đếm cả các dòng `phai_thu`. Khi bị chặn, người dùng thấy thông báo “Hộ này đã có khoản phải thu hoặc lịch sử nộp tiền nên không thể xoá…”.
- **Kiểm thử lại**: IT-HK-13 đạt ở vòng 1 và vòng 2.

## BUG-05 — Khoản gửi xe sinh dòng 0 đ “Chưa nộp” cho hộ không có xe

- **Mức độ**: Trung bình. **Trạng thái**: Đã sửa (chờ commit). **Ca kiểm thử**: IT-KT-07 / TC-KT-06.
- **Kết quả vòng 1**: 5 hộ phải nộp 0 đ nhưng vẫn ở trạng thái `CHUA_NOP` và nằm trong danh sách “hộ chưa nộp”. Khi bấm thu tiền cho các hộ này, hệ thống lại báo “đã nộp đủ”.
- **Cách sửa**:
  - `KhoanThuService.hoCanPhatSinh` bỏ qua hộ có số tiền tính ra bằng 0.
  - Nếu không còn hộ nào phải nộp, ném `IllegalStateException`.
- **Kiểm thử lại**: IT-KT-07 đạt.

## BUG-06 — Xoá hộ không trả căn hộ về trạng thái Trống

- **Mức độ**: Thấp. **Trạng thái**: Đã sửa (chờ commit). **Ca kiểm thử**: IT-HK-12 / TC-HK-08.
- **Kết quả vòng 1**: sau khi xoá hộ, căn 1802 vẫn ở trạng thái DANG_O.
- **Cách sửa**:
  - `HoKhauDAO.delete` đặt căn hộ về TRONG trong cùng một transaction với lệnh xoá.
  - `HoKhauDAO.update` cập nhật trạng thái căn cũ và căn mới khi `can_ho_id` hoặc `trang_thai` của hộ thay đổi (xử lý luôn OBS-02 cũ).
- **Kiểm thử lại**: IT-HK-12 đạt.

## BUG-07 — Xoá tạm vắng không trả nhân khẩu về Thường trú

- **Mức độ**: Trung bình. **Trạng thái**: Đã sửa (chờ commit). **Ca kiểm thử**: IT-TTV-10 / TC-TTV-07.
- **Kết quả trên HEAD**: sau khi xoá bản ghi tạm vắng, nhân khẩu vẫn ở trạng thái `TAM_VANG` mãi mãi.
- **Cách sửa**: `HoKhauService.xoaTamVang` đổi trạng thái `TAM_VANG` về `THUONG_TRU`. Việc này nay nằm chung transaction với lệnh xoá (xem BUG-13).
- **Kiểm thử lại**: IT-TTV-10 đạt.

## BUG-08 — Thêm căn hộ trùng số lộ lỗi SQL

- **Mức độ**: Thấp. **Trạng thái**: Đã sửa (chờ commit). **Ca kiểm thử**: IT-HK-15 / TC-HK-11.
- **Kết quả trên HEAD**: `Duplicate entry '0601' for key 'can_ho.so_can_ho'`.
- **Cách sửa**: `HoKhauService.themCanHo` kiểm tra trùng số căn hộ trước khi lưu.
- **Kiểm thử lại**: IT-HK-15 đạt.

## BUG-09 — Phân quyền tạo/sửa tài khoản chỉ có ở giao diện

- **Mức độ**: Cao. **Trạng thái**: Đã sửa (chờ commit). **Ca kiểm thử**: IT-TK-12, IT-TK-13 / TC-TK-11, TC-TK-12.
- **Kết quả vòng 1**: tài khoản Kế toán gọi được `dangKy` để tạo một tài khoản TRUONG_BAN, và gọi `capNhat` để tự nâng vai trò của chính mình.
- **Cách sửa**:
  - `AuthService.dangKy` yêu cầu `Session.laTruongBan()`.
  - `capNhat` chỉ cho người không phải Trưởng ban sửa tài khoản của chính mình, và không được đổi `vai_tro` hay `hoatDong`.
- **Kiểm thử lại**: IT-TK-12 và IT-TK-13 đạt. Các ca TK cũ (IT-TK-01..11) vẫn đạt.

## BUG-10 — Một người có thể làm chủ hộ của nhiều hộ

- **Mức độ**: Trung bình. **Trạng thái**: Đã sửa (chờ commit). **Ca kiểm thử**: IT-HK-17 / TC-HK-16.
- **Kết quả vòng 1**: đặt chủ hộ của HK002 là người đang làm chủ hộ HK001 vẫn lưu được.
- **Cách sửa**:
  - Thêm `HoKhauService.kiemTraChuHo`.
  - Schema thêm ràng buộc `UNIQUE uq_hokhau_chuho (chu_ho_id)`.
- **Kiểm thử lại**: IT-HK-17 đạt.

## BUG-11 — Tách hộ / chuyển đến không đổi hộ khẩu của nhân khẩu

- **Mức độ**: Trung bình. **Trạng thái**: Đã sửa (chờ commit). **Ca kiểm thử**: IT-BD-09 / TC-BD-09.
- **Kết quả vòng 1**: sau TACH_HO, `nhan_khau.ho_khau_id` vẫn là 2.
- **Cách sửa**: với TACH_HO và CHUYEN_DEN, `ghiNhanBienDong` giờ:
  - bắt buộc chọn hộ mới; hộ đó phải tồn tại và đang ở trạng thái DANG_O;
  - chặn tách hộ vào chính hộ đang ở;
  - chặn chuyển một người đang làm chủ hộ;
  - cập nhật `nhan_khau.ho_khau_id` sang hộ mới.
- **Kiểm thử lại**: IT-BD-06, IT-BD-07 và IT-BD-09 đạt. Hai ca IT-BD-06/07 đã được viết lại theo quy tắc mới: biến động thiếu hộ mới giờ bị từ chối.

## BUG-12 — Biến động có thể trỏ tới hộ không tồn tại

- **Mức độ**: Thấp. **Trạng thái**: Đã sửa (chờ commit). **Ca kiểm thử**: IT-BD-10 / TC-BD-10.
- **Cách sửa**:
  - Tầng service kiểm tra hộ mới có tồn tại.
  - Schema thêm khoá ngoại `fk_biendong_hokhau_cu` và `fk_biendong_hokhau_moi`, kiểu `ON DELETE SET NULL`.
- **Kiểm thử lại**: IT-BD-10 đạt.

## BUG-13 — Biến động / tạm vắng ghi hai bảng không cùng transaction

- **Mức độ**: Trung bình. **Trạng thái**: Đã sửa (chờ commit). **Phát hiện bằng**: đọc mã.
- **Cách sửa**:
  - `ghiNhanBienDong`, `themTamVang` và `xoaTamVang` chạy trong một transaction thông qua hàm mới `DatabaseConnection.giaoDich(...)`.
  - `themTamVang` yêu cầu người đăng ký phải đang ở trạng thái THUONG_TRU.
- **Kiểm thử lại**:
  - Toàn bộ ca BD và TTV vẫn đạt; IT-BS-06 (đăng ký tạm vắng cho người không thường trú bị chặn) đạt.
  - **Giới hạn**: chưa có ca nào cố ý làm hỏng lệnh ghi thứ hai để chứng minh rollback. Phần “không còn ghi dở dang” mới được xác nhận bằng đọc mã.

## BUG-14 — Không có chức năng đóng khoản thu

- **Mức độ**: Thấp. **Trạng thái**: Đã sửa (chờ commit). **Phát hiện bằng**: đọc mã.
- **Cách sửa (tính năng mới)**:
  - Thêm `KhoanThuService.dongKhoanThu` và `moLaiKhoanThu`.
  - Thêm nút “Đóng / Mở lại” trong `KhoanThuPanel`.
  - `ThuPhiService.ghiNhanNop` và `ghiNhanDongGop` từ chối khoản đang `DA_DONG`.
- **Kiểm thử lại**: IT-BS-01..04 đạt. Nút trên giao diện chưa kiểm tra (TC-KT-19: Chưa chạy).

## BUG-15 — Không có cột lý do huỷ

- **Mức độ**: Thấp. **Trạng thái**: Đã sửa (chờ commit). **Phát hiện bằng**: đọc mã, IT-TP-11.
- **Cách sửa**:
  - Bảng `phieu_thu` thêm các cột `ly_do_huy`, `ngay_huy`, `nguoi_huy_id` (khoá ngoại tới `tai_khoan`).
  - `danhDauHuy` ghi vào các cột này, không còn nối vào `ghi_chu`.
  - `PhieuThuTableModel` hiển thị “Đã huỷ: <lý do>”.
- **Kiểm thử lại**: IT-TP-11 đạt; đã kiểm tra lý do ở cột riêng, có người huỷ và thời điểm huỷ. Phần hiển thị trên bảng chưa kiểm tra (TC-TP-18: Chưa chạy).

---

## Quan sát khác

| # | Quan sát | Tình trạng |
| --- | --- | --- |
| OBS-01 | `HoKhauService.themHo` không kiểm tra căn hộ đang trống ở tầng service; chỉ giao diện lọc căn TRONG | Chưa kiểm tra lại sau đợt sửa |
| OBS-02 | Đổi hộ sang `DA_CHUYEN_DI` không giải phóng căn hộ | Theo mô tả sửa BUG-06, `HoKhauDAO.update` nay cập nhật trạng thái căn hộ. **Chưa có ca tự động riêng** |
| OBS-03 | `ghiNhanDongGop` không kiểm tra khoản có phải `TU_NGUYEN` hay không | Nay đã chặn khoản `DA_DONG` (IT-BS-03). Việc kiểm tra loại khoản chưa được xác nhận |
| OBS-04 | `Session` là biến tĩnh dùng chung | Phù hợp với ứng dụng desktop một người dùng |
| OBS-05 | Mã phiếu không tái sử dụng sau khi huỷ | Sau BUG-01 dùng `MAX + 1`, vẫn không tái sử dụng mã |
| OBS-06 | Schema đổi (cột huỷ, `UNIQUE chu_ho_id`, khoá ngoại biến động) | CSDL đang dùng phải chạy lại `01_schema.sql`; README cần ghi chú cách nâng cấp nếu đã có dữ liệu thật |
