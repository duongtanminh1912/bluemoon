# Sơ đồ use case — BlueMoon

## 1. Tác nhân và phân quyền

Hệ thống có hai tác nhân, đều là thành viên Ban quản trị chung cư và đăng nhập
bằng bảng `tai_khoan` (cột `vai_tro`):

| Tác nhân | Giá trị `vai_tro` | Quyền thực tế trong mã nguồn |
| --- | --- | --- |
| **Kế toán** | `KE_TOAN` | Dùng được mọi tab nghiệp vụ: Hộ khẩu, Nhân khẩu, Khoản thu, Thu phí, Thống kê (và các tab v2.0). Ở tab Tài khoản chỉ xem danh sách và **đổi mật khẩu của mình**. |
| **Trưởng ban** | `TRUONG_BAN` | Kế thừa toàn bộ quyền của Kế toán, **cộng thêm** quản lý tài khoản: thêm tài khoản (`AuthService.dangKy`), sửa/khoá/đổi vai trò (`AuthService.capNhat`), đặt lại mật khẩu người khác (`AuthService.datLaiMatKhau`). |

Căn cứ trong mã nguồn:

- `Session.laTruongBan()` là điểm kiểm tra vai trò duy nhất.
- `MainFrame` thêm cả 9 tab cho mọi tài khoản, không ẩn tab theo vai trò.
- `TaiKhoanPanel.dungThanhCongCu()` tắt nút *Thêm tài khoản*, *Sửa*, *Đặt lại mật khẩu* khi không phải Trưởng ban.
- Quy tắc được kiểm tra **cả ở tầng service**, nên gọi thẳng service cũng không vượt quyền được:
  - `AuthService.dangKy` và `datLaiMatKhau` ném `IllegalStateException` nếu không phải Trưởng ban.
  - `AuthService.capNhat`: người không phải Trưởng ban chỉ được sửa thông tin của **chính mình**, và không được tự đổi `vai_tro` hay trạng thái hoạt động.
- `AuthService.capNhat` không cho khoá hoặc hạ cấp Trưởng ban **cuối cùng** đang hoạt động.

Vì vậy trong sơ đồ, Trưởng ban được vẽ là **tổng quát hoá** (kế thừa) của Kế toán.

## 2. Sơ đồ use case tổng quát

Mermaid không có kiểu sơ đồ use case riêng, nên dùng `flowchart LR`: tác nhân là
nút hình chữ nhật, use case là nút bo tròn, khung `subgraph` là ranh giới hệ thống.
Mũi tên nét đứt kèm nhãn `<<include>>` / `<<extend>>` thể hiện quan hệ giữa các use case.

```mermaid
flowchart LR
    KT["Kế toán<br/>KE_TOAN"]
    TBAN["Trưởng ban<br/>TRUONG_BAN"]
    TBAN -- "kế thừa" --> KT

    subgraph HT["Hệ thống BlueMoon"]
        direction TB

        subgraph TK["Tài khoản"]
            UC_DN(["Đăng nhập"])
            UC_DX(["Đăng xuất"])
            UC_DMK(["Đổi mật khẩu"])
            UC_TTK(["Thêm tài khoản"])
            UC_STK(["Sửa / khoá tài khoản"])
            UC_DLMK(["Đặt lại mật khẩu"])
        end

        subgraph DC["Quản lý dân cư"]
            UC_HK(["Quản lý hộ khẩu"])
            UC_TKH(["Tìm kiếm hộ khẩu"])
            UC_NK(["Quản lý nhân khẩu"])
            UC_BD(["Ghi nhận biến động nhân khẩu"])
            UC_TT(["Đăng ký tạm trú"])
            UC_TV(["Đăng ký tạm vắng"])
            UC_CNTT(["Cập nhật trạng thái nhân khẩu"])
        end

        subgraph PH["Quản lý khoản thu"]
            UC_TKT(["Tạo khoản thu"])
            UC_PS(["Phát sinh danh sách phải thu"])
            UC_SKT(["Sửa / xoá khoản thu"])
            UC_DKT(["Đóng / mở lại khoản thu"])
        end

        subgraph TP["Thu phí"]
            UC_XCN(["Xem công nợ của hộ"])
            UC_NOP(["Ghi nhận nộp tiền"])
            UC_DG(["Ghi nhận đóng góp tự nguyện"])
            UC_BL(["Xem và in biên lai"])
            UC_HUY(["Huỷ phiếu thu"])
        end

        subgraph TKE["Thống kê"]
            UC_TKX(["Xem thống kê theo kỳ"])
            UC_HCN(["Xem hộ chưa nộp"])
            UC_CSV(["Xuất báo cáo CSV"])
        end

        subgraph V2["v2.0 — Dịch vụ"]
            UC_PT(["Quản lý phương tiện"])
            UC_HD(["Quản lý hoá đơn điện, nước, internet"])
        end
    end

    KT --- UC_DN
    KT --- UC_DX
    KT --- UC_DMK
    KT --- UC_HK
    KT --- UC_NK
    KT --- UC_BD
    KT --- UC_TT
    KT --- UC_TV
    KT --- UC_TKT
    KT --- UC_SKT
    KT --- UC_DKT
    KT --- UC_XCN
    KT --- UC_NOP
    KT --- UC_DG
    KT --- UC_BL
    KT --- UC_HUY
    KT --- UC_TKX
    KT --- UC_PT
    KT --- UC_HD

    TBAN --- UC_TTK
    TBAN --- UC_STK
    TBAN --- UC_DLMK

    UC_TKT -. "«include»" .-> UC_PS
    UC_SKT -. "«include»" .-> UC_PS
    UC_NOP -. "«include»" .-> UC_XCN
    UC_HUY -. "«include»" .-> UC_XCN
    UC_TKH -. "«extend»" .-> UC_HK
    UC_BL -. "«extend»" .-> UC_NOP
    UC_HCN -. "«extend»" .-> UC_TKX
    UC_CSV -. "«extend»" .-> UC_TKX
    UC_CSV -. "«extend»" .-> UC_HCN
    UC_TV -. "«include»" .-> UC_CNTT
    UC_BD -. "«include»" .-> UC_CNTT
```

