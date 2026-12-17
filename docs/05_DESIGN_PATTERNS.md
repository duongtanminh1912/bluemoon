# Mẫu thiết kế áp dụng trong BlueMoon

Tài liệu này liệt kê những mẫu thiết kế **thực sự có trong mã nguồn**, kèm vị trí để giảng viên hoặc người đọc mở ra kiểm tra. Mẫu nào chỉ là biến thể của mẫu gốc thì có ghi chú rõ.

| # | Mẫu | Loại | Vị trí chính | Mức độ |
|---|---|---|---|---|
| 1 | Kiến trúc phân lớp (Layered) + MVC | Kiến trúc | `view` → `service` → `dao` → MySQL | Đầy đủ |
| 2 | DAO (Data Access Object) | Kiến trúc / truy cập dữ liệu | `dao/*DAO.java` (12 lớp) | Đầy đủ |
| 3 | Template Method | Hành vi | `view/table/BangModel` + 12 lớp con | Đầy đủ |
| 4 | Observer | Hành vi | `TableModel` ↔ `JTable`, các `ActionListener`, `ChangeListener` | Dùng qua Swing |
| 5 | Command | Hành vi | `UiUtil.ViecNen` + `UiUtil.chayNen` (SwingWorker) | Đầy đủ |
| 6 | Singleton (dạng lớp tĩnh) | Khởi tạo | `util/Session`, `config/DatabaseConnection` | Biến thể |
| 7 | Simple Factory | Khởi tạo | `UiUtil.nut`, `nutChinh`, `thanhCongCu`, `oSoLieu` | Biến thể |
| 8 | Strategy (dạng bảng chọn) | Hành vi | `KhoanThuService.tinhSoTien` theo `cach_tinh` | Biến thể |
| 9 | Unit of Work / Transaction Script | Doanh nghiệp | `KhoanThuService.taoKhoanThu`, `ThuPhiService.ghiNhanNop`, `huyPhieu` | Đầy đủ |

---

## 1. Kiến trúc phân lớp và MVC

```
view (Swing: Panel, Dialog, TableModel)
   │  gọi
service (nghiệp vụ, kiểm tra hợp lệ, transaction)
   │  gọi
dao (toàn bộ câu SQL, JDBC)
   │
MySQL
```

- **Quy tắc:** không một câu SQL nào nằm ngoài package `dao`. View không gọi DAO trực tiếp mà luôn đi qua service.
- **MVC trong Swing:**
  - *Model* là các lớp trong `model/` và `view/table/*TableModel`.
  - *View* là `JTable`, `JDialog`.
  - *Controller* là các phương thức xử lý sự kiện trong `view/panel/*Panel` (ví dụ `PhuongTienPanel.them()`): đọc dữ liệu từ dialog, gọi service, rồi nạp lại model.
- **Lợi ích:** đổi MySQL sang CSDL khác chỉ phải sửa `dao`. Nghiệp vụ trong `service` kiểm thử được mà không cần giao diện (xem `KiemThuNghiepVu`, `KiemThuTichHop`).

## 2. DAO

Mỗi bảng (hoặc nhóm bảng nhỏ) có một lớp DAO đóng gói CRUD và truy vấn. Ví dụ `PhuongTienDAO` có `findAll`, `timKiem`, `insert`, `update`, `delete` và `trungBienSo`.

- Mọi câu lệnh đều dùng `PreparedStatement`, nên chống được SQL injection.
- Các DAO tham gia transaction (như `HoKhauDAO.findDangO(Connection, String)` và `PhaiThuDAO`) nhận `Connection` từ service. Nhờ vậy, nhiều thao tác nằm chung một transaction và `rollback` có tác dụng.
- `DaoUtil` gom các hàm đổi kiểu `LocalDate` ↔ `java.sql.Date` và xử lý giá trị NULL.

## 3. Template Method — `BangModel<T>`

`BangModel` là lớp trừu tượng kế thừa `AbstractTableModel`. Nó cài sẵn phần khung: `getRowCount`, `getColumnCount`, `getColumnName`, `getValueAt`, `isCellEditable`, `setDuLieu`, `getAt`. Riêng **bước** lấy giá trị một ô được để lại thành phương thức trừu tượng:

```java
public Object getValueAt(int dong, int cot) {         // khuôn mẫu cố định
    T doiTuong = getAt(dong);
    return doiTuong == null ? "" : layGiaTri(doiTuong, cot);
}
protected abstract Object layGiaTri(T doiTuong, int cot);  // bước lớp con định nghĩa
```

Mười hai lớp con chỉ cần khai báo tên cột và `layGiaTri`, trong đó có `HoKhauTableModel`, `PhuongTienTableModel`, `HoaDonTableModel`, `TamTruTableModel`…

## 4. Observer

- `BangModel.setDuLieu()` gọi `fireTableDataChanged()`. `JTable` đã đăng ký làm *observer* của model nên tự vẽ lại, model không cần biết có bảng nào đang hiển thị nó.
- `MainFrame` đăng ký `ChangeListener` trên `JTabbedPane`: mỗi lần đổi tab thì nạp lại dữ liệu của tab đó (`napLaiTabDangXem`).
- `HoKhauPanel` đăng ký `ListSelectionListener` (`khiChonHo`) để hiện chi tiết công nợ của hộ đang chọn.

