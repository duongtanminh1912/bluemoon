# Sơ đồ tuần tự — BlueMoon

Các sơ đồ dùng đúng tên lớp và tên phương thức trong mã nguồn. Mọi lời gọi từ
panel xuống service đều đi qua `UiUtil.chayNen` (bọc `SwingWorker`): phần truy vấn
chạy ở luồng nền, phần cập nhật giao diện chạy lại trên EDT. Để sơ đồ gọn, bước
này được ghi chú một lần thay vì vẽ ở mọi sơ đồ.

---

## 1. Đăng nhập

```mermaid
sequenceDiagram
    autonumber
    actor ND as Người dùng
    participant LF as LoginFrame
    participant UI as UiUtil
    participant AS as AuthService
    participant DAO as TaiKhoanDAO
    participant DBC as DatabaseConnection
    participant PU as PasswordUtil
    participant SS as Session
    participant DB as MySQL

    Note over LF: Constructor gọi kiemTraKetNoiNen
    LF->>UI: chayNen(kiemTraKetNoi)
    UI->>DBC: kiemTraKetNoi()
    DBC->>DB: getConnection, isValid(3)
    DB-->>DBC: OK
    ND->>LF: Nhập tên đăng nhập, mật khẩu, bấm Đăng nhập
    LF->>UI: chayNen(authService.dangNhap)
    UI->>AS: dangNhap(tenDangNhap, matKhau)
    AS->>AS: kiểm tra không rỗng
    AS->>DAO: findByTenDangNhap(ten.trim())
    DAO->>DBC: getConnection()
    DAO->>DB: SELECT ... FROM tai_khoan WHERE ten_dang_nhap = ?
    DB-->>DAO: ResultSet
    DAO-->>AS: TaiKhoan hoặc null
    alt Không có tài khoản
        AS-->>UI: IllegalArgumentException sai thông tin
    else Có tài khoản
        AS->>PU: check(matKhau, tk.getMatKhauHash())
        PU-->>AS: true / false
        alt Sai mật khẩu
            AS-->>UI: IllegalArgumentException sai thông tin
        else Tài khoản bị khoá
            AS-->>UI: IllegalArgumentException tài khoản đã bị khoá
        else Hợp lệ
            AS->>SS: dangNhap(tk)
            AS-->>UI: TaiKhoan
        end
    end
    alt Thành công
        UI->>LF: khiXong(taiKhoan)
        LF->>LF: dispose()
        LF->>LF: new MainFrame().setVisible(true)
    else Lỗi
        UI->>LF: khiLoi(ex)
        LF->>ND: Hiện thông báo lỗi, xoá ô mật khẩu
    end
```

---

## 2. Tạo khoản thu

```mermaid
sequenceDiagram
    autonumber
    actor ND as Người dùng
    participant P as KhoanThuPanel
    participant D as KhoanThuDialog
    participant S as KhoanThuService
    participant DBC as DatabaseConnection
    participant KDAO as KhoanThuDAO
    participant HDAO as HoKhauDAO
    participant PDAO as PhaiThuDAO
    participant DB as MySQL

    ND->>P: Bấm Tạo khoản thu
    P->>D: new KhoanThuDialog(owner, null)
    ND->>D: Nhập thông tin, bấm Lưu
    D->>S: kiemTraHopLe(kt) [static]
    D->>D: setNguoiTaoId(Session.getIdNguoiDung())
    D-->>P: daLuu() = true, getKhoanThu()
    P->>S: taoKhoanThu(kt) qua UiUtil.chayNen
    S->>S: kiemTraHopLe(kt)
    S->>DBC: getConnection()
    DBC-->>S: Connection c
    S->>DB: c.setAutoCommit(false)
    S->>KDAO: trungTenTrongKy(c, ten, ky, 0)
    KDAO->>DB: SELECT COUNT(*) FROM khoan_thu ...
    KDAO-->>S: false
    S->>KDAO: insert(c, kt)
    KDAO->>DB: INSERT INTO khoan_thu ...
    KDAO-->>S: khoanThuId
    opt kt.laBatBuoc()
        S->>S: hoCanPhatSinh(c, kt)
        S->>HDAO: findDangO(c, kt.getDoiTuong())
        HDAO->>DB: SELECT hộ DANG_O + đếm xe nếu có loaiXe
        HDAO-->>S: List[HoKhau]
        S->>S: kiemTraDuLieuHo, bỏ hộ có tinhSoTien = 0
        Note over S: Không còn hộ nào thì ném IllegalStateException
        S->>PDAO: phatSinhHangLoat(c, khoanThuId, dsHo, ho -> tinhSoTien(kt, ho))
        loop Mỗi hộ trong dsHo
            PDAO->>S: tinhSoTien(kt, ho)
            S-->>PDAO: BigDecimal
            PDAO->>PDAO: addBatch()
        end
        PDAO->>DB: executeBatch() INSERT INTO phai_thu
        PDAO-->>S: soHo
        S->>S: cộng tongDuKien
    end
    alt Không lỗi
        S->>DB: c.commit()
        S-->>P: KetQuaTao(khoanThuId, soHo, tongDuKien)
        P->>P: napDanhSach()
        P->>ND: Thông báo số hộ phát sinh và tổng dự kiến
    else SQLException hoặc RuntimeException
        S->>DB: c.rollback()
        S-->>P: ném lại ngoại lệ
        P->>ND: UiUtil.hienLoi
    end
    S->>DB: setAutoCommit(true), close()
```