### Giải thích các quan hệ include / extend (đối chiếu với mã)

| Quan hệ | Căn cứ trong mã nguồn |
| --- | --- |
| Tạo khoản thu `<<include>>` Phát sinh danh sách phải thu | `KhoanThuService.taoKhoanThu` luôn gọi `PhaiThuDAO.phatSinhHangLoat` trong cùng transaction khi khoản là `BAT_BUOC` (khoản `TU_NGUYEN` bỏ qua bước này). |
| Sửa khoản thu `<<include>>` Phát sinh danh sách phải thu | `KhoanThuService.capNhat` xoá `phai_thu` cũ (`xoaTheoKhoanThu`) và phát sinh lại trong cùng transaction. |
| Ghi nhận nộp tiền `<<include>>` Xem công nợ | `ThuPhiPanel.ghiNhanNop()` bắt buộc chọn một dòng trong bảng công nợ (`layCongNoConLai`) trước khi mở `ThuTienDialog`. |
| Huỷ phiếu `<<include>>` Xem công nợ | Sau khi huỷ, panel nạp lại công nợ và lịch sử; người dùng phải chọn phiếu trong bảng lịch sử của hộ đang xem. |
| Xem và in biên lai `<<extend>>` Ghi nhận nộp tiền | **Không** phải include: `ghiNhanNop` chỉ trả về mã phiếu. Người dùng có thể *tuỳ chọn* bấm "Xem và in biên lai" (`BienLaiDialog`, gọi `vungBienLai.print()` của Swing). |
| Xem hộ chưa nộp / Xuất CSV `<<extend>>` Xem thống kê | Nút tuỳ chọn trên `ThongKePanel` (`xemHoChuaNop`, `xuatBaoCao`, `xuatHoChuaNop`). |
| Tìm kiếm `<<extend>>` Quản lý hộ khẩu | Ô tìm kiếm tuỳ chọn trên `HoKhauPanel.timKiem()` → `HoKhauService.timHo`. |
| Đăng ký tạm vắng, Ghi nhận biến động `<<include>>` Cập nhật trạng thái nhân khẩu | `HoKhauService.themTamVang` và `ghiNhanBienDong` luôn gọi `NhanKhauDAO.capNhatTrangThai`. |

## 3. Danh sách use case

