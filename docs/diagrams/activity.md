# Sơ đồ hoạt động — BlueMoon

Các sơ đồ dùng `flowchart TD`. Quy ước:

- Nút tròn `((...))`: bắt đầu / kết thúc.
- Hình thoi `{...}`: điểm rẽ nhánh (quyết định).
- Nút chữ nhật: hành động. Ghi chú `[UI]`, `[Service]`, `[DAO]`, `[DB]` cho biết hành động diễn ra ở tầng nào.
- Khung `subgraph` "Transaction" đánh dấu các bước nằm trong cùng một giao dịch JDBC (`setAutoCommit(false)` … `commit()` / `rollback()`).

---

## 1. Đăng nhập

Căn cứ: `LoginFrame.dangNhap()`, `AuthService.dangNhap`, `PasswordUtil.check`, `Session.dangNhap`.

```mermaid
flowchart TD
    S((Bắt đầu)) --> A0["[UI] Mở LoginFrame"]
    A0 --> A1["[UI] Chạy nền DatabaseConnection.kiemTraKetNoi"]
    A1 --> D0{Kết nối được MySQL?}
    D0 -- Không --> E0["[UI] Hiện hộp thoại Lỗi kết nối<br/>hướng dẫn kiểm tra db.properties"]
    E0 --> A2
    D0 -- Có --> A2["[UI] Người dùng nhập tên đăng nhập, mật khẩu, bấm Đăng nhập"]
    A2 --> A3["[UI] UiUtil.chayNen gọi AuthService.dangNhap"]
    A3 --> D1{Tên hoặc mật khẩu rỗng?}
    D1 -- Có --> E1["Báo: Chưa nhập tên đăng nhập / mật khẩu"]
    D1 -- Không --> A4["[DAO] TaiKhoanDAO.findByTenDangNhap"]
    A4 --> D2{Tìm thấy tài khoản<br/>và PasswordUtil.check đúng?}
    D2 -- Không --> E2["Báo chung: Tên đăng nhập hoặc mật khẩu không đúng"]
    D2 -- Có --> D3{Tài khoản đang hoạt động?}
    D3 -- Không --> E3["Báo: Tài khoản đã bị khoá"]
    D3 -- Có --> A5["[Service] Session.dangNhap tk"]
    A5 --> A6["[UI] dispose LoginFrame, mở MainFrame"]
    A6 --> K((Kết thúc))
    E1 --> R["[UI] Xoá ô mật khẩu, đặt con trỏ"]
    E2 --> R
    E3 --> R
    R --> A2
```

---

## 2. Tạo khoản thu

Căn cứ: `KhoanThuPanel.taoKhoanThu()`, `KhoanThuDialog`, `KhoanThuService.taoKhoanThu`,
`HoKhauDAO.findDangO(Connection, String)`, `PhaiThuDAO.phatSinhHangLoat` (batch).

```mermaid
flowchart TD
    S((Bắt đầu)) --> A1["[UI] Bấm Tạo khoản thu, mở KhoanThuDialog"]
    A1 --> A2["[UI] Nhập tên, loại, cách tính, loại xe, đơn giá, kỳ, ngày"]
    A2 --> D1{"KhoanThuService.kiemTraHopLe hợp lệ?"}
    D1 -- Không --> E1["[UI] Báo lỗi, giữ dialog"] --> A2
    D1 -- Có --> A3["[UI] Gán nguoiTaoId = Session.getIdNguoiDung"]
    A3 --> A4["[Service] taoKhoanThu: getConnection, setAutoCommit false"]

    subgraph TX["Transaction"]
        A4 --> D2{"trungTenTrongKy?"}
        D2 -- Có --> RB["rollback"]
        D2 -- Không --> A5["[DAO] KhoanThuDAO.insert c, kt"]
        A5 --> D3{"Khoản BAT_BUOC?"}
        D3 -- "Không, TU_NGUYEN" --> CM["commit"]
        D3 -- Có --> A6["[DAO] HoKhauDAO.findDangO c, doiTuong<br/>đếm xe nếu THEO_SO_LUONG"]
        A6 --> D4{"Có hộ đang ở và<br/>đủ diện tích nếu THEO_DIEN_TICH?"}
        D4 -- Không --> RB
        D4 -- Có --> A7["[Service] hoCanPhatSinh: với mỗi hộ tinhSoTien kt, ho<br/>làm tròn về đồng, bỏ hộ có số tiền = 0"]
        A7 --> D4b{"Còn hộ nào phải nộp?"}
        D4b -- Không --> RB
        D4b -- Có --> A8["[DAO] PhaiThuDAO.phatSinhHangLoat<br/>addBatch từng hộ, executeBatch"]
        A8 --> A9["[Service] Cộng tongDuKien"]
        A9 --> CM
    end

    RB --> E2["[UI] Báo lỗi trùng tên / không có hộ /<br/>thiếu diện tích / không hộ nào phải nộp"]
    E2 --> K((Kết thúc))
    CM --> A10["[Service] Trả KetQuaTao khoanThuId, soHoPhatSinh, tongDuKien"]
    A10 --> D5{"soHoPhatSinh > 0?"}
    D5 -- Có --> A11["[UI] Báo đã phát sinh cho N hộ, tổng dự kiến"]
    D5 -- Không --> A12["[UI] Báo đã tạo khoản đóng góp tự nguyện"]
    A11 --> A13["[UI] napDanhSach"]
    A12 --> A13
    A13 --> K
```