---

## 3. Ghi nhận nộp tiền — `ThuPhiService.ghiNhanNop`

Hai lớp khoá phối hợp với nhau:

1. `PhieuThuDAO.khoaSinhMa` lấy khoá tên `bluemoon.sinh_ma_phieu` bằng `GET_LOCK` của MySQL,
   **trước** khi khoá bất kỳ dòng nào. Vì mọi thao tác tạo phiếu đều lấy khoá này đầu tiên
   nên không thể có vòng chờ khoá, và hai máy không bao giờ sinh trùng mã phiếu.
2. `PhaiThuDAO.findByIdForUpdate` khoá dòng `phai_thu` (`SELECT ... FOR UPDATE`) để
   số đã nộp không bị ghi đè.

```mermaid
sequenceDiagram
    autonumber
    actor ND as Kế toán
    participant P as ThuPhiPanel
    participant D as ThuTienDialog
    participant S as ThuPhiService
    participant DBC as DatabaseConnection
    participant PH as PhieuThuDAO
    participant PT as PhaiThuDAO
    participant KT as KhoanThuDAO
    participant SS as Session
    participant DB as MySQL

    ND->>P: Chọn khoản trong bảng công nợ, bấm Ghi nhận nộp tiền
    P->>P: modelCongNo.getAt(UiUtil.dongDangChon(bangCongNo))
    P->>D: new ThuTienDialog(owner, phaiThu)
    ND->>D: Nhập số tiền, ngày nộp, hình thức, ghi chú
    D-->>P: daXacNhan() = true
    P->>S: ghiNhanNop(phaiThuId, soTien, ngayNop, hinhThuc, ghiChu)
    S->>S: kiemTraSoTien, kiemTraNgayNop
    S->>DBC: getConnection()
    S->>DB: setAutoCommit(false)
    S->>PH: khoaSinhMa(c)
    PH->>DB: SELECT GET_LOCK('bluemoon.sinh_ma_phieu', 15)
    alt Không lấy được khoá sau 15 giây
        PH-->>S: IllegalStateException máy khác đang ghi phiếu
    else Lấy được khoá
        S->>PT: findByIdForUpdate(c, phaiThuId)
        PT->>DB: SELECT ... FROM phai_thu ... WHERE pt.id = ? FOR UPDATE
        Note over DB: Khoá dòng phai_thu đến hết transaction
        PT-->>S: PhaiThu pt
        S->>S: kiemTraDangThu(c, pt.khoanThuId)
        S->>KT: layTrangThai(c, khoanThuId)
        KT->>DB: SELECT trang_thai FROM khoan_thu WHERE id = ?
        KT-->>S: DANG_THU hoặc DA_DONG
        alt pt null, khoản DA_DONG, conNo <= 0 hoặc soTien > conNo
            S->>DB: rollback()
            S-->>P: IllegalArgumentException
            P->>ND: Báo lỗi
        else Hợp lệ
            S->>PH: sinhMaPhieu(c, ngayNop)
            PH->>DB: SELECT MAX số thứ tự WHERE ma_phieu LIKE 'PTyyyyMM-%'
            PH-->>S: PTyyyyMM-nnnn
            S->>SS: getIdNguoiDung()
            SS-->>S: nguoiThuId
            S->>PH: insert(c, phieuThu)
            PH->>DB: INSERT INTO phieu_thu ...
            S->>PT: capNhatDaNop(c, pt.id, daNop + soTien, phaiNop)
            PT->>PT: PhaiThu.tinhTrangThai(daNopMoi, phaiNop)
            PT->>DB: UPDATE phai_thu SET so_tien_da_nop, trang_thai
            S->>DB: commit()
            Note over DB: Nhả khoá dòng phai_thu
            S-->>P: maPhieu
            P->>P: napCongNo(), napLichSu()
            P->>ND: Đã ghi nhận. Mã phiếu ...
        end
    end
    Note over S,DB: finally, sau commit hoặc rollback
    S->>PH: moKhoaSinhMa(c)
    PH->>DB: SELECT RELEASE_LOCK('bluemoon.sinh_ma_phieu')
    S->>DB: setAutoCommit(true), close()
```

`ghiNhanDongGop` (khoản tự nguyện) đi cùng trình tự nhưng không có bước khoá
`phai_thu`: `khoaSinhMa` → `kiemTraDangThu` → `sinhMaPhieu` → `insert` → `commit` → `moKhoaSinhMa`.

---

