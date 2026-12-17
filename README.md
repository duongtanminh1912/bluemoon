# BlueMoon — Phần mềm quản lý thu phí chung cư

Ứng dụng desktop Java Swing + MySQL, làm theo đề bài quản lý thu phí chung cư
BlueMoon. Kiến trúc ba lớp: `view` → `service` → `dao` → MySQL.

Toàn bộ mã nguồn chỉ phụ thuộc **một thư viện ngoài duy nhất** là driver JDBC
của MySQL. Băm mật khẩu, xuất báo cáo và vẽ biểu đồ đều dùng thư viện chuẩn
của Java, nên project chạy được ngay cả khi máy không tải được thư viện ngoài.

---

## 1. Chạy lần đầu

### Bước 1 — Tạo cơ sở dữ liệu

```bash
mysql -u root -p < database/01_schema.sql
mysql -u root -p < database/02_du_lieu_mau.sql
```

> **Cảnh báo:** `01_schema.sql` bắt đầu bằng `DROP DATABASE IF EXISTS bluemoon`.
> Nếu bạn đã có dữ liệu thật trong CSDL tên `bluemoon`, hãy sao lưu trước.

File `02_du_lieu_mau.sql` tạo sẵn 9 hộ gia đình, 15 nhân khẩu, 4 khoản thu,
19 phiếu thu, 7 phương tiện, 16 hóa đơn điện nước, 2 đăng ký tạm trú và 1 đăng ký
tạm vắng — đủ để mọi màn hình có dữ liệu ngay khi mở, kể cả màn hình thống kê.

### Bước 2 — Sửa thông số kết nối

Mở `src/main/resources/db.properties` và điền mật khẩu MySQL của bạn:

```properties
db.url=jdbc:mysql://localhost:3306/bluemoon?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Ho_Chi_Minh
db.user=root
db.password=mat_khau_cua_ban
```

### Bước 3 — Build và chạy

```bash
mvn clean package
java -jar target/bluemoon.jar
```

Hoặc chạy thẳng lớp `com.bluemoon.Main` từ IDE.

### Bước 4 — Đăng nhập

| Tên đăng nhập | Mật khẩu    | Vai trò              |
| ------------- | ----------- | -------------------- |
| `admin`       | `admin123`  | Trưởng ban quản trị  |
| `ketoan`      | `ketoan123` | Kế toán              |

**Đổi hai mật khẩu này trước khi nộp bài.** Xem mục 6.

---

## 2. Cấu trúc thư mục

```
bluemoon/
├── pom.xml                       khai báo build và thư viện
├── docs/                         tài liệu môn học (xem mục 9)
├── database/
│   ├── 01_schema.sql             tạo CSDL, 12 bảng, ràng buộc, chỉ mục
│   └── 02_du_lieu_mau.sql        dữ liệu mẫu để demo
└── src/
    ├── main/java/com/bluemoon/
    │   ├── Main.java             điểm khởi động
    │   ├── config/               kết nối CSDL
    │   ├── model/                POJO, ánh xạ với bảng
    │   ├── dao/                  TOÀN BỘ câu SQL nằm ở đây
    │   ├── service/              nghiệp vụ, kiểm tra hợp lệ, transaction
    │   ├── util/                 băm mật khẩu, định dạng tiền, xuất CSV
    │   └── view/                 giao diện Swing
    │       ├── panel/            9 tab nghiệp vụ
    │       ├── dialog/           các hộp thoại nhập liệu
    │       └── table/            TableModel cho từng bảng
    ├── main/resources/
    │   └── db.properties         thông số kết nối
    └── test/java/com/bluemoon/
        ├── KiemThuNghiepVu.java  105 ca kiểm thử logic, chạy không cần CSDL
        ├── KiemThuTichHop.java   kiểm thử tích hợp với MySQL thật
        └── AnhManHinh.java       công cụ chụp ảnh màn hình để làm báo cáo
```

**Quy tắc duy nhất phải giữ khi viết thêm:** không một dòng SQL nào được xuất
hiện ngoài package `dao`. Đây cũng là tiêu chí giảng viên hay soi nhất khi chấm.

---

## 3. Bốn luồng nghiệp vụ nằm ở đâu