Công thức `tinhSoTien`:

| `cach_tinh` | Số tiền mỗi hộ |
| --- | --- |
| `THEO_DIEN_TICH` | `dien_tich` căn hộ × `don_gia` |
| `THEO_SO_LUONG` | số xe đang dùng (`ngay_ngung IS NULL`) đúng loại `doi_tuong` × `don_gia` |
| `SO_TIEN_CO_DINH` | `don_gia` |

---

## 3. Thu phí — Ghi nhận nộp tiền

Căn cứ: `ThuPhiPanel.ghiNhanNop()`, `ThuTienDialog`, `ThuPhiService.ghiNhanNop`,
`PhieuThuDAO.khoaSinhMa` / `moKhoaSinhMa` (`GET_LOCK` / `RELEASE_LOCK` của MySQL),
`PhaiThuDAO.findByIdForUpdate`, `ThuPhiService.kiemTraDangThu`, `PhieuThuDAO.sinhMaPhieu`,
`PhieuThuDAO.insert`, `PhaiThuDAO.capNhatDaNop`, `PhaiThu.tinhTrangThai`.

```mermaid
flowchart TD
    S((Bắt đầu)) --> A1["[UI] Chọn hộ, nạp công nợ và lịch sử"]
    A1 --> D0{"Đã chọn một khoản<br/>trong bảng công nợ?"}
    D0 -- Không --> W0["[UI] Cảnh báo: Hãy chọn một khoản"] --> K((Kết thúc))
    D0 -- Có --> A2["[UI] ThuTienDialog: nhập số tiền, ngày nộp,<br/>hình thức, ghi chú"]
    A2 --> D1{"Xác nhận?"}
    D1 -- Không --> K
    D1 -- Có --> D2{"soTien > 0 và<br/>ngayNop không ở tương lai?"}
    D2 -- Không --> E1["[UI] Báo lỗi"] --> K
    D2 -- Có --> A3["[Service] getConnection, setAutoCommit false"]

    subgraph TX["Transaction"]
        A3 --> L1["[DAO] khoaSinhMa: GET_LOCK sinh_ma_phieu, chờ tối đa 15 giây"]
        L1 --> DL{"Lấy được khoá?"}
        DL -- Không --> RB["rollback"]
        DL -- Có --> A4["[DAO] findByIdForUpdate<br/>SELECT ... FOR UPDATE, khoá dòng phai_thu"]
        A4 --> D3{"Tìm thấy phai_thu?"}
        D3 -- Không --> RB
        D3 -- Có --> DT{"kiemTraDangThu:<br/>khoản thu đang DANG_THU?"}
        DT -- "Không, DA_DONG" --> RB
        DT -- Có --> D4{"conNo > 0?"}
        D4 -- "Không, đã nộp đủ" --> RB
        D4 -- Có --> D5{"soTien <= conNo?"}
        D5 -- Không --> RB
        D5 -- Có --> A5["[DAO] sinhMaPhieu: MAX số thứ tự trong tháng + 1<br/>PTyyyyMM-nnnn"]
        A5 --> A6["[DAO] PhieuThuDAO.insert<br/>nguoiThuId = Session.getIdNguoiDung"]
        A6 --> A7["[DAO] capNhatDaNop: daNop + soTien"]
        A7 --> D6{"PhaiThu.tinhTrangThai"}
        D6 -- "daNop >= phaiNop" --> T1["trang_thai = DA_NOP_DU"]
        D6 -- "0 < daNop < phaiNop" --> T2["trang_thai = NOP_MOT_PHAN"]
        T1 --> CM["commit, nhả khoá dòng"]
        T2 --> CM
    end

    RB --> UL1["[DAO] moKhoaSinhMa: RELEASE_LOCK"]
    UL1 --> E2["[UI] Báo: máy khác đang ghi / không tìm thấy /<br/>khoản đã đóng / đã nộp đủ / vượt số còn nợ"] --> K
    CM --> UL2["[DAO] moKhoaSinhMa: RELEASE_LOCK"]
    UL2 --> A8["[UI] napCongNo, napLichSu,<br/>báo Mã phiếu"]
    A8 --> D7{"Muốn in biên lai?"}
    D7 -- Có --> A9["[UI] Chọn phiếu trong lịch sử,<br/>BienLaiDialog, print"] --> K
    D7 -- Không --> K
```