| Mã | Use case | Tác nhân | Mô tả ngắn | Lớp xử lý chính |
| --- | --- | --- | --- | --- |
| UC01 | Đăng nhập | Cả hai | Nhập tên đăng nhập, mật khẩu; kiểm tra băm PBKDF2; lưu phiên. | `LoginFrame`, `AuthService.dangNhap`, `Session` |
| UC02 | Đăng xuất | Cả hai | Xoá phiên, đóng `MainFrame`, mở lại `LoginFrame`. | `MainFrame.dangXuat`, `Session.dangXuat` |
| UC03 | Đổi mật khẩu | Cả hai | Đổi mật khẩu của chính mình, phải nhập đúng mật khẩu cũ. | `DoiMatKhauDialog`, `AuthService.doiMatKhau` |
| UC04 | Thêm tài khoản | Trưởng ban | Tạo tài khoản mới cho thành viên Ban quản trị (service kiểm tra vai trò). | `TaiKhoanDialog`, `AuthService.dangKy` |
| UC05 | Sửa / khoá tài khoản | Trưởng ban | Đổi thông tin, vai trò, trạng thái hoạt động. | `AuthService.capNhat` |
| UC06 | Đặt lại mật khẩu | Trưởng ban | Đặt mật khẩu mới cho tài khoản khác. | `AuthService.datLaiMatKhau` |
| UC07 | Quản lý hộ khẩu | Cả hai | Thêm, sửa, xoá (chỉ khi chưa có giao dịch và không còn nhân khẩu), xem chi tiết nhân khẩu + công nợ; thêm căn hộ mới (`CanHoDialog`, `HoKhauService.themCanHo`). | `HoKhauPanel`, `HoKhauService` |
| UC08 | Tìm kiếm hộ khẩu | Cả hai | Tìm theo mã hộ, số căn hộ, tên chủ hộ. | `HoKhauService.timHo` |
| UC09 | Quản lý nhân khẩu | Cả hai | Thêm, sửa, xoá nhân khẩu; kiểm tra CCCD 12 số và không trùng. | `NhanKhauPanel`, `HoKhauService` |
| UC10 | Ghi nhận biến động | Cả hai | Chuyển đến, chuyển đi, sinh, tử, tách hộ; tự cập nhật trạng thái nhân khẩu; tách hộ / chuyển đến phải chọn hộ mới hợp lệ và chuyển người sang hộ đó, tất cả trong một transaction. | `BienDongDialog`, `HoKhauService.ghiNhanBienDong` |
| UC11 | Đăng ký tạm trú | Cả hai | Khai báo người ngoài ở nhờ tại một hộ, có khoảng ngày. | `TamTruTamVangPanel`, `TamTruDialog`, `HoKhauService.themTamTru` |
| UC12 | Đăng ký tạm vắng | Cả hai | Chỉ cho người đang `THUONG_TRU`; ghi `tam_vang` và đổi trạng thái sang `TAM_VANG` trong một transaction. | `TamVangDialog`, `HoKhauService.themTamVang` |
| UC13 | Tạo khoản thu | Cả hai | Tạo khoản bắt buộc / tự nguyện; khoản bắt buộc sinh `phai_thu` cho mọi hộ đang ở. | `KhoanThuDialog`, `KhoanThuService.taoKhoanThu` |
| UC14 | Sửa / xoá khoản thu | Cả hai | Chỉ được khi chưa có phiếu thu nào. Sửa thì xoá và phát sinh lại toàn bộ `phai_thu` theo đơn giá / cách tính mới trong một transaction. | `KhoanThuService.capNhat`, `xoa` |
| UC14b | Đóng / mở lại khoản thu | Cả hai | Nút *Đóng / Mở lại* trên tab Khoản thu: đổi `trang_thai` giữa `DANG_THU` và `DA_DONG`. Khoản đã đóng giữ nguyên số liệu nhưng không nhận thêm tiền (nộp tiền và đóng góp đều bị chặn bởi `ThuPhiService.kiemTraDangThu`). | `KhoanThuPanel.doiTrangThai`, `KhoanThuService.dongKhoanThu`, `moLaiKhoanThu` |
| UC15 | Xem công nợ của hộ | Cả hai | Danh sách khoản còn nợ và lịch sử nộp của hộ được chọn. | `ThuPhiPanel`, `ThuPhiService.layCongNoConLai`, `layLichSuNop` |
| UC16 | Ghi nhận nộp tiền | Cả hai | Thu tiền khoản bắt buộc, cho phép nộp thiếu, sinh mã phiếu `PTyyyyMM-nnnn`. | `ThuTienDialog`, `ThuPhiService.ghiNhanNop` |
| UC17 | Ghi nhận đóng góp tự nguyện | Cả hai | Thu khoản tự nguyện, không có `phai_thu`. | `DongGopDialog`, `ThuPhiService.ghiNhanDongGop` |
| UC18 | Xem và in biên lai | Cả hai | Hiển thị biên lai (có số tiền bằng chữ) và in. | `BienLaiDialog`, `DocSoUtil` |
| UC19 | Huỷ phiếu thu | Cả hai | Đánh dấu `da_huy = 1`, lưu `ly_do_huy`, `ngay_huy`, `nguoi_huy_id`; trừ lại số đã nộp; bắt buộc nhập lý do. | `ThuPhiService.huyPhieu` |
| UC20 | Xem thống kê theo kỳ | Cả hai | Tổng quan, chi tiết theo khoản thu, đóng góp tự nguyện, biểu đồ cột. | `ThongKePanel`, `ThongKeService` |
| UC21 | Xem hộ chưa nộp | Cả hai | Danh sách hộ chưa nộp đủ một khoản để đi nhắc. | `ThongKeService.hoChuaNop` |
| UC22 | Xuất báo cáo CSV | Cả hai | Xuất thống kê hoặc danh sách hộ chưa nộp ra CSV (UTF-8 BOM, dấu `;`). | `ThongKeService.xuatThongKe`, `xuatHoChuaNop`, `CsvExporter` |
| UC23 | Quản lý phương tiện (v2.0) | Cả hai | Đăng ký, sửa, tìm kiếm, ngừng gửi (`ngungGuiXe` đặt `ngay_ngung`), xoá xe máy / ô tô của hộ; biển số được chuẩn hoá và kiểm tra định dạng; là căn cứ tính phí `THEO_SO_LUONG`. | `PhuongTienPanel`, `PhuongTienDialog`, `DichVuService`, `PhuongTienDAO` |
| UC24 | Quản lý hoá đơn dịch vụ (v2.0) | Cả hai | Thêm, sửa, xoá hoá đơn điện / nước / internet theo kỳ cho từng hộ (mỗi hộ một hoá đơn mỗi loại mỗi kỳ); xem tổng theo loại. | `HoaDonDichVuPanel`, `HoaDonDialog`, `DichVuService`, `HoaDonDichVuDAO` |