## 4. Huỷ phiếu thu — `ThuPhiService.huyPhieu`

```mermaid
sequenceDiagram
    autonumber
    actor ND as Kế toán
    participant P as ThuPhiPanel
    participant S as ThuPhiService
    participant PH as PhieuThuDAO
    participant PT as PhaiThuDAO
    participant SS as Session
    participant DB as MySQL

    ND->>P: Chọn phiếu trong lịch sử, bấm Huỷ phiếu
    P->>P: kiểm tra đã chọn và !p.isDaHuy()
    P->>ND: JOptionPane hỏi lý do huỷ
    ND-->>P: lyDo
    P->>S: huyPhieu(p.getId(), lyDo)
    S->>S: lyDo rỗng thì báo lỗi
    S->>DB: getConnection, setAutoCommit(false)
    S->>PH: findByIdForUpdate(c, phieuThuId)
    PH->>DB: SELECT ... WHERE p.id = ? FOR UPDATE OF p
    Note over DB: Khoá dòng phieu_thu, người huỷ thứ hai phải chờ
    PH-->>S: PhieuThu p
    alt null hoặc p.isDaHuy()
        S->>DB: rollback()
        S-->>P: IllegalArgumentException
    else Hợp lệ
        S->>SS: getIdNguoiDung()
        SS-->>S: nguoiHuyId
        S->>PH: danhDauHuy(c, phieuThuId, lyDo.trim(), nguoiHuyId)
        PH->>DB: UPDATE phieu_thu SET da_huy = 1, ly_do_huy, ngay_huy = NOW(), nguoi_huy_id WHERE id = ? AND da_huy = 0
        opt p.getPhaiThuId() != null
            S->>PT: findByIdForUpdate(c, phaiThuId)
            PT->>DB: SELECT ... FOR UPDATE
            PT-->>S: PhaiThu pt
            S->>S: conLai = max(0, daNop - soTien)
            S->>PT: capNhatDaNop(c, pt.id, conLai, phaiNop)
            PT->>DB: UPDATE phai_thu SET so_tien_da_nop, trang_thai
        end
        alt Thành công
            S->>DB: commit()
            S-->>P: void
            P->>P: napCongNo(), napLichSu()
        else Lỗi, kể cả UPDATE không trúng dòng nào
            S->>DB: rollback()
            S-->>P: ném ngoại lệ
        end
    end
    S->>DB: setAutoCommit(true), close()
```

---

## 5. Xem thống kê và xuất CSV

```mermaid
sequenceDiagram
    autonumber
    actor ND as Người dùng
    participant MF as MainFrame
    participant P as ThongKePanel
    participant KS as KhoanThuService
    participant TS as ThongKeService
    participant TD as ThongKeDAO
    participant CSV as CsvExporter
    participant DB as MySQL
    participant FS as Hệ thống tệp

    ND->>MF: Chọn tab Thống kê
    MF->>P: napDanhSachKy()
    P->>KS: layDanhSachKy()
    KS-->>P: List[String] hoặc rỗng thì dùng kyThuHienTai()
    ND->>P: Chọn kỳ
    P->>P: napThongKe()
    par Tổng quan
        P->>TS: tongQuan(ky)
        TS->>TD: tongQuan(ky)
        TD->>DB: SUM phai_thu, NULLIF tránh chia 0
        TD-->>P: TongQuan
    and Chi tiết
        P->>TS: chiTietTheoKhoanThu(ky)
        TS->>TD: theoKhoanThu(ky)
        TD->>DB: SELECT ... phieu_thu da_huy = 0
        TD-->>P: List[ThongKeRow]
        P->>P: model.setDuLieu, veBieuDo(ky, ds)
    and Đóng góp tự nguyện
        P->>TS: thongKeDongGop(ky)
        TS->>TD: thongKeDongGop(ky)
        TD-->>P: List[DongGop]
        P->>P: lblDongGop hiển thị số hộ, tổng thu, mức trung bình
    end

    ND->>P: Bấm Xuất báo cáo
    alt Bảng rỗng
        P->>ND: Kỳ này chưa có dữ liệu để xuất
    else Có dữ liệu
        P->>ND: JFileChooser gợi ý thong_ke_ky.csv
        ND-->>P: File
        P->>TS: xuatThongKe(file, ky, model.getDuLieu())
        TS->>TS: dựng tiêu đề + dòng + dòng TỔNG CỘNG
        TS->>CSV: xuat(file, tieuDe, dsDong)
        CSV->>FS: Ghi UTF-8 BOM, dấu phân cách chấm phẩy
        CSV-->>TS: OK
        TS-->>P: OK
        P->>ND: Đã lưu đường dẫn file
    end
```

> Ghi chú: ở sơ đồ 5, khối `par` thể hiện ba lời gọi `UiUtil.chayNen` độc lập được
> panel phát ra liên tiếp; mỗi lời gọi chạy trong một `SwingWorker` riêng nên có thể
> hoàn tất theo thứ tự bất kỳ.