Khoá `GET_LOCK` luôn được lấy **đầu tiên** và nhả trong khối `finally` (sau commit
hoặc rollback), nên mã phiếu không bao giờ bị sinh trùng và không có vòng chờ khoá.

---

## 4. Huỷ phiếu thu

Căn cứ: `ThuPhiPanel.huyPhieu()`, `ThuPhiService.huyPhieu`, `PhieuThuDAO.findByIdForUpdate`,
`PhieuThuDAO.danhDauHuy` (không `DELETE`: đặt `da_huy = 1`, ghi `ly_do_huy`, `ngay_huy`,
`nguoi_huy_id`).

```mermaid
flowchart TD
    S((Bắt đầu)) --> A1["[UI] Chọn phiếu trong bảng lịch sử nộp"]
    A1 --> D0{"Đã chọn phiếu<br/>và phiếu chưa huỷ?"}
    D0 -- Không --> W0["[UI] Cảnh báo"] --> K((Kết thúc))
    D0 -- Có --> A2["[UI] JOptionPane hỏi lý do huỷ"]
    A2 --> D1{"Bấm Huỷ bỏ?"}
    D1 -- Có --> K
    D1 -- Không --> D2{"Lý do rỗng?"}
    D2 -- Có --> E1["[Service] Báo: Phải nhập lý do huỷ"] --> K
    D2 -- Không --> A4["[Service] getConnection, setAutoCommit false"]

    subgraph TX["Transaction"]
        A4 --> A3["[DAO] PhieuThuDAO.findByIdForUpdate<br/>SELECT ... FOR UPDATE OF p"]
        A3 --> D3{"Tồn tại và da_huy = 0?"}
        D3 -- Không --> RB["rollback"]
        D3 -- Có --> A5["[DAO] danhDauHuy: da_huy = 1, ly_do_huy,<br/>ngay_huy = NOW, nguoi_huy_id<br/>WHERE da_huy = 0"]
        A5 --> D4{"phaiThuId != null?<br/>khoản bắt buộc"}
        D4 -- "Không, tự nguyện" --> CM["commit"]
        D4 -- Có --> A6["[DAO] PhaiThuDAO.findByIdForUpdate phaiThuId"]
        A6 --> A7["[Service] conLai = daNop - soTien,<br/>nếu âm thì đặt 0"]
        A7 --> A8["[DAO] capNhatDaNop conLai,<br/>tính lại trạng thái"]
        A8 --> CM
    end

    A5 -. lỗi SQL .-> RB
    A8 -. lỗi SQL .-> RB
    RB --> E3["[UI] Báo: không tìm thấy / đã huỷ / lỗi"] --> K
    CM --> A9["[UI] napCongNo, napLichSu"] --> K
```

Hai người huỷ cùng một phiếu cùng lúc: người thứ hai phải chờ khoá dòng `phieu_thu`,
sau đó đọc thấy `da_huy = 1` và dừng lại, nên số đã nộp không bị trừ hai lần.

---

## 5. Ghi nhận biến động nhân khẩu

Căn cứ: `NhanKhauPanel.ghiNhanBienDong()`, `BienDongDialog`, `HoKhauService.ghiNhanBienDong`,
`BienDongDAO.insert(c, bd)`, `NhanKhauDAO.capNhatTrangThai(c, ...)`, `NhanKhauDAO.capNhatHoKhau`,
`DatabaseConnection.giaoDich`.

