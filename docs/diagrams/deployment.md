# Sơ đồ triển khai — BlueMoon

## 1. Sơ đồ

BlueMoon là ứng dụng desktop hai tầng (client – database server). Không có máy chủ
ứng dụng ở giữa: mỗi máy trạm chạy `bluemoon.jar` và kết nối thẳng tới MySQL bằng JDBC.

```mermaid
flowchart LR
    subgraph PC1["«device» Máy trạm Ban quản trị<br/>Windows / macOS / Linux"]
        direction TB
        subgraph JRE1["«execution environment» JRE 17+"]
            JAR1["«artifact» bluemoon.jar<br/>fat jar: mã ứng dụng + mysql-connector-j<br/>Main-Class: com.bluemoon.Main"]
        end
        PROP1[/"«artifact» db.properties<br/>đặt cạnh bluemoon.jar"/]
        CSV1[/"Báo cáo .csv"/]
        PRN["«device» Máy in<br/>in biên lai"]
        JAR1 -. đọc khi khởi động .-> PROP1
        JAR1 -. ghi .-> CSV1
        JAR1 -. "java.awt.print" .-> PRN
    end

    subgraph PC2["«device» Máy trạm thứ hai, tuỳ chọn"]
        subgraph JRE2["«execution environment» JRE 17+"]
            JAR2["«artifact» bluemoon.jar"]
        end
        PROP2[/"db.properties<br/>db.url trỏ IP máy chủ"/]
        JAR2 -.-> PROP2
    end

    subgraph SRV["«device» Máy chủ CSDL<br/>cùng máy trạm hoặc một máy trong LAN"]
        subgraph MYSQLS["«execution environment» MySQL Server 8.0.16+"]
            DB[("«database» bluemoon<br/>utf8mb4, InnoDB, 12 bảng")]
        end
        SQL1[/"01_schema.sql<br/>02_du_lieu_mau.sql"/]
        SQL1 -. "nạp bằng lệnh mysql" .-> DB
    end

    JAR1 == "JDBC / TCP 3306<br/>jdbc:mysql://host:3306/bluemoon" ==> DB
    JAR2 == "JDBC / TCP 3306" ==> DB
```

## 2. Các nút triển khai

| Nút | Thành phần | Ghi chú |
| --- | --- | --- |
| Máy trạm | JRE 17 trở lên (`maven.compiler.target = 17`) | Cần có môi trường đồ hoạ để chạy Swing. |
| | `bluemoon.jar` | Tạo bởi `maven-assembly-plugin` với `jar-with-dependencies`, `appendAssemblyId=false`, nên tên file đúng là `bluemoon.jar` và đã chứa sẵn driver MySQL. |
| | `db.properties` | `DatabaseConnection` tìm file này **trong thư mục làm việc hiện tại** trước (`Path.of("db.properties")`), nếu không có mới đọc bản đóng gói trong classpath (`src/main/resources`). Vì vậy đổi máy chủ CSDL chỉ cần sửa file cạnh jar, không phải build lại. |
| Máy chủ CSDL | MySQL Server 8.0.16+ | Cần bản 8.0.16 trở lên vì schema dùng ràng buộc `CHECK`. Có thể là chính máy trạm (`localhost`) hoặc máy khác trong mạng LAN. |
| | CSDL `bluemoon` | Tạo bằng `01_schema.sql` (có `DROP DATABASE IF EXISTS`), nạp dữ liệu mẫu bằng `02_du_lieu_mau.sql`. |
| Kết nối | JDBC qua TCP cổng 3306 | Chuỗi kết nối phải có `useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Ho_Chi_Minh`. Mỗi thao tác mở một kết nối mới (không có connection pool). |

Khi nhiều máy trạm cùng dùng một CSDL, tính nhất quán khi thu tiền được bảo đảm bằng:

- khoá tên `GET_LOCK('bluemoon.sinh_ma_phieu')` của MySQL (`PhieuThuDAO.khoaSinhMa`), để hai
  máy không sinh trùng mã phiếu;
- `SELECT ... FOR UPDATE` trên dòng `phai_thu` (`ghiNhanNop`, `huyPhieu`) và trên dòng
  `phieu_thu` (`huyPhieu`), để số đã nộp không bị ghi đè hoặc trừ hai lần.

## 3. Build và chạy

### Chuẩn bị CSDL (trên máy chủ)

```bash
mysql -u root -p < database/01_schema.sql
mysql -u root -p < database/02_du_lieu_mau.sql
```

Nếu máy trạm ở máy khác trong LAN: tạo user MySQL được phép kết nối từ xa, mở cổng
3306 trên tường lửa, và đặt `bind-address` của MySQL phù hợp.

### Build (trên máy phát triển, cần JDK 17 và Maven)

```bash
mvn clean package
# Kết quả: target/bluemoon.jar (fat jar, đã kèm mysql-connector-j 8.3.0)
```

### Triển khai lên máy trạm

1. Chép `target/bluemoon.jar` vào một thư mục, ví dụ `BlueMoon/`.
2. Tạo `BlueMoon/db.properties` cạnh file jar:

   ```properties
   db.url=jdbc:mysql://192.168.1.10:3306/bluemoon?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Ho_Chi_Minh
   db.user=bluemoon_app
   db.password=mat_khau_cua_ban
   ```

3. Chạy **từ trong thư mục đó** (để thư mục làm việc chứa `db.properties`):

   ```bash
   cd BlueMoon
   java -jar bluemoon.jar
   ```

   Hoặc nhấp đúp `bluemoon.jar` (trên Windows thư mục làm việc khi nhấp đúp là thư mục chứa jar).

4. Đăng nhập bằng `admin` / `admin123` (Trưởng ban) hoặc `ketoan` / `ketoan123`
   (Kế toán), rồi đổi mật khẩu ngay.

### Chạy kiểm thử không cần MySQL

```bash
javac -encoding UTF-8 -d target/classes $(find src -name "*.java")
java -cp target/classes com.bluemoon.KiemThuNghiepVu
```
