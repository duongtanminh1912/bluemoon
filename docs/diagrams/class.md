# Sơ đồ lớp — BlueMoon

Vì hệ thống có hơn 60 lớp, sơ đồ được tách thành 5 phần để dễ đọc:

1. Tổng quan các tầng
2. Tầng model (POJO ánh xạ bảng)
3. Tầng DAO (toàn bộ SQL) + `config` + `util`
4. Tầng service (nghiệp vụ, transaction)
5. Tầng view (Swing)

Ký hiệu: `+` public, `-` private, `~` package-private; `$` sau tên phương thức là
phương thức static. Chỉ liệt kê thuộc tính và phương thức quan trọng (bỏ getter/setter).

> Các lớp đánh dấu `«v2.0»` (`PhuongTien`, `HoaDonDichVu`, `PhuongTienDAO`,
> `HoaDonDichVuDAO`, `DichVuService`, `TamTruTamVangPanel`, `PhuongTienPanel`,
> `HoaDonDichVuPanel` cùng các dialog và table model đi kèm) là phần mở rộng mới
> được thêm vào; tên phương thức đã đối chiếu với mã nguồn hiện tại.

---

## 1. Tổng quan các tầng

```mermaid
classDiagram
    direction TB

    class Main {
        +main(String[] args)$
    }
    class LoginFrame
    class MainFrame
    class Panels["view.panel.*Panel"]
    class Dialogs["view.dialog.*Dialog"]
    class TableModels["view.table.*TableModel"]
    class Services["service.*Service"]
    class DAOs["dao.*DAO"]
    class Models["model.*"]
    class DatabaseConnection
    class Session
    class Utils["util: PasswordUtil, CurrencyUtil, DocSoUtil, CsvExporter"]

    Main ..> LoginFrame : khởi động trên EDT
    LoginFrame ..> MainFrame : đăng nhập thành công
    MainFrame *-- Panels : JTabbedPane
    Panels ..> Dialogs : mở
    Panels *-- TableModels
    Panels ..> Services : gọi qua UiUtil.chayNen
    Services ..> DAOs
    Services ..> Session
    Services ..> Utils
    DAOs ..> DatabaseConnection : getConnection
    DAOs ..> Models : map ResultSet
    Services ..> Models
    Panels ..> Models
```

Quy tắc phụ thuộc: chỉ đi một chiều `view → service → dao → MySQL`. Không có câu
SQL nào nằm ngoài package `dao`. Khi cần transaction, service tự mở `Connection`
rồi truyền vào các phương thức DAO có tham số `Connection c`.

---

## 2. Tầng model

