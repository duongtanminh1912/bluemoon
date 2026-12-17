# Sơ đồ thành phần / gói — BlueMoon

## 1. Sơ đồ gói và phụ thuộc

Mỗi khối là một package Java dưới `com.bluemoon`. Mũi tên liền `-->` là phụ thuộc
biên dịch (lớp ở gói nguồn `import` lớp ở gói đích). Mũi tên nét đứt là phụ thuộc
lúc chạy (đọc file cấu hình, nạp driver qua JDBC).

```mermaid
flowchart TB
    subgraph APP["bluemoon.jar — com.bluemoon"]
        direction TB
        MAIN["Main<br/>điểm khởi động, đặt LookAndFeel và font"]

        subgraph VIEW["view"]
            direction LR
            VF["LoginFrame, MainFrame<br/>UiUtil, Form, BieuDoCot"]
            VP["view.panel<br/>HoKhauPanel, NhanKhauPanel, KhoanThuPanel,<br/>ThuPhiPanel, ThongKePanel, TaiKhoanPanel,<br/>TamTruTamVangPanel, PhuongTienPanel, HoaDonDichVuPanel"]
            VD["view.dialog<br/>HoKhauDialog, NhanKhauDialog, BienDongDialog,<br/>KhoanThuDialog, ThuTienDialog, DongGopDialog,<br/>BienLaiDialog, TaiKhoanDialog, DoiMatKhauDialog, CanHoDialog,<br/>TamTruDialog, TamVangDialog, PhuongTienDialog, HoaDonDialog"]
            VT["view.table<br/>BangModel và các TableModel"]
        end

        subgraph SERVICE["service"]
            S1["AuthService<br/>HoKhauService<br/>KhoanThuService<br/>ThuPhiService<br/>ThongKeService<br/>DichVuService"]
        end

        subgraph DAO["dao — toàn bộ SQL"]
            D1["TaiKhoanDAO, CanHoDAO, HoKhauDAO,<br/>NhanKhauDAO, BienDongDAO, TamTruTamVangDAO,<br/>KhoanThuDAO, PhaiThuDAO, PhieuThuDAO,<br/>ThongKeDAO, PhuongTienDAO, HoaDonDichVuDAO,<br/>DaoUtil"]
        end

        MODEL["model<br/>POJO: TaiKhoan, CanHo, HoKhau, NhanKhau,<br/>BienDongNhanKhau, TamTru, TamVang, KhoanThu,<br/>PhaiThu, PhieuThu, ThongKeRow,<br/>PhuongTien, HoaDonDichVu"]
        UTIL["util<br/>Session, PasswordUtil, CurrencyUtil,<br/>DocSoUtil, CsvExporter"]
        CONFIG["config<br/>DatabaseConnection, giaoDich"]
    end

    PROPS[/"db.properties<br/>cạnh file jar, hoặc trong classpath"/]
    JDBC["mysql-connector-j 8.3.0<br/>com.mysql.cj.jdbc.Driver"]
    JDK["Java SE 17<br/>Swing, java.sql, javax.crypto PBKDF2,<br/>java.awt.print"]
    MYSQL[("MySQL 8<br/>CSDL bluemoon")]
    CSVF[/"File .csv báo cáo"/]

    MAIN --> VF
    VF --> VP
    VP --> VD
    VP --> VT
    VP --> SERVICE
    VF --> SERVICE
    VD --> MODEL
    VT --> MODEL
    VIEW --> UTIL
    SERVICE --> DAO
    SERVICE --> MODEL
    SERVICE --> UTIL
    SERVICE --> CONFIG
    DAO --> MODEL
    DAO --> CONFIG
    UTIL --> MODEL

    CONFIG -. "đọc lúc nạp lớp" .-> PROPS
    CONFIG -. "DriverManager.getConnection" .-> JDBC
    JDBC -. "TCP 3306" .-> MYSQL
    UTIL -. "CsvExporter.xuat" .-> CSVF
    APP -. "chạy trên" .-> JDK
```

## 2. Giải thích

