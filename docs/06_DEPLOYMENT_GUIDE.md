# Hướng dẫn cài đặt và triển khai BlueMoon

## 1. Yêu cầu môi trường

| Thành phần | Phiên bản | Ghi chú |
|---|---|---|
| JDK để build | 17 trở lên | Đã thử với JDK 25 |
| JRE để chạy | 17 trở lên | Máy người dùng cuối |
| Maven | 3.8 trở lên | Chỉ cần trên máy build |
| MySQL Server | 8.0.16 trở lên | Cần ràng buộc `CHECK`. Đã thử với MySQL 8.4 |
| Hệ điều hành | Windows / macOS / Linux | Ứng dụng Swing, chạy được mọi nơi có JRE |

## 2. Sơ đồ triển khai

```
┌──────────── Máy kế toán / trưởng ban ────────────┐        ┌──── Máy chủ CSDL ────┐
│  JRE 17+                                          │  JDBC  │  MySQL 8.x           │
│  bluemoon.jar (kèm mysql-connector-j)             │ ─────► │  CSDL: bluemoon      │
│  db.properties (đặt cạnh file .jar)               │ TCP    │  12 bảng, utf8mb4    │
└───────────────────────────────────────────────────┘ 3306   └──────────────────────┘
```

Có thể cài MySQL ngay trên máy chạy ứng dụng, hoặc trên một máy chủ trong mạng LAN của ban quản trị. Khi nhiều máy cùng thu tiền, tính toàn vẹn dữ liệu được đảm bảo nhờ transaction và `SELECT … FOR UPDATE`.

## 3. Cài đặt cơ sở dữ liệu

### Cách A: MySQL cài sẵn

```bash
mysql -u root -p < database/01_schema.sql      # tạo CSDL và 12 bảng (XOÁ CSDL bluemoon cũ nếu có)
mysql -u root -p < database/02_du_lieu_mau.sql # dữ liệu mẫu để demo
```

### Cách B: MySQL bằng Docker (không cần cài MySQL)

```bash
docker run -d --name bluemoon-mysql -e MYSQL_ROOT_PASSWORD=bluemoon \
  -p 3306:3306 mysql:8.4
# đợi khoảng 20 giây cho MySQL khởi động xong rồi:
docker exec -i bluemoon-mysql mysql -uroot -pbluemoon --default-character-set=utf8mb4 < database/01_schema.sql
docker exec -i bluemoon-mysql mysql -uroot -pbluemoon --default-character-set=utf8mb4 < database/02_du_lieu_mau.sql
```

### Tạo tài khoản MySQL riêng (khuyến nghị khi triển khai thật)

```sql
CREATE USER 'bluemoon_app'@'%' IDENTIFIED BY 'mat_khau_manh';
GRANT SELECT, INSERT, UPDATE, DELETE ON bluemoon.* TO 'bluemoon_app'@'%';
FLUSH PRIVILEGES;
```

## 4. Cấu hình kết nối

`DatabaseConnection` tìm file `db.properties` theo thứ tự:

1. File `db.properties` nằm trong **thư mục đang chạy** (đặt cạnh `bluemoon.jar`).
2. File `src/main/resources/db.properties` được đóng gói trong jar.

```properties
db.url=jdbc:mysql://localhost:3306/bluemoon?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Ho_Chi_Minh
db.user=root
db.password=
```

Nếu MySQL nằm trên máy khác, thay `localhost` bằng địa chỉ IP của máy chủ. Không commit mật khẩu thật lên Git.

## 5. Build

```bash
mvn clean package
# kết quả: target/bluemoon.jar (fat jar, đã gồm driver MySQL)
```

Build không dùng Maven (khi máy không tải được thư viện):

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src/main -name "*.java")
cp src/main/resources/db.properties out/
java -cp "out:mysql-connector-j-8.3.0.jar" com.bluemoon.Main     # Windows dùng ; thay cho :
```

## 6. Chạy

```bash
java -jar target/bluemoon.jar
```

### Tài khoản demo (từ `02_du_lieu_mau.sql`)

| Tên đăng nhập | Mật khẩu | Vai trò | Quyền |
|---|---|---|---|
| `admin` | `admin123` | Trưởng ban quản trị | Toàn quyền, kể cả quản lý tài khoản |
| `ketoan` | `ketoan123` | Kế toán | Mọi nghiệp vụ trừ thêm/sửa tài khoản và đặt lại mật khẩu |

Sau khi đăng nhập lần đầu khi triển khai thật, hãy đổi mật khẩu bằng nút **Đổi mật khẩu**.

## 7. Kiểm thử sau cài đặt (smoke test)

```bash
# Kiểm thử logic, không cần CSDL
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out com.bluemoon.KiemThuNghiepVu        # mong đợi: 0 truot
```

Kiểm thử tích hợp với MySQL: xem hướng dẫn ở đầu file `src/test/java/com/bluemoon/KiemThuTichHop.java` và trong `docs/test/TEST_REPORT.md`.

Kiểm tra thủ công nhanh:

1. Đăng nhập `admin` thấy đủ 9 tab.
2. Tab **Thống kê** chọn kỳ 2026-09 có số liệu và biểu đồ.
3. Tab **Thu phí** thu thử một khoản, thấy biên lai hiện ra.

## 8. Sao lưu và phục hồi

```bash
mysqldump -u root -p --single-transaction --routines bluemoon > backup_$(date +%F).sql
mysql -u root -p bluemoon < backup_2026-12-17.sql
```

Nên đặt lịch sao lưu hằng ngày bằng Task Scheduler (Windows) hoặc cron (Linux/macOS).

## 9. Lỗi thường gặp

Xem bảng ở README.md mục 8: `No suitable driver`, `Unknown database`, `Access denied`, lỗi tiếng Việt, lệch ngày.