```mermaid
classDiagram
    direction LR

    class TaiKhoan {
        +String TRUONG_BAN$
        +String KE_TOAN$
        -int id
        -String tenDangNhap
        -String matKhauHash
        -String hoTen
        -String soDienThoai
        -String email
        -String vaiTro
        -boolean hoatDong
        -LocalDateTime ngayTao
        +getTenVaiTro() String
    }

    class CanHo {
        +String KIOT$
        +String CAN_HO$
        +String PENTHOUSE$
        -int id
        -String soCanHo
        -int tang
        -BigDecimal dienTich
        -String loai
        -String trangThai
    }

    class HoKhau {
        +String DANG_O$
        +String DA_CHUYEN_DI$
        -int id
        -String maHoKhau
        -int canHoId
        -Integer chuHoId
        -LocalDate ngayLap
        -String trangThai
        -String soCanHo
        -BigDecimal dienTich
        -String tenChuHo
        -int soNhanKhau
        -int soLuongTinhPhi
    }

    class NhanKhau {
        +String THUONG_TRU$
        +String TAM_VANG$
        +String DA_CHUYEN_DI$
        +String DA_MAT$
        -int id
        -String hoTen
        -LocalDate ngaySinh
        -String gioiTinh
        -String cccd
        -String soDienThoai
        -Integer hoKhauId
        -String quanHeChuHo
        -LocalDate ngayThem
        -String trangThai
    }

    class BienDongNhanKhau {
        +String CHUYEN_DEN$
        +String CHUYEN_DI$
        +String SINH$
        +String TU$
        +String TACH_HO$
        -int id
        -int nhanKhauId
        -String loaiBienDong
        -LocalDate ngayBienDong
        -Integer hoKhauCuId
        -Integer hoKhauMoiId
        -String ghiChu
    }

    class TamTru {
        -int id
        -String hoTen
        -String cccd
        -int hoKhauId
        -LocalDate tuNgay
        -LocalDate denNgay
        -String lyDo
    }

    class TamVang {
        -int id
        -int nhanKhauId
        -LocalDate tuNgay
        -LocalDate denNgay
        -String noiDen
        -String lyDo
    }

    class KhoanThu {
        +String BAT_BUOC$
        +String TU_NGUYEN$
        +String THEO_DIEN_TICH$
        +String THEO_SO_LUONG$
        +String SO_TIEN_CO_DINH$
        -int id
        -String tenKhoanThu
        -String loai
        -String cachTinh
        -String doiTuong
        -BigDecimal donGia
        -String kyThu
        -LocalDate ngayBatDau
        -LocalDate hanNop
        -String trangThai
        -int nguoiTaoId
        +laBatBuoc() boolean
    }

    class PhaiThu {
        +String CHUA_NOP$
        +String NOP_MOT_PHAN$
        +String DA_NOP_DU$
        -int id
        -int khoanThuId
        -int hoKhauId
        -BigDecimal soTienPhaiNop
        -BigDecimal soTienDaNop
        -String trangThai
        +getConNo() BigDecimal
        +quaHan() boolean
        +tinhTrangThai(BigDecimal daNop, BigDecimal phaiNop)$ String
    }

    class PhieuThu {
        +String TIEN_MAT$
        +String CHUYEN_KHOAN$
        -int id
        -String maPhieu
        -Integer phaiThuId
        -int khoanThuId
        -int hoKhauId
        -BigDecimal soTien
        -LocalDate ngayNop
        -String hinhThuc
        -int nguoiThuId
        -String ghiChu
        -boolean daHuy
        -String lyDoHuy
    }

    class ThongKeRow {
        -String tenKhoanThu
        -String loai
        -String kyThu
        -int soHo
        -int soHoDaNop
        -BigDecimal phaiThu
        -BigDecimal daThu
        +getConNo() BigDecimal
        +getTyLe() BigDecimal
        +laTuNguyen() boolean
    }

    class PhuongTien {
        <<v2.0>>
        +String XE_MAY$
        +String O_TO$
        -int id
        -int hoKhauId
        -String bienSo
        -String loaiXe
        -LocalDate ngayDangKy
        -LocalDate ngayNgung
        +dangGui() boolean
        +tenLoaiXe(String)$ String
    }

    class HoaDonDichVu {
        <<v2.0>>
        +String DIEN$
        +String NUOC$
        +String INTERNET$
        -int id
        -int hoKhauId
        -String loai
        -String ky
        -BigDecimal soTien
        -LocalDate ngayThongBao
        +tenLoai(String)$ String
    }

    CanHo "1" <-- "0..*" HoKhau : canHoId
    HoKhau "0..1" <-- "0..*" NhanKhau : hoKhauId
    HoKhau --> "0..1" NhanKhau : chuHoId
    NhanKhau "1" <-- "0..*" BienDongNhanKhau
    HoKhau "1" <-- "0..*" TamTru
    NhanKhau "1" <-- "0..*" TamVang
    TaiKhoan "1" <-- "0..*" KhoanThu : nguoiTaoId
    KhoanThu "1" <-- "0..*" PhaiThu
    HoKhau "1" <-- "0..*" PhaiThu
    PhaiThu "0..1" <-- "0..*" PhieuThu : phaiThuId
    KhoanThu "1" <-- "0..*" PhieuThu
    HoKhau "1" <-- "0..*" PhieuThu
    TaiKhoan "1" <-- "0..*" PhieuThu : nguoiThuId
    HoKhau "1" <-- "0..*" PhuongTien
    HoKhau "1" <-- "0..*" HoaDonDichVu
```

Ghi chú:

- Các model là POJO thuần, liên kết với nhau bằng **id** (khoá ngoại) chứ không giữ
  tham chiếu đối tượng. Mũi tên trong sơ đồ biểu diễn liên kết logic theo khoá ngoại.