| Gói | Trách nhiệm | Được phép phụ thuộc vào |
| --- | --- | --- |
| `com.bluemoon` (`Main`) | Đặt giao diện hệ điều hành, font hỗ trợ tiếng Việt, mở `LoginFrame` trên EDT. | `view` |
| `view`, `view.panel`, `view.dialog`, `view.table` | Giao diện Swing. Không có SQL. Gọi service qua `UiUtil.chayNen` (SwingWorker). | `service`, `model`, `util` |
| `service` | Kiểm tra hợp lệ, quy tắc nghiệp vụ, transaction. | `dao`, `model`, `util`, `config` (mở `Connection` cho transaction, hoặc gọi `DatabaseConnection.giaoDich`) |
| `dao` | Toàn bộ câu SQL, ánh xạ `ResultSet` sang model. | `model`, `config` |
| `model` | POJO, hằng số trạng thái, vài hàm tính thuần (`PhaiThu.tinhTrangThai`, `ThongKeRow.getTyLe`). | không phụ thuộc gói nào khác của ứng dụng |
| `util` | Băm mật khẩu PBKDF2, định dạng/đọc tiền và ngày, đọc số thành chữ, xuất CSV, phiên đăng nhập. | `model` (chỉ `Session` dùng `TaiKhoan`) |
| `config` | Đọc `db.properties`, cấp `Connection` mới cho mỗi lần gọi; `giaoDich(ViecGiaoDich)` chạy một nhóm lệnh trong một transaction (commit hoặc rollback toàn bộ). | JDBC |

Thư viện ngoài **duy nhất** là `com.mysql:mysql-connector-j:8.3.0` (khai báo trong
`pom.xml`). Khối `poi-ooxml` để xuất `.xlsx` đang được comment, chưa dùng.

Thành phần v2.0 mới thêm: `PhuongTien`, `HoaDonDichVu`,
`PhuongTienDAO`, `HoaDonDichVuDAO`, `DichVuService`, `TamTruTamVangPanel`,
`PhuongTienPanel`, `HoaDonDichVuPanel` cùng các dialog và table model. Tạm trú /
tạm vắng dùng lại `HoKhauService` và `TamTruTamVangDAO` đã có.

## 3. Sơ đồ thành phần theo nghiệp vụ

Sơ đồ này nhìn theo chiều dọc: mỗi phân hệ là một chuỗi panel → service → DAO → bảng.

```mermaid
flowchart LR
    subgraph C1["Phân hệ Tài khoản"]
        TaiKhoanPanel --> AuthService --> TaiKhoanDAO --> t1[(tai_khoan)]
        LoginFrame --> AuthService
    end
    subgraph C2["Phân hệ Dân cư"]
        HoKhauPanel --> HoKhauService
        NhanKhauPanel --> HoKhauService
        TamTruTamVangPanel --> HoKhauService
        HoKhauService --> HoKhauDAO --> t2[("ho_khau, can_ho")]
        HoKhauService --> NhanKhauDAO --> t3[(nhan_khau)]
        HoKhauService --> BienDongDAO --> t4[(bien_dong_nhan_khau)]
        HoKhauService --> TamTruTamVangDAO --> t5[("tam_tru, tam_vang")]
        HoKhauService --> CanHoDAO --> t2
    end
    subgraph C3["Phân hệ Thu phí"]
        KhoanThuPanel --> KhoanThuService
        ThuPhiPanel --> ThuPhiService
        KhoanThuService --> KhoanThuDAO --> t6[(khoan_thu)]
        KhoanThuService --> PhaiThuDAO --> t7[(phai_thu)]
        ThuPhiService --> PhaiThuDAO
        ThuPhiService --> PhieuThuDAO --> t8[(phieu_thu)]
    end
    subgraph C4["Phân hệ Thống kê"]
        ThongKePanel --> ThongKeService --> ThongKeDAO --> t9[("khoan_thu, phai_thu,<br/>phieu_thu, ho_khau")]
    end
    subgraph C5["Phân hệ Dịch vụ v2.0"]
        PhuongTienPanel --> DichVuService
        HoaDonDichVuPanel --> DichVuService
        PhuongTienPanel -. danh sách hộ .-> HoKhauService
        HoaDonDichVuPanel -. danh sách hộ .-> HoKhauService
        DichVuService --> PhuongTienDAO --> t10[(phuong_tien)]
        DichVuService --> HoaDonDichVuDAO --> t11[(hoa_don_dich_vu)]
    end
```