> UC11, UC12, UC23, UC24 là phần v2.0 mới thêm (tab *Tạm trú / Tạm vắng*, *Phương tiện*,
> *Điện nước* trong `MainFrame`). Tạm trú / tạm vắng dùng lại `HoKhauService`; phương tiện
> và hoá đơn dùng `DichVuService`. Xoá một bản ghi tạm vắng (`HoKhauService.xoaTamVang`)
> sẽ đưa nhân khẩu từ `TAM_VANG` trở lại `THUONG_TRU`.

## 4. Đặc tả chi tiết một số use case

### UC01 — Đăng nhập

| Mục | Nội dung |
| --- | --- |
| Tác nhân | Kế toán, Trưởng ban |
| Mục đích | Xác thực người dùng trước khi vào hệ thống |
| Tiền điều kiện | Ứng dụng đã khởi động; MySQL đang chạy; tài khoản tồn tại |
| Hậu điều kiện | `Session` giữ `TaiKhoan` hiện tại; `MainFrame` hiển thị tên và vai trò |
| Kích hoạt | Người dùng mở ứng dụng (`Main` → `LoginFrame`) |

**Luồng chính**

1. Hệ thống mở `LoginFrame`, đồng thời chạy nền `DatabaseConnection.kiemTraKetNoi()`.
2. Người dùng nhập tên đăng nhập, mật khẩu và bấm *Đăng nhập* (hoặc Enter).
3. Hệ thống gọi `AuthService.dangNhap` trong luồng nền (`UiUtil.chayNen`).
4. Service kiểm tra dữ liệu nhập không rỗng, tìm tài khoản bằng `TaiKhoanDAO.findByTenDangNhap`.
5. Service so khớp mật khẩu bằng `PasswordUtil.check` (PBKDF2, so sánh thời gian hằng).
6. Service kiểm tra tài khoản đang hoạt động, ghi `Session.dangNhap(tk)`.
7. Hệ thống đóng `LoginFrame` và mở `MainFrame`.

**Luồng thay thế / ngoại lệ**