- Một số model có thêm thuộc tính "hiển thị" lấy từ JOIN (ví dụ `HoKhau.soCanHo`,
  `PhaiThu.tenKhoanThu`, `PhieuThu.tenNguoiThu`) để bảng Swing không phải truy vấn lại.
- `ThongKeRow` không ánh xạ bảng nào, là kết quả tổng hợp của `ThongKeDAO.theoKhoanThu`.
- `TaiKhoan.hoatDong` ánh xạ cột `tai_khoan.trang_thai` (TINYINT 0/1).

---

## 3. Tầng DAO, config và util

```mermaid
classDiagram
    direction LR

    class DatabaseConnection {
        <<final>>
        -String TEN_FILE$
        -String url$
        -String user$
        -String password$
        -napCauHinh()$
        +getConnection()$ Connection
        +giaoDich(ViecGiaoDich)$
        +kiemTraKetNoi()$
        +getUrl()$ String
    }

    class ViecGiaoDich {
        <<interface>>
        +chay(Connection c)
    }
    DatabaseConnection *-- ViecGiaoDich

    class DaoUtil {
        <<final>>
        ~toLocalDate(Date)$ LocalDate
        ~toSqlDate(LocalDate)$ Date
        ~setNgay(PreparedStatement, int, LocalDate)$
        ~setInt(PreparedStatement, int, Integer)$
        ~getInteger(ResultSet, String)$ Integer
    }

    class TaiKhoanDAO {
        +findByTenDangNhap(String) TaiKhoan
        +findById(int) TaiKhoan
        +findAll() List~TaiKhoan~
        +insert(TaiKhoan) int
        +update(TaiKhoan)
        +updateMatKhau(int, String)
        +demTruongBanHoatDong() int
    }

    class CanHoDAO {
        +findAll() List~CanHo~
        +findTrong() List~CanHo~
        +findById(int) CanHo
        +insert(CanHo) int
        +update(CanHo)
        +trungSoCanHo(String) boolean
        ~capNhatTrangThai(Connection, int, String)$
    }

    class HoKhauDAO {
        +findAll() List~HoKhau~
        +findDangO() List~HoKhau~
        +findDangO(Connection c, String loaiXe) List~HoKhau~
        +findById(int) HoKhau
        +timKiem(String) List~HoKhau~
        +insert(HoKhau) int
        +update(HoKhau)
        +delete(int)
        +laChuHoNoiKhac(int nhanKhauId, int boQuaHoId) boolean
        +coGiaoDich(int) boolean
        +trungMaHoKhau(String, int) boolean
    }

    class NhanKhauDAO {
        +findAll() List~NhanKhau~
        +findByHoKhau(int) List~NhanKhau~
        +findById(int) NhanKhau
        +timKiem(String) List~NhanKhau~
        +insert(NhanKhau) int
        +update(NhanKhau)
        +delete(int)
        +capNhatTrangThai(int, String)
        +capNhatTrangThai(Connection c, int, String)
        +capNhatTrangThaiNeu(Connection c, int, String tu, String sang)
        +capNhatHoKhau(Connection c, int, int hoKhauId)
        +dangLaChuHo(int) boolean
        +trungCccd(String, int) boolean
    }

    class BienDongDAO {
        +findAll() List~BienDongNhanKhau~
        +findByNhanKhau(int) List~BienDongNhanKhau~
        +insert(BienDongNhanKhau) int
        +insert(Connection c, BienDongNhanKhau) int
        +delete(int)
    }

    class TamTruTamVangDAO {
        +findAllTamTru() List~TamTru~
        +insertTamTru(TamTru) int
        +deleteTamTru(int)
        +findAllTamVang() List~TamVang~
        +insertTamVang(TamVang) int
        +insertTamVang(Connection c, TamVang) int
        +deleteTamVang(int)
        +deleteTamVang(Connection c, int)
        +findNhanKhauIdCuaTamVang(Connection c, int) Integer
    }

    class KhoanThuDAO {
        +findAll() List~KhoanThu~
        +findByKy(String) List~KhoanThu~
        +findById(int) KhoanThu
        +layDanhSachKy() List~String~
        +insert(Connection c, KhoanThu) int
        +update(KhoanThu)
        +update(Connection c, KhoanThu)
        +layTrangThai(Connection c, int) String
        +capNhatTrangThai(int, String)
        +delete(int)
        +demPhieuThu(int) int
        +trungTenTrongKy(Connection c, String, String, int) boolean
    }

    class PhaiThuDAO {
        +phatSinhHangLoat(Connection c, int, List~HoKhau~, Function) int
        +findByIdForUpdate(Connection c, int) PhaiThu
        +findConNoTheoHo(int) List~PhaiThu~
        +findTatCaTheoHo(int) List~PhaiThu~
        +findHoChuaNop(int) List~PhaiThu~
        +capNhatDaNop(Connection c, int, BigDecimal, BigDecimal)
        +xoaTheoKhoanThu(Connection c, int)
        +demTheoKhoanThu(int) int
    }

    class PhieuThuDAO {
        -String KHOA_SINH_MA$
        +khoaSinhMa(Connection c)
        +moKhoaSinhMa(Connection c)
        +insert(Connection c, PhieuThu) int
        +sinhMaPhieu(Connection c, LocalDate) String
        +findById(int) PhieuThu
        +findByIdForUpdate(Connection c, int) PhieuThu
        +findByHoKhau(int) List~PhieuThu~
        +findTheoKhoang(LocalDate, LocalDate) List~PhieuThu~
        +danhDauHuy(Connection c, int, String lyDo, int nguoiHuyId)
    }

    class ThongKeDAO {
        +tongQuan(String kyThu) TongQuan
        +theoKhoanThu(String kyThu) List~ThongKeRow~
        +theoThang(LocalDate, LocalDate) Map
        +thongKeDongGop(String kyThu) List~DongGop~
        +demHoDangO() int
    }

    class TongQuan {
        <<record>>
        BigDecimal tongPhaiThu
        BigDecimal tongDaThu
        BigDecimal tongConNo
        BigDecimal tyLe
    }

    class DongGop {
        <<record>>
        String tenKhoanThu
        int soHoDongGop
        BigDecimal tongThu
        BigDecimal mucTrungBinh
    }

    class PhuongTienDAO {
        <<v2.0>>
        +findAll() List~PhuongTien~
        +timKiem(String) List~PhuongTien~
        +findByHoKhau(int) List~PhuongTien~
        +insert(PhuongTien) int
        +update(PhuongTien)
        +delete(int)
        +trungBienSo(String, int) boolean
    }

    class HoaDonDichVuDAO {
        <<v2.0>>
        +findAll() List~HoaDonDichVu~
        +findByKy(String) List~HoaDonDichVu~
        +findDanhSachKy() List~String~
        +tongTheoLoai(String ky) Map
        +insert(HoaDonDichVu) int
        +update(HoaDonDichVu)
        +delete(int)
        +trung(int hoKhauId, String loai, String ky, int boQuaId) boolean
    }

    ThongKeDAO *-- TongQuan
    ThongKeDAO *-- DongGop

    TaiKhoanDAO ..> DatabaseConnection
    CanHoDAO ..> DatabaseConnection
    HoKhauDAO ..> DatabaseConnection
    NhanKhauDAO ..> DatabaseConnection
    BienDongDAO ..> DatabaseConnection
    TamTruTamVangDAO ..> DatabaseConnection
    KhoanThuDAO ..> DatabaseConnection
    PhaiThuDAO ..> DatabaseConnection
    PhieuThuDAO ..> DatabaseConnection
    ThongKeDAO ..> DatabaseConnection
    PhuongTienDAO ..> DatabaseConnection
    HoaDonDichVuDAO ..> DatabaseConnection
    HoKhauDAO ..> CanHoDAO : capNhatTrangThai trong insert
    HoKhauDAO ..> DaoUtil
    PhieuThuDAO ..> DaoUtil
```