| Luồng | Lớp xử lý chính | Màn hình |
| --- | --- | --- |
| Đăng ký, đăng nhập | `service/AuthService.java` | `view/LoginFrame.java`, `view/panel/TaiKhoanPanel.java` |
| Tạo khoản thu | `service/KhoanThuService.java` | `view/panel/KhoanThuPanel.java` |
| Thu phí | `service/ThuPhiService.java` | `view/panel/ThuPhiPanel.java` |
| Thống kê | `service/ThongKeService.java`, `dao/ThongKeDAO.java` | `view/panel/ThongKePanel.java` |
| Hộ khẩu, nhân khẩu, căn hộ, tạm trú/tạm vắng | `service/HoKhauService.java` | `HoKhauPanel`, `NhanKhauPanel`, `TamTruTamVangPanel` |
| Phương tiện, hóa đơn điện nước (v2.0) | `service/DichVuService.java` | `PhuongTienPanel`, `HoaDonDichVuPanel` |

### Ba chỗ đáng đọc kỹ nhất

1. **`KhoanThuService.tinhSoTien`** — công thức tính tiền cho cả ba cách tính
   (theo diện tích, theo số lượng xe, số tiền cố định). Hàm `static`, không chạm
   CSDL, nên kiểm thử được trực tiếp.

2. **`KhoanThuService.taoKhoanThu`** — một thao tác của người dùng sinh ra hàng
   trăm bản ghi `phai_thu`. Dùng transaction và `executeBatch`.

3. **`ThuPhiService.ghiNhanNop`** — chèn phiếu thu và cập nhật công nợ trong
   cùng một transaction, có `SELECT ... FOR UPDATE` để hai máy thu tiền cùng lúc
   không ghi đè lên nhau.

---

## 4. Chạy bộ kiểm thử

Bộ kiểm thử phủ toàn bộ phần logic thuần tuý — công thức tính phí, quy tắc
chuyển trạng thái, đọc số tiền và ngày người dùng nhập, xuất CSV — và **không
cần MySQL**:

```bash
javac -encoding UTF-8 -d target/classes $(find src -name "*.java")
java -cp target/classes com.bluemoon.KiemThuNghiepVu
```

Kết quả mong đợi: `=== KET QUA: 105 dat, 0 truot ===`

Kiểm thử tích hợp cần MySQL đang chạy. Xem hướng dẫn ở đầu
`src/test/java/com/bluemoon/KiemThuTichHop.java` và `docs/test/TEST_REPORT.md`.

Thêm ca kiểm thử mới bằng cách gọi `bang(mô_tả, mong_đợi, thực_tế)` hoặc
`nemLoi(mô_tả, () -> ...)` trong `KiemThuNghiepVu.java`.

### Chụp ảnh màn hình để làm báo cáo

`AnhManHinh.java` dựng các màn hình bằng dữ liệu giả rồi lưu thành file PNG,
không cần chạy MySQL:

```bash
java -cp target/classes com.bluemoon.AnhManHinh anh-man-hinh
```

---

## 5. Những quyết định thiết kế cần giải thích khi bảo vệ

### Vì sao có bảng `phai_thu` riêng?

Câu hỏi "hộ nào còn nợ" phải trả lời được **ngay cả khi hộ chưa nộp đồng nào** —
lúc đó chưa có phiếu thu nào để cộng. Bảng `phai_thu` là bản ghi *nghĩa vụ*, tồn
tại độc lập với việc đã thanh toán hay chưa.

### Vì sao khoản tự nguyện không sinh dòng `phai_thu`?

Hộ tự quyết mức đóng, hệ thống không biết trước con số. Nếu vẫn sinh dòng với số
tiền 0 thì màn hình thống kê sẽ báo "tỷ lệ hoàn thành 0%" dù hộ đã đóng góp — sai
nghiệp vụ. Vì vậy `ThongKeRow.getTyLe()` trả về `null` cho khoản tự nguyện, và
bảng hiển thị dấu `—` thay vì `0%`.

### Vì sao `SELECT ... FOR UPDATE` khi thu tiền?

Nó khoá dòng `phai_thu` đến hết transaction. Nếu hai máy cùng ghi nhận nộp tiền
cho một khoản trong cùng khoảnh khắc, người thứ hai phải đợi và đọc được con số
đã cập nhật. Không có nó, hai lần nộp 100.000 đ có thể chỉ được ghi 100.000 đ.