- 1a. Không kết nối được MySQL: hiển thị hộp thoại hướng dẫn kiểm tra MySQL, schema và `db.properties`.
- 4a. Bỏ trống tên đăng nhập hoặc mật khẩu: báo "Chưa nhập tên đăng nhập" / "Chưa nhập mật khẩu".
- 4b / 5a. Không có tài khoản hoặc sai mật khẩu: báo chung "Tên đăng nhập hoặc mật khẩu không đúng" (không tiết lộ tài khoản nào tồn tại). Ô mật khẩu bị xoá, con trỏ đặt lại.
- 6a. Tài khoản bị khoá (`trang_thai = 0`): báo "Tài khoản đã bị khoá, liên hệ Trưởng ban quản trị".
- Lỗi SQL khác: `UiUtil.hienLoi` hiển thị chi tiết.

### UC13 — Tạo khoản thu

| Mục | Nội dung |
| --- | --- |
| Tác nhân | Kế toán, Trưởng ban |
| Tiền điều kiện | Đã đăng nhập; với khoản bắt buộc phải có ít nhất một hộ `DANG_O` |
| Hậu điều kiện | Có một bản ghi `khoan_thu`; nếu là khoản bắt buộc thì có đúng N bản ghi `phai_thu` (N = số hộ đang ở có số tiền phải nộp > 0), tất cả cùng commit hoặc không bản ghi nào |

**Luồng chính**

1. Người dùng mở tab *Khoản thu*, bấm *Tạo khoản thu*; `KhoanThuDialog` hiện ra, kỳ thu điền sẵn `KhoanThuService.kyThuHienTai()`.
2. Người dùng nhập tên, loại (`BAT_BUOC` / `TU_NGUYEN`), cách tính (`THEO_DIEN_TICH` / `THEO_SO_LUONG` / `SO_TIEN_CO_DINH`), loại xe (nếu theo số lượng), đơn giá, kỳ, ngày bắt đầu, hạn nộp.
3. Dialog gọi `KhoanThuService.kiemTraHopLe` ngay khi bấm Lưu; gán `nguoiTaoId = Session.getIdNguoiDung()`.
4. `KhoanThuPanel` gọi `KhoanThuService.taoKhoanThu` trong luồng nền.
5. Service mở transaction, kiểm tra trùng tên trong kỳ (`trungTenTrongKy`), chèn `khoan_thu`.
6. Nếu bắt buộc: `hoCanPhatSinh` lấy hộ đang ở (`HoKhauDAO.findDangO(c, doiTuong)`), kiểm tra dữ liệu diện tích, tính tiền từng hộ bằng `tinhSoTien` và bỏ các hộ có số tiền 0 (ví dụ hộ không có xe); sau đó chèn hàng loạt `phai_thu` (`executeBatch`).
7. Commit; trả về `KetQuaTao(khoanThuId, soHoPhatSinh, tongDuKien)`.
8. Panel nạp lại danh sách, thông báo số hộ phát sinh và tổng phải thu dự kiến.

**Luồng thay thế / ngoại lệ**

- 3a. Dữ liệu không hợp lệ (thiếu tên/kỳ/ngày, hạn nộp trước ngày bắt đầu, đơn giá âm, khoản bắt buộc có đơn giá 0, theo số lượng mà chưa chọn loại xe): báo lỗi, giữ nguyên dialog.
- 5a. Trùng tên trong cùng kỳ: rollback, báo "Kỳ … đã có khoản thu tên …".
- 6a. Không có hộ đang ở, hoặc căn hộ thiếu diện tích (cách tính theo diện tích): rollback, báo danh sách căn hộ thiếu.
- 6c. Không hộ nào phải nộp (ví dụ phí gửi ô tô mà chưa hộ nào đăng ký ô tô): rollback, báo lỗi.
- 6b. Khoản tự nguyện: bỏ qua bước 6, thông báo "Đã tạo khoản đóng góp tự nguyện".
- Lỗi SQL bất kỳ: rollback toàn bộ.

### UC16 — Ghi nhận nộp tiền (Thu phí)

| Mục | Nội dung |
| --- | --- |
| Tác nhân | Kế toán, Trưởng ban |
| Tiền điều kiện | Đã đăng nhập; hộ có ít nhất một khoản `phai_thu` chưa nộp đủ |
| Hậu điều kiện | Có một `phieu_thu` mới; `phai_thu.so_tien_da_nop` tăng đúng số tiền; `trang_thai` được tính lại bởi `PhaiThu.tinhTrangThai` |

**Luồng chính**