### Lớp tiện ích (`util`)

```mermaid
classDiagram
    direction LR

    class Session {
        <<final>>
        -TaiKhoan hienTai$
        +dangNhap(TaiKhoan)$
        +dangXuat()$
        +getTaiKhoan()$ TaiKhoan
        +daDangNhap()$ boolean
        +laTruongBan()$ boolean
        +getIdNguoiDung()$ int
    }

    class PasswordUtil {
        <<final>>
        +hash(String)$ String
        +check(String, String)$ boolean
        -pbkdf2(char[], byte[], int)$ byte[]
        -soSanhAnToan(byte[], byte[])$ boolean
        +main(String[])$
    }

    class CurrencyUtil {
        <<final>>
        +tien(BigDecimal)$ String
        +so(BigDecimal)$ String
        +docTien(String)$ BigDecimal
        +ngay(LocalDate)$ String
        +docNgay(String)$ LocalDate
    }

    class DocSoUtil {
        <<final>>
        +docTien(BigDecimal)$ String
        +docTien(long)$ String
        +docBaSo(int)$ String
    }

    class CsvExporter {
        <<final>>
        +xuat(File, List tieuDe, List dsDong)$
        -ghiDong(Writer, String[])$
        -boc(String)$ String
    }

    class TaiKhoan
    Session --> "0..1" TaiKhoan : hienTai
```