### Vì sao dùng PBKDF2 mà không phải MD5?

PBKDF2 có salt riêng cho từng mật khẩu (hai người đặt cùng mật khẩu vẫn ra hai
chuỗi khác nhau) và lặp hàm băm 120.000 lần để một lần thử mật khẩu tốn thời gian
đáng kể, khiến việc dò mật khẩu hàng loạt không khả thi. PBKDF2 nằm sẵn trong JDK
nên không cần thêm thư viện. Xem `util/PasswordUtil.java`.

### Vì sao không xoá cứng phiếu thu?

Huỷ phiếu chỉ đặt `da_huy = 1` rồi trừ lại số đã nộp, vẫn trong một transaction.
Kế toán cần đối chiếu lại khi có khiếu nại, nên mọi thao tác phải giữ được vết.

### Vì sao cột `cach_tinh` thay vì mỗi loại phí một bảng?

Chung cư có ba cách tính tiền khác nhau: theo diện tích, theo số lượng tài sản,
và theo số tiền cho sẵn. Một bảng `khoan_thu` với cột `cach_tinh` + `don_gia`
phục vụ được cả ba, nên thêm loại phí mới không phải sửa cấu trúc bảng — chỉ
thêm một bản ghi. Đây là lý do v2.0 (phí gửi xe, điện nước) đã dùng được ngay.

---

## 6. Checklist trước khi nộp bài

- [ ] Đổi mật khẩu `admin` và `ketoan` khỏi giá trị mặc định (xem mục 7)
- [ ] Xoá mật khẩu MySQL thật khỏi `db.properties`, để chuỗi rỗng
- [ ] Chạy `KiemThuNghiepVu`, đủ 105 ca đạt; chạy `KiemThuTichHop` với MySQL
- [ ] Thử thu tiền hai lần cho một khoản, kiểm tra trạng thái chuyển đúng
- [ ] Thử mở màn hình thống kê ở một kỳ chưa có dữ liệu, không được văng lỗi
- [ ] Thử tìm kiếm sau khi đã sắp xếp bảng, kiểm tra chọn đúng dòng
- [ ] Đóng gói `mvn clean package`, chạy thử file `.jar`
- [ ] Báo cáo có sơ đồ use case, sơ đồ lớp, sơ đồ thực thể và ảnh chụp màn hình

---

## 7. Nâng cấp và tuỳ chỉnh

### Đổi mật khẩu mặc định

Sinh chuỗi băm mới rồi dán vào `02_du_lieu_mau.sql`:

```bash
java -cp target/classes com.bluemoon.util.PasswordUtil matkhaumoi
```

Hoặc đơn giản hơn: đăng nhập vào ứng dụng và dùng nút **Đổi mật khẩu**.

### Xuất báo cáo ra .xlsx thay vì .csv

File CSV hiện tại mở được bằng Excel (đã có BOM UTF-8 và dùng dấu chấm phẩy làm
dấu ngăn cột nên tiếng Việt và số tiền đều đúng). Nếu bạn cần file `.xlsx` thật:

1. Bỏ comment khối `poi-ooxml` trong `pom.xml`
2. Thêm một phương thức vào `service/ThongKeService.java`:

```java
public void xuatExcel(File file, List<ThongKeRow> ds) throws IOException {
    try (Workbook wb = new XSSFWorkbook()) {
        Sheet sheet = wb.createSheet("Thong ke thu phi");
        String[] header = {"Khoản thu", "Số hộ", "Phải thu", "Đã thu", "Còn nợ"};

        Row r0 = sheet.createRow(0);
        for (int i = 0; i < header.length; i++) {
            r0.createCell(i).setCellValue(header[i]);
        }

        int i = 1;
        for (ThongKeRow row : ds) {
            Row r = sheet.createRow(i++);
            r.createCell(0).setCellValue(row.getTenKhoanThu());
            r.createCell(1).setCellValue(row.getSoHo());
            r.createCell(2).setCellValue(row.getPhaiThu().doubleValue());
            r.createCell(3).setCellValue(row.getDaThu().doubleValue());
            r.createCell(4).setCellValue(row.getConNo().doubleValue());
        }
        for (int c = 0; c < header.length; c++) sheet.autoSizeColumn(c);

        try (FileOutputStream out = new FileOutputStream(file)) {
            wb.write(out);
        }
    }
}
```