1. Người dùng mở tab *Thu phí*, chọn hộ; hệ thống nạp công nợ (`layCongNoConLai`) và lịch sử nộp (`layLichSuNop`).
2. Người dùng chọn một khoản trong bảng công nợ, bấm *Ghi nhận nộp tiền*.
3. `ThuTienDialog` hiện số còn nợ; người dùng nhập số tiền, ngày nộp, hình thức (`TIEN_MAT` / `CHUYEN_KHOAN`), ghi chú.
4. `ThuPhiService.ghiNhanNop` kiểm tra số tiền > 0, ngày nộp không ở tương lai.
5. Service mở transaction, lấy khoá sinh mã phiếu `PhieuThuDAO.khoaSinhMa` (`GET_LOCK`), rồi khoá dòng bằng `PhaiThuDAO.findByIdForUpdate` (`SELECT … FOR UPDATE`).
6. Kiểm tra khoản thu còn `DANG_THU` (`kiemTraDangThu`), còn nợ > 0 và số tiền không vượt số còn nợ.
7. Sinh mã phiếu `PhieuThuDAO.sinhMaPhieu` (số lớn nhất trong tháng + 1), chèn `phieu_thu`, cập nhật `phai_thu` qua `capNhatDaNop`.
8. Commit, nhả khoá sinh mã (`moKhoaSinhMa`), trả về mã phiếu; panel nạp lại công nợ, lịch sử, báo "Đã ghi nhận. Mã phiếu: …".
9. (Tuỳ chọn — extend UC18) Người dùng chọn phiếu trong lịch sử và bấm *Xem và in biên lai*.

**Luồng thay thế / ngoại lệ**

- 2a. Chưa chọn khoản: cảnh báo "Hãy chọn một khoản trong bảng công nợ".
- 4a. Số tiền ≤ 0 hoặc ngày nộp ở tương lai: báo lỗi.
- 5a. Không tìm thấy `phai_thu`: rollback, báo lỗi.
- 6a. Khoản đã nộp đủ, hoặc số tiền vượt số còn nợ: rollback, báo số còn nợ.
- 6b. Khoản thu đã đóng (`DA_DONG`): rollback, báo "Khoản thu này đã đóng, không nhận thêm tiền".
- 5c. Không lấy được khoá sinh mã trong 15 giây: báo "Máy khác đang ghi phiếu thu, hãy thử lại sau ít giây".
- 5b. Máy khác đang thu cùng khoản: transaction này chờ khoá, sau đó đọc số liệu đã cập nhật.
- Nộp thiếu: hợp lệ, trạng thái chuyển `NOP_MOT_PHAN`; nộp đủ: `DA_NOP_DU`.

### UC20 — Xem thống kê theo kỳ

| Mục | Nội dung |
| --- | --- |
| Tác nhân | Kế toán, Trưởng ban |
| Tiền điều kiện | Đã đăng nhập |
| Hậu điều kiện | Màn hình hiển thị số liệu của kỳ đã chọn; có thể có file CSV |

**Luồng chính**

1. Người dùng mở tab *Thống kê*; `ThongKePanel.napDanhSachKy` nạp danh sách kỳ (`KhoanThuService.layDanhSachKy`).
2. Người dùng chọn một kỳ.
3. Hệ thống gọi `ThongKeService.tongQuan(ky)` → 4 thẻ: tổng phải thu, đã thu, còn nợ, tỷ lệ.
4. Hệ thống gọi `chiTietTheoKhoanThu(ky)` → bảng `ThongKeTableModel` và biểu đồ `BieuDoCot`.
5. Hệ thống gọi `thongKeDongGop(ky)` → số hộ đóng góp, tổng thu, mức trung bình của từng khoản tự nguyện. (`ThongKeService.tyLeThamGia` đã có nhưng panel chưa gọi.)
6. Chỉ phiếu thu có `da_huy = 0` được cộng.

**Luồng thay thế / mở rộng**

- 1a. Chưa có kỳ nào: điền sẵn kỳ hiện tại; các con số bằng 0, không văng lỗi (dùng `NULLIF` khi chia).
- 4a. Khoản tự nguyện: tỷ lệ hiển thị `—` (`ThongKeRow.getTyLe()` trả `null`).
- 7. (Extend) *Xem hộ chưa nộp*: chọn khoản thu, gọi `hoChuaNop(khoanThuId)`, có thể xuất CSV (`xuatHoChuaNop`).
- 8. (Extend) *Xuất báo cáo*: chọn nơi lưu, `xuatThongKe(file, ky, ds)` ghi CSV kèm dòng TỔNG CỘNG.
- 8a. Kỳ chưa có dữ liệu: cảnh báo "Kỳ này chưa có dữ liệu để xuất".
