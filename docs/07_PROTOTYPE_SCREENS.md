# Prototype / danh mục màn hình

Ảnh dưới đây được chụp từ **ứng dụng thật** đang chạy trên dữ liệu mẫu `02_du_lieu_mau.sql`, ngày 17/12/2026. Ảnh M-16 đến M-18 được dựng bằng công cụ `AnhManHinh` với dữ liệu giả.

Giao diện gồm 1 cửa sổ đăng nhập, 1 cửa sổ chính có 9 tab và 14 hộp thoại, tổng cộng **24 màn hình**.

## 1. Danh mục

| Mã | Màn hình | Lớp | Sprint | Ảnh |
|---|---|---|---|---|
| M-01 | Đăng nhập | `view/LoginFrame` | 1 | ✔ |
| M-02 | Tab Hộ khẩu (danh sách, nhân khẩu trong hộ, công nợ) | `view/panel/HoKhauPanel` | 1 | ✔ |
| M-03 | Tab Nhân khẩu (danh sách, lịch sử biến động) | `view/panel/NhanKhauPanel` | 1 | ✔ |
| M-04 | Tab Tạm trú / Tạm vắng | `view/panel/TamTruTamVangPanel` | 2 | ✔ |
| M-05 | Tab Phương tiện | `view/panel/PhuongTienPanel` | 2 | ✔ |
| M-06 | Tab Khoản thu | `view/panel/KhoanThuPanel` | 1 | ✔ |
| M-07 | Tab Thu phí | `view/panel/ThuPhiPanel` | 1 | ✔ |
| M-08 | Tab Điện nước | `view/panel/HoaDonDichVuPanel` | 2 | ✔ |
| M-09 | Tab Thống kê (số liệu, bảng, biểu đồ) | `view/panel/ThongKePanel`, `view/BieuDoCot` | 1 | ✔ |
| M-10 | Tab Tài khoản | `view/panel/TaiKhoanPanel` | 1 | ✔ |
| M-11 | Hộp thoại Thêm căn hộ | `view/dialog/CanHoDialog` | 2 | ✔ |
| M-12 | Hộp thoại Thêm/sửa hộ khẩu | `view/dialog/HoKhauDialog` | 1 | |
| M-13 | Hộp thoại Thêm/sửa nhân khẩu | `view/dialog/NhanKhauDialog` | 1 | |
| M-14 | Hộp thoại Ghi nhận biến động | `view/dialog/BienDongDialog` | 1 | |
| M-15 | Hộp thoại Đăng ký tạm trú | `view/dialog/TamTruDialog` | 2 | ✔ |
| M-16 | Hộp thoại Đăng ký tạm vắng | `view/dialog/TamVangDialog` | 2 | ✔ |
| M-17 | Hộp thoại Đăng ký/sửa phương tiện | `view/dialog/PhuongTienDialog` | 2 | ✔ |
| M-18 | Hộp thoại Tạo/sửa khoản thu | `view/dialog/KhoanThuDialog` | 1 | ✔ |
| M-19 | Hộp thoại Thu tiền (khoản bắt buộc) | `view/dialog/ThuTienDialog` | 1 | ✔ |
| M-20 | Hộp thoại Đóng góp tự nguyện | `view/dialog/DongGopDialog` | 1 | |
| M-21 | Biên lai | `view/dialog/BienLaiDialog` | 1 | ✔ |
| M-22 | Hộp thoại Nhập/sửa hóa đơn dịch vụ | `view/dialog/HoaDonDialog` | 2 | ✔ |
| M-23 | Hộp thoại Thêm/sửa tài khoản | `view/dialog/TaiKhoanDialog` | 1 | |
| M-24 | Hộp thoại Đổi mật khẩu | `view/dialog/DoiMatKhauDialog` | 1 | |

## 2. Luồng điều hướng