```mermaid
flowchart TD
    S((Bắt đầu)) --> A1["[UI] Bấm Ghi nhận biến động"]
    A1 --> A2["[Service] layDanhSachNhanKhau, layDanhSachHo"]
    A2 --> D0{"Có nhân khẩu nào?"}
    D0 -- Không --> W0["[UI] Cảnh báo: chưa có nhân khẩu"] --> K((Kết thúc))
    D0 -- Có --> A3["[UI] BienDongDialog: chọn nhân khẩu, loại,<br/>ngày, hộ cũ, hộ mới, ghi chú"]
    A3 --> D1{"Lưu?"}
    D1 -- Không --> K
    D1 -- Có --> D2{"Có ngày biến động<br/>và không ở tương lai?"}
    D2 -- Không --> E1["[UI] Báo lỗi"] --> K
    D2 -- Có --> DH{"Loại là TACH_HO<br/>hoặc CHUYEN_DEN?"}
    DH -- Có --> V1{"Đã chọn hộ mới, hộ mới tồn tại<br/>và đang DANG_O?"}
    V1 -- Không --> E1
    V1 -- Có --> V2{"TACH_HO mà hộ mới<br/>trùng hộ hiện tại?"}
    V2 -- Có --> E1
    V2 -- Không --> V3{"Người này đang là chủ hộ?"}
    V3 -- Có --> E1
    V3 -- Không --> TXS
    DH -- Không --> V4{"Có chọn hộ mới<br/>nhưng hộ không tồn tại?"}
    V4 -- Có --> E1
    V4 -- Không --> TXS

    subgraph TX["Transaction: DatabaseConnection.giaoDich"]
        TXS["[DAO] BienDongDAO.insert c, bd"] --> D3{"loaiBienDong"}
        D3 -- CHUYEN_DI --> T1["[DAO] capNhatTrangThai c, DA_CHUYEN_DI"]
        D3 -- TU --> T2["[DAO] capNhatTrangThai c, DA_MAT"]
        D3 -- "CHUYEN_DEN hoặc SINH" --> T3["[DAO] capNhatTrangThai c, THUONG_TRU"]
        D3 -- TACH_HO --> T4["Giữ nguyên trạng thái"]
        T3 --> DM{"Đổi hộ?<br/>TACH_HO hoặc CHUYEN_DEN"}
        T4 --> DM
        DM -- Có --> MV["[DAO] NhanKhauDAO.capNhatHoKhau c, hoKhauMoiId"]
        DM -- Không --> CM["commit"]
        MV --> CM
        T1 --> CM
        T2 --> CM
    end

    CM --> A5["[UI] napDanhSach"] --> K
```

Mọi bước ghi (biến động, trạng thái, hộ khẩu) nằm trong một transaction: lỗi ở bước
nào cũng rollback toàn bộ.

---

## 6. Đăng ký tạm vắng

Căn cứ: `TamTruTamVangPanel.themTamVang()`, `TamVangDialog`, `HoKhauService.themTamVang`,
`TamTruTamVangDAO.insertTamVang(c, ...)`, `NhanKhauDAO.capNhatTrangThai(c, ...)`,
`DatabaseConnection.giaoDich`.

```mermaid
flowchart TD
    S((Bắt đầu)) --> A1["[UI] Mở tab Tạm trú / Tạm vắng,<br/>bấm Đăng ký tạm vắng"]
    A1 --> A2["[UI] TamVangDialog: chọn nhân khẩu,<br/>từ ngày, đến ngày, nơi đến, lý do"]
    A2 --> D1{"Lưu?"}
    D1 -- Không --> K((Kết thúc))
    D1 -- Có --> A3["[Service] HoKhauService.themTamVang tv"]
    A3 --> D2{"nhanKhauId > 0?"}
    D2 -- Không --> E1["Báo: Chưa chọn nhân khẩu"] --> K
    D2 -- Có --> D3{"Đủ hai ngày và<br/>denNgay >= tuNgay?"}
    D3 -- Không --> E2["Báo: lỗi khoảng ngày"] --> K
    D3 -- Có --> A0["[DAO] NhanKhauDAO.findById"]
    A0 --> D4{"Nhân khẩu tồn tại và<br/>đang THUONG_TRU?"}
    D4 -- Không --> E3["Báo: chỉ đăng ký tạm vắng<br/>cho người đang thường trú"] --> K
    D4 -- Có --> A4

    subgraph TX["Transaction: DatabaseConnection.giaoDich"]
        A4["[DAO] TamTruTamVangDAO.insertTamVang c, tv"] --> A5["[DAO] NhanKhauDAO.capNhatTrangThai<br/>c, nhanKhauId, TAM_VANG"]
        A5 --> CM["commit"]
    end

    A4 -. "CHECK den_ngay >= tu_ngay<br/>hoặc lỗi SQL" .-> RB["rollback"]
    RB --> E4["[UI] hienLoi"] --> K
    CM --> A6["[UI] Nạp lại danh sách tạm vắng"] --> K
```

Chiều ngược lại, `HoKhauService.xoaTamVang` cũng chạy trong một `giaoDich`:
`findNhanKhauIdCuaTamVang(c, id)` → `deleteTamVang(c, id)` →
`capNhatTrangThaiNeu(c, nhanKhauId, TAM_VANG, THUONG_TRU)` (chỉ đưa về thường trú nếu
người đó vẫn đang tạm vắng).