---

## 4. Tầng service

```mermaid
classDiagram
    direction LR

    class AuthService {
        -TaiKhoanDAO dao
        +dangNhap(String, String) TaiKhoan
        +dangKy(TaiKhoan, String matKhau, String xacNhan)
        +doiMatKhau(String cu, String moi, String xacNhan)
        +capNhat(TaiKhoan)
        +datLaiMatKhau(int, String)
        +layDanhSach() List~TaiKhoan~
        -kiemTraThongTin(TaiKhoan)
        -kiemTraMatKhau(String, String)
    }

    class HoKhauService {
        -HoKhauDAO hoKhauDAO
        -NhanKhauDAO nhanKhauDAO
        -BienDongDAO bienDongDAO
        -CanHoDAO canHoDAO
        -TamTruTamVangDAO tamDAO
        +layDanhSachHo() List~HoKhau~
        +layHoDangO() List~HoKhau~
        +timHo(String) List~HoKhau~
        +themHo(HoKhau)
        +capNhatHo(HoKhau)
        +xoaHo(int)
        +layNhanKhauCuaHo(int) List~NhanKhau~
        +timNhanKhau(String) List~NhanKhau~
        +themNhanKhau(NhanKhau)
        +capNhatNhanKhau(NhanKhau)
        +xoaNhanKhau(int)
        +ghiNhanBienDong(BienDongNhanKhau)
        +layDanhSachBienDong() List~BienDongNhanKhau~
        +layDanhSachTamTru() List~TamTru~
        +themTamTru(TamTru)
        +xoaTamTru(int)
        +layDanhSachTamVang() List~TamVang~
        +themTamVang(TamVang)
        +xoaTamVang(int)
        -kiemTraChuHo(HoKhau)
        +layDanhSachCanHo() List~CanHo~
        +layCanHoTrong() List~CanHo~
        +themCanHo(CanHo)
    }

    class KhoanThuService {
        -KhoanThuDAO khoanThuDAO
        -PhaiThuDAO phaiThuDAO
        -HoKhauDAO hoKhauDAO
        +taoKhoanThu(KhoanThu) KetQuaTao
        +tinhSoTien(KhoanThu, HoKhau)$ BigDecimal
        +capNhat(KhoanThu)
        +dongKhoanThu(int)
        +moLaiKhoanThu(int)
        +xoa(int)
        +layDanhSach() List~KhoanThu~
        +layTheoKy(String) List~KhoanThu~
        +layDanhSachKy() List~String~
        +demHoPhatSinh(int) int
        +kiemTraHopLe(KhoanThu)$
        +kyThuHienTai()$ String
        -hoCanPhatSinh(Connection c, KhoanThu) List~HoKhau~
        -kiemTraDuLieuHo(KhoanThu, List~HoKhau~)
    }

    class KetQuaTao {
        <<record>>
        int khoanThuId
        int soHoPhatSinh
        BigDecimal tongDuKien
    }

    class ThuPhiService {
        -PhaiThuDAO phaiThuDAO
        -PhieuThuDAO phieuThuDAO
        -KhoanThuDAO khoanThuDAO
        +ghiNhanNop(int phaiThuId, BigDecimal, LocalDate, String hinhThuc, String ghiChu) String
        +ghiNhanDongGop(int khoanThuId, int hoKhauId, BigDecimal, LocalDate, String, String) String
        +huyPhieu(int phieuThuId, String lyDo)
        +layCongNoConLai(int) List~PhaiThu~
        +layToanBoCongNo(int) List~PhaiThu~
        +layLichSuNop(int) List~PhieuThu~
        +laySoQuy(LocalDate, LocalDate) List~PhieuThu~
        +layPhieu(int) PhieuThu
        -kiemTraDangThu(Connection c, int khoanThuId)
        -kiemTraSoTien(BigDecimal)
        -kiemTraNgayNop(LocalDate)
    }

    class ThongKeService {
        -ThongKeDAO thongKeDAO
        -PhaiThuDAO phaiThuDAO
        +tongQuan(String) TongQuan
        +chiTietTheoKhoanThu(String) List~ThongKeRow~
        +hoChuaNop(int) List~PhaiThu~
        +soThuTheoThang(LocalDate, LocalDate) Map
        +thongKeDongGop(String) List~DongGop~
        +tyLeThamGia(int) String
        +xuatThongKe(File, String, List~ThongKeRow~)
        +xuatHoChuaNop(File, List~PhaiThu~)
    }

    class DichVuService {
        <<v2.0>>
        -PhuongTienDAO phuongTienDAO
        -HoaDonDichVuDAO hoaDonDAO
        +layDanhSachPhuongTien() List~PhuongTien~
        +timPhuongTien(String) List~PhuongTien~
        +themPhuongTien(PhuongTien)
        +capNhatPhuongTien(PhuongTien)
        +ngungGuiXe(PhuongTien, LocalDate)
        +xoaPhuongTien(int)
        +kiemTraPhuongTien(PhuongTien, LocalDate)$
        +chuanHoaBienSo(String)$ String
        +hopLeBienSo(String)$ boolean
        +layHoaDon(String ky) List~HoaDonDichVu~
        +layDanhSachKyHoaDon() List~String~
        +tongHoaDonTheoLoai(String ky) Map
        +themHoaDon(HoaDonDichVu)
        +capNhatHoaDon(HoaDonDichVu)
        +xoaHoaDon(int)
        +kiemTraHoaDon(HoaDonDichVu, LocalDate)$
        +hopLeKy(String)$ boolean
    }

    KhoanThuService *-- KetQuaTao

    AuthService --> TaiKhoanDAO
    AuthService ..> PasswordUtil
    AuthService ..> Session
    HoKhauService --> HoKhauDAO
    HoKhauService --> NhanKhauDAO
    HoKhauService --> BienDongDAO
    HoKhauService --> CanHoDAO
    HoKhauService --> TamTruTamVangDAO
    HoKhauService ..> DatabaseConnection : giaoDich
    KhoanThuService --> KhoanThuDAO
    KhoanThuService --> PhaiThuDAO
    KhoanThuService --> HoKhauDAO
    KhoanThuService ..> DatabaseConnection : mở transaction
    ThuPhiService --> PhaiThuDAO
    ThuPhiService --> PhieuThuDAO
    ThuPhiService --> KhoanThuDAO
    ThuPhiService ..> DatabaseConnection : mở transaction
    ThuPhiService ..> Session : getIdNguoiDung
    ThuPhiService ..> CurrencyUtil
    ThongKeService --> ThongKeDAO
    ThongKeService --> PhaiThuDAO
    ThongKeService ..> CsvExporter
    ThongKeService ..> CurrencyUtil
    DichVuService --> PhuongTienDAO
    DichVuService --> HoaDonDichVuDAO
```