*Ghi chú:* hệ thống không tự cài cơ chế publish/subscribe riêng giữa các service. Thao tác nghiệp vụ được gọi đồng bộ trong cùng transaction để đảm bảo tính nguyên tử.

## 5. Command — `ViecNen` và `chayNen`

```java
@FunctionalInterface
public interface ViecNen<T> { T chay() throws Exception; }

UiUtil.chayNen(this, () -> service.timPhuongTien(tuKhoa), ds -> model.setDuLieu(ds));
```

Mỗi thao tác cần truy vấn CSDL được đóng gói thành một đối tượng lệnh (`ViecNen`). Lệnh này được chuyển cho `chayNen` để chạy trên luồng nền bằng `SwingWorker`, sau đó kết quả được trả về luồng giao diện. Lớp gọi không cần biết lệnh chạy ở đâu hay xử lý lỗi thế nào. Lỗi nhập liệu và lỗi hệ thống được phân loại tập trung trong `UiUtil.hienLoi`.

## 6. Singleton (dạng lớp tĩnh)

- `Session` giữ duy nhất một tài khoản đang đăng nhập cho toàn ứng dụng (`dangNhap`, `getTaiKhoan`, `laTruongBan`).
- `DatabaseConnection` nạp cấu hình **một lần** trong khối `static {}`, có constructor `private` và cung cấp điểm truy cập toàn cục `getConnection()`.

*Biến thể:* cả hai đều không có `getInstance()` mà dùng thành viên `static` (còn gọi là *Monostate* hoặc *static utility*). Như vậy là đủ cho ứng dụng desktop một người dùng. Nếu cần nhiều kết nối đồng thời, có thể thay `getConnection()` bằng connection pool (HikariCP) mà không phải sửa nơi gọi (xem README mục 7).

## 7. Simple Factory — `UiUtil`

`UiUtil.nut()`, `nutChinh()`, `thanhCongCu()`, `dongTomTat()` và `oSoLieu()` tạo ra các thành phần giao diện đã được cấu hình thống nhất về màu, viền và font. Panel chỉ việc "xin" một nút chính, không tự cấu hình. Nhờ đó cả 9 tab có giao diện đồng nhất.

## 8. Strategy (dạng bảng chọn) — tính số tiền phải nộp

Cột `cach_tinh` của khoản thu chọn công thức tính tiền:

| `cach_tinh` | Công thức |
|---|---|
| `THEO_DIEN_TICH` | diện tích × đơn giá (làm tròn lên đồng) |
| `THEO_SO_LUONG` | số xe đang gửi (`phuong_tien.ngay_ngung IS NULL`) × đơn giá |
| `SO_TIEN_CO_DINH` | đơn giá |

*Biến thể:* các chiến lược được cài bằng `switch` trong `KhoanThuService.tinhSoTien`, chưa tách thành interface. Muốn thành Strategy đầy đủ thì tách `interface CachTinhPhi { BigDecimal tinh(HoKhau, KhoanThu); }` và ba lớp cài đặt. Nhóm chọn giữ `switch` vì chỉ có ba công thức ổn định, và mỗi công thức chỉ dài một dòng.

## 9. Unit of Work / Transaction

- `KhoanThuService.taoKhoanThu`: chèn khoản thu và sinh hàng loạt dòng `phai_thu` bằng `executeBatch` trong **một** transaction. Lỗi giữa chừng thì `rollback` toàn bộ.
- `ThuPhiService.ghiNhanNop`: `SELECT … FOR UPDATE` khóa dòng `phai_thu`, chèn `phieu_thu` và cập nhật số đã nộp cùng trạng thái trong một transaction. Nhờ vậy, hai máy thu tiền cùng lúc không ghi đè lên nhau.
- `ThuPhiService.huyPhieu`: đánh dấu `da_huy = 1` và trừ lại số đã nộp, không xóa cứng, để giữ vết kiểm toán. Phiếu được đọc bằng `FOR UPDATE` trong transaction và ghi kèm lý do, người huỷ, ngày huỷ, nên hai máy huỷ cùng một phiếu thì chỉ một lần có tác dụng.
- Sinh mã phiếu `PTyyyyMM-nnnn`: `PhieuThuDAO.khoaSinhMa` lấy khoá tên `GET_LOCK('bluemoon.sinh_ma_phieu')` trước khi đọc số lớn nhất trong tháng, và nhả khoá trong `finally`. Không có khoá này thì hai máy thu cho hai hộ khác nhau có thể sinh trùng mã.
- Helper chung `DatabaseConnection.giaoDich(ViecGiaoDich)`: mở kết nối, tắt auto-commit, chạy công việc, `commit` hoặc `rollback`. Các thao tác nhiều bước dùng helper này:
  - `KhoanThuService.capNhat` (sửa khoản thu và sinh lại `phai_thu`);
  - `HoKhauService.ghiNhanBienDong` (ghi biến động, đổi trạng thái và hộ khẩu của nhân khẩu);
  - `HoKhauService.themTamVang` / `xoaTamVang` (ghi tạm vắng và đổi trạng thái nhân khẩu);
  - `HoKhauDAO.update` / `delete` (đổi hộ khẩu và trạng thái căn hộ cùng lúc).