3. Sửa `ThongKePanel.xuatBaoCao()` gọi phương thức mới và đổi đuôi file.

### Dùng BCrypt thay cho PBKDF2

Thêm `org.mindrot:jbcrypt:0.4` vào `pom.xml`, rồi sửa `util/PasswordUtil.java`:

```java
public static String hash(String matKhauThuong) {
    return BCrypt.hashpw(matKhauThuong, BCrypt.gensalt(10));
}

public static boolean check(String matKhauThuong, String hash) {
    return BCrypt.checkpw(matKhauThuong, hash);
}
```

Nhớ sinh lại chuỗi băm trong `02_du_lieu_mau.sql`, vì hai thuật toán không đọc
được chuỗi của nhau.

### Thêm connection pool

Hiện `DatabaseConnection` mở kết nối mới mỗi lần gọi. Với vài trăm hộ thì đủ
nhanh. Nếu muốn dùng HikariCP, thêm `com.zaxxer:HikariCP:5.1.0` vào `pom.xml` và
thay thân hàm `getConnection()` bằng `ds.getConnection()` của pool — phần còn lại
của chương trình không phải sửa gì, vì mọi nơi đều đi qua lớp này.

---

## 8. Lỗi thường gặp

| Hiện tượng | Nguyên nhân và cách sửa |
| --- | --- |
| `No suitable driver found` | Thiếu driver MySQL. Chạy `mvn clean package` để Maven tải về, hoặc thêm file `mysql-connector-j-8.3.0.jar` vào classpath. |
| `Unknown database 'bluemoon'` | Chưa chạy `01_schema.sql`. |
| `Access denied for user` | Sai tài khoản hoặc mật khẩu trong `db.properties`. |
| Chữ tiếng Việt thành `?????` | Chuỗi kết nối thiếu `characterEncoding=UTF-8`, hoặc IDE chưa đặt mã hoá file là UTF-8. |
| Ngày nộp lệch một ngày | Chuỗi kết nối thiếu `serverTimezone=Asia/Ho_Chi_Minh`. |
| Chữ có dấu thành ô vuông | Máy thiếu font. Ứng dụng đã tự chọn font thay thế trong `Main.java`; nếu vẫn lỗi, cài font Segoe UI hoặc Tahoma. |
| Giao diện đơ khi bấm nút | Có đoạn truy vấn chạy thẳng trong sự kiện bấm nút. Bọc vào `UiUtil.chayNen(...)`. |
| Sửa nhầm dòng sau khi sắp xếp bảng | Quên `convertRowIndexToModel`. Luôn lấy dòng qua `UiUtil.dongDangChon(bang)`. |

---

## 9. Tài liệu môn học (thư mục `docs/`)

| File | Nội dung |
| --- | --- |
| `CHECKLIST.md` | Đối chiếu từng đầu mục phải nộp với file tương ứng |
| `01_PRODUCT_VISION.md` | Tầm nhìn sản phẩm |
| `02_PRODUCT_BACKLOG.md` | Product Backlog (PBI-01..24) |
| `03_USER_STORIES.md` | 8 Epic, 34 User Story kèm tiêu chí chấp nhận |
| `04_SPRINT_BACKLOG.md` | Sprint 1 và Sprint 2 |
| `05_DESIGN_PATTERNS.md` | Mẫu thiết kế có trong mã nguồn |
| `06_DEPLOYMENT_GUIDE.md` | Cài đặt, cấu hình, triển khai, sao lưu |
| `07_PROTOTYPE_SCREENS.md` | 24 màn hình kèm ảnh chụp |
| `08_VIDEO_DEMO_SCRIPT.md` | Kịch bản quay video demo |
| `09_TRACEABILITY_MATRIX.md` | Ma trận truy vết PBI ↔ US ↔ mã nguồn ↔ kiểm thử |
| `diagrams/` | Use case, Activity, Class, Sequence, Component, Deployment, ERD (Mermaid) |
| `test/` | Test plan, test case, kịch bản, dữ liệu, báo cáo, bug report, hồi quy |
| `screenshots/` | Ảnh chụp màn hình thật |