Các thao tác ghi nhiều bảng đều chạy trong một transaction:

- Tự mở `Connection`: `KhoanThuService.taoKhoanThu`, `capNhat` (xoá và phát sinh lại
  `phai_thu`), `ThuPhiService.ghiNhanNop`, `ghiNhanDongGop`, `huyPhieu`.
- Qua `DatabaseConnection.giaoDich(c -> ...)`: `HoKhauService.ghiNhanBienDong`,
  `themTamVang`, `xoaTamVang`.
- Trong DAO: `HoKhauDAO.insert`, `update`, `delete` (cập nhật luôn trạng thái căn hộ
  qua `CanHoDAO.capNhatTrangThai`).

Các thao tác ghi một bảng dùng auto-commit, mỗi phương thức DAO tự mở/đóng kết nối.
Các phương thức DAO nhận tham số `Connection c` là để tham gia transaction của người gọi.

---

## 5. Tầng view

### 5.1. Khung chính, panel và service

```mermaid
classDiagram
    direction LR

    class JFrame
    class JPanel
    class JDialog

    class LoginFrame {
        -JTextField txtTenDangNhap
        -JPasswordField txtMatKhau
        -AuthService authService
        -kiemTraKetNoiNen()
        -dangNhap()
    }

    class MainFrame {
        -HoKhauPanel panelHoKhau
        -NhanKhauPanel panelNhanKhau
        -KhoanThuPanel panelKhoanThu
        -ThuPhiPanel panelThuPhi
        -ThongKePanel panelThongKe
        -TaiKhoanPanel panelTaiKhoan
        -TamTruTamVangPanel panelTamTruTamVang
        -PhuongTienPanel panelPhuongTien
        -HoaDonDichVuPanel panelHoaDon
        -JTabbedPane tab
        -napLaiTabDangXem()
        -dangXuat()
    }

    class HoKhauPanel {
        +napDanhSach()
        -timKiem()
        -themHo()
        -suaHo()
        -xoaHo()
        -themCanHo()
    }
    class NhanKhauPanel {
        +napDanhSach()
        -themNhanKhau()
        -suaNhanKhau()
        -xoaNhanKhau()
        -ghiNhanBienDong()
    }
    class KhoanThuPanel {
        +napDanhSach()
        -taoKhoanThu()
        -suaKhoanThu()
        -xoaKhoanThu()
        -doiTrangThai()
    }
    class ThuPhiPanel {
        +napDanhSachHo()
        -napCongNo()
        -napLichSu()
        -ghiNhanNop()
        -ghiNhanDongGop()
        -inBienLai()
        -huyPhieu()
    }
    class ThongKePanel {
        +napDanhSachKy()
        -napThongKe()
        -veBieuDo(String, List)
        -xemHoChuaNop()
        -xuatHoChuaNop(List)
        -xuatBaoCao()
    }
    class TaiKhoanPanel {
        +napDanhSach()
        -themTaiKhoan()
        -suaTaiKhoan()
        -datLaiMatKhau()
    }
    class TamTruTamVangPanel {
        <<v2.0>>
        +napDanhSach()
        -themTamTru()
        -xoaTamTru()
        -themTamVang()
        -xoaTamVang()
    }
    class PhuongTienPanel {
        <<v2.0>>
        +napDanhSach()
        -them()
        -sua()
        -ngungGui()
        -xoa()
    }
    class HoaDonDichVuPanel {
        <<v2.0>>
        +napDanhSach()
        -napHoaDon()
        -them()
        -sua()
        -xoa()
    }

    JFrame <|-- LoginFrame
    JFrame <|-- MainFrame
    JPanel <|-- HoKhauPanel
    JPanel <|-- NhanKhauPanel
    JPanel <|-- KhoanThuPanel
    JPanel <|-- ThuPhiPanel
    JPanel <|-- ThongKePanel
    JPanel <|-- TaiKhoanPanel
    JPanel <|-- TamTruTamVangPanel
    JPanel <|-- PhuongTienPanel
    JPanel <|-- HoaDonDichVuPanel

    MainFrame *-- HoKhauPanel
    MainFrame *-- NhanKhauPanel
    MainFrame *-- KhoanThuPanel
    MainFrame *-- ThuPhiPanel
    MainFrame *-- ThongKePanel
    MainFrame *-- TaiKhoanPanel
    MainFrame *-- TamTruTamVangPanel
    MainFrame *-- PhuongTienPanel
    MainFrame *-- HoaDonDichVuPanel

    LoginFrame --> AuthService
    HoKhauPanel --> HoKhauService
    HoKhauPanel --> ThuPhiService
    NhanKhauPanel --> HoKhauService
    KhoanThuPanel --> KhoanThuService
    ThuPhiPanel --> HoKhauService
    ThuPhiPanel --> ThuPhiService
    ThuPhiPanel --> KhoanThuService
    ThongKePanel --> ThongKeService
    ThongKePanel --> KhoanThuService
    TaiKhoanPanel --> AuthService
    TamTruTamVangPanel --> HoKhauService
    PhuongTienPanel --> DichVuService
    PhuongTienPanel --> HoKhauService
    HoaDonDichVuPanel --> DichVuService
    HoaDonDichVuPanel --> HoKhauService
```