```mermaid
flowchart LR
    M01[M-01 Đăng nhập] -->|đúng mật khẩu| MAIN[Cửa sổ chính - 9 tab]
    MAIN --> M02[Hộ khẩu] --> M11[Thêm căn hộ] & M12[Hộ khẩu]
    MAIN --> M03[Nhân khẩu] --> M13[Nhân khẩu] & M14[Biến động]
    MAIN --> M04[Tạm trú / Tạm vắng] --> M15[Tạm trú] & M16[Tạm vắng]
    MAIN --> M05[Phương tiện] --> M17[Phương tiện]
    MAIN --> M06[Khoản thu] --> M18[Khoản thu]
    MAIN --> M07[Thu phí] --> M19[Thu tiền] & M20[Đóng góp]
    M19 --> M21[Biên lai]
    M20 --> M21
    MAIN --> M08[Điện nước] --> M22[Hóa đơn]
    MAIN --> M09[Thống kê]
    MAIN --> M10[Tài khoản] --> M23[Tài khoản]
    MAIN -->|nút trên thanh tiêu đề| M24[Đổi mật khẩu]
    MAIN -->|Đăng xuất| M01
```

## 3. Nguyên tắc giao diện

- **Một cửa sổ, nhiều tab.** Mỗi lần chuyển tab, dữ liệu của tab đó được nạp lại để số liệu không bị cũ.
- **Thanh công cụ** màu xanh nhạt ở trên, bảng ở giữa, dòng tóm tắt ở dưới. Nút chính (thêm mới) màu xanh đậm.
- **Truy vấn chạy nền** qua `UiUtil.chayNen`, nên giao diện không bị treo.
- Lỗi nhập liệu hiện cảnh báo vàng. Lỗi CSDL hiện thông báo đỏ.
- Ngày nhập theo dạng `dd/MM/yyyy`, tiền theo dạng `641.750`.

## 4. Ảnh màn hình

### M-01 Đăng nhập
![Đăng nhập](screenshots/10-dang-nhap.png)

### M-02 Hộ khẩu
![Hộ khẩu](screenshots/01-ho-khau.png)

### M-03 Nhân khẩu
![Nhân khẩu](screenshots/02-nhan-khau.png)

### M-04 Tạm trú / Tạm vắng
![Tạm trú tạm vắng](screenshots/03-tam-tru-tam-vang.png)

### M-05 Phương tiện
![Phương tiện](screenshots/04-phuong-tien.png)

### M-06 Khoản thu
![Khoản thu](screenshots/05-khoan-thu.png)

Ảnh chụp trước khi thêm nút **Đóng / Mở lại** (đổi trạng thái khoản thu giữa Đang thu và Đã đóng; khoản đã đóng không nhận nộp tiền). Nút này nằm cạnh các nút Thêm, Sửa, Xoá.

### M-07 Thu phí
![Thu phí](screenshots/06-thu-phi.png)

### M-08 Điện nước
![Điện nước](screenshots/07-dien-nuoc.png)

### M-09 Thống kê
![Thống kê](screenshots/08-thong-ke.png)

### M-10 Tài khoản
![Tài khoản](screenshots/09-tai-khoan.png)

### Hộp thoại

| M-11 Thêm căn hộ | M-15 Tạm trú | M-16 Tạm vắng |
|---|---|---|
| ![](screenshots/11-hop-thoai-can-ho.png) | ![](screenshots/12-hop-thoai-tam-tru.png) | ![](screenshots/13-hop-thoai-tam-vang.png) |

| M-17 Phương tiện | M-22 Hóa đơn | M-18 Khoản thu |
|---|---|---|
| ![](screenshots/14-hop-thoai-phuong-tien.png) | ![](screenshots/15-hop-thoai-hoa-don.png) | ![](screenshots/16-hop-thoai-khoan-thu.png) |

| M-19 Thu tiền | M-21 Biên lai |
|---|---|
| ![](screenshots/17-hop-thoai-thu-tien.png) | ![](screenshots/18-bien-lai.png) |