> `MainFrame` có 9 tab: Hộ khẩu, Nhân khẩu, Khoản thu, Thu phí, Thống kê, Tài khoản,
> Tạm trú / Tạm vắng, Phương tiện, Điện nước. `PhuongTienPanel` và `HoaDonDichVuPanel`
> gọi `HoKhauService.layHoDangO` / `layDanhSachHo` để đổ danh sách hộ vào combobox của dialog.

### 5.2. Panel, dialog và table model

```mermaid
classDiagram
    direction LR

    class AbstractTableModel
    class BangModel~T~ {
        <<abstract>>
        -List~T~ duLieu
        -String[] tenCot
        +setDuLieu(List~T~)
        +getDuLieu() List~T~
        +getAt(int) T
        +getRowCount() int
        +getColumnCount() int
        +getValueAt(int, int) Object
    }
    AbstractTableModel <|-- BangModel

    BangModel <|-- HoKhauTableModel
    BangModel <|-- NhanKhauTableModel
    BangModel <|-- BienDongTableModel
    BangModel <|-- KhoanThuTableModel
    BangModel <|-- CongNoTableModel
    BangModel <|-- PhieuThuTableModel
    BangModel <|-- ThongKeTableModel
    BangModel <|-- TaiKhoanTableModel
    BangModel <|-- TamTruTableModel
    BangModel <|-- TamVangTableModel
    BangModel <|-- PhuongTienTableModel
    BangModel <|-- HoaDonTableModel

    HoKhauPanel *-- HoKhauTableModel
    HoKhauPanel ..> HoKhauDialog
    HoKhauPanel ..> CanHoDialog
    NhanKhauPanel *-- NhanKhauTableModel
    NhanKhauPanel *-- BienDongTableModel
    NhanKhauPanel ..> NhanKhauDialog
    NhanKhauPanel ..> BienDongDialog
    KhoanThuPanel *-- KhoanThuTableModel
    KhoanThuPanel ..> KhoanThuDialog
    ThuPhiPanel *-- CongNoTableModel
    ThuPhiPanel *-- PhieuThuTableModel
    ThuPhiPanel ..> ThuTienDialog
    ThuPhiPanel ..> DongGopDialog
    ThuPhiPanel ..> BienLaiDialog
    ThongKePanel *-- ThongKeTableModel
    ThongKePanel *-- BieuDoCot
    TaiKhoanPanel *-- TaiKhoanTableModel
    TaiKhoanPanel ..> TaiKhoanDialog
    TaiKhoanPanel ..> DoiMatKhauDialog
    TamTruTamVangPanel *-- TamTruTableModel
    TamTruTamVangPanel *-- TamVangTableModel
    TamTruTamVangPanel ..> TamTruDialog
    TamTruTamVangPanel ..> TamVangDialog
    PhuongTienPanel *-- PhuongTienTableModel
    PhuongTienPanel ..> PhuongTienDialog
    HoaDonDichVuPanel *-- HoaDonTableModel
    HoaDonDichVuPanel ..> HoaDonDialog

    class UiUtil {
        <<final>>
        +chayNen(Component, ViecNen, Consumer)$
        +chayNen(Component, ViecNen, Consumer, Consumer)$
        +dongDangChon(JTable)$ int
        +hienLoi(Component, Exception)$
        +xacNhan(Component, String)$ boolean
    }
    class Form {
        +them(String, JComponent)
        +themCaDong(JComponent)
        +thanhNut(JButton...)$ JPanel
    }
```

Ghi chú:

- Mọi dialog kế thừa `JDialog`, modal; panel đọc kết quả qua `daLuu()` / `daXacNhan()`
  và getter (`getKhoanThu()`, `getSoTien()`, …) rồi mới gọi service.
- `UiUtil.chayNen` bọc `SwingWorker`: truy vấn CSDL chạy ở luồng nền, kết quả trả về EDT.
- `UiUtil.dongDangChon` gọi `convertRowIndexToModel` để chọn đúng dòng sau khi sắp xếp.
