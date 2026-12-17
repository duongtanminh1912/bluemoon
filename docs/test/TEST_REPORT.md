# Báo cáo kết quả kiểm thử — BlueMoon

| Mục | Nội dung |
| --- | --- |
| Ngày thực hiện | 2026-12-17: vòng 1 khoảng 15:30 – 15:55; vòng 2 (sau sửa lỗi) khoảng 16:00 – 16:05 (giờ Việt Nam) |
| Người thực hiện | TV? (điền tên) |
| Phiên bản | (1) Working tree trên nhánh `main` ngày 2026-12-17, gồm thay đổi v2.0 **chưa commit** (DichVuService, Phương tiện, Hoá đơn, sửa `xoaTamVang`, `coGiaoDich`, `themCanHo`); (2) HEAD `eecb84c` (chạy tham chiếu, xem mục 4.3) |
| Tài liệu liên quan | `TEST_PLAN.md`, `TEST_CASES.md`, `BUG_REPORT.md`, nhật ký trong `ket_qua/` |

## 1. Tóm tắt

### 1.1. Kết quả cuối (vòng 2, sau đợt sửa lỗi)

| Bộ kiểm thử | Mức | Số kiểm tra | Đạt | Trượt |
| --- | --- | --- | --- | --- |
| `KiemThuNghiepVu` (working tree) | Unit, không CSDL | 105 | 105 | 0 |
| `KiemThuTichHop` (working tree) | Integration, MySQL 8.4 | 272 (168 mã ca `IT-…`) | **272** | **0** |
| Ca thủ công GUI (`TEST_CASES.md`) | System | 23 | — | — (**Chưa chạy**) |
| Kịch bản end-to-end (`TEST_SCENARIOS.md`) | System / Acceptance | 5 | — | — (**Chưa chạy** qua giao diện) |

Nguồn số liệu vòng 2:
- Lập trình viên chính chạy 3 lần liên tiếp, cả 3 lần đều 272/0. Nhật ký: `ket_qua/KiemThuTichHop_2026-12-17_sau-sua-loi.txt` và `ket_qua/KiemThuNghiepVu_2026-12-17_sau-sua-loi.txt`.
- Người kiểm thử **chạy lại độc lập** lúc 16:04: biên dịch lại toàn bộ mã nguồn vào thư mục riêng, chạy trên container `bluemoon-mysql-test`. Kết quả 272/0 và 105/0, danh sách ca trùng khớp; chỉ khác thứ tự in kết quả của các luồng đồng thời. Nhật ký: `ket_qua/KiemThuTichHop_2026-12-17_sau-sua-loi_chay-kiem-chung.txt`.

### 1.2. Lịch sử các vòng

| Vòng | Phiên bản | `KiemThuNghiepVu` | `KiemThuTichHop` | Lỗi Mở sau vòng |
| --- | --- | --- | --- | --- |
| 0 | HEAD `eecb84c` (bộ tích hợp bản đầu, 209 kiểm tra) | 63 / 0 | 200 đạt / 9 trượt | — |
| 1 | Working tree ~15:50 (v2.0 + 3 bản sửa đầu) | 105 / 0 | 250 đạt / 11 trượt (261 kiểm tra), ổn định qua 3 lần chạy | 12 |
| 2 | Working tree ~16:05 (sau khi sửa 12 lỗi) | 105 / 0 | **272 đạt / 0 trượt** (272 kiểm tra) | 0 |

Tổng số kiểm tra tăng từ 261 lên 272 vì hai lý do:
- **Ca được viết lại theo quy tắc mới**: IT-BD-06/07 (biến động thiếu hộ mới giờ bị chặn; tổng số biến động ở IT-BD-08 giảm từ 7 xuống 6), IT-TP-11 (lý do huỷ ở cột riêng).
- **Ca mới**: nhóm IT-BS-01..06 (đóng/mở khoản thu, sửa khoản trùng tên, tạm vắng chỉ cho người thường trú).

**Kết luận**:
- Toàn bộ **15 lỗi** (3 Cao, 7 Trung bình, 5 Thấp) đã được sửa và kiểm thử tự động lại đều đạt; trạng thái chi tiết ở `BUG_REPORT.md`.
- **Chưa đạt đủ tiêu chí kết thúc** vì ba lý do:
  1. Các bản sửa **chưa được commit** (HEAD vẫn là `eecb84c`).
  2. 23 ca GUI và 5 kịch bản chưa chạy trên giao diện.
  3. BUG-13 (thiếu transaction) mới xác nhận đã sửa bằng đọc mã, chưa có ca nào cố ý gây lỗi giữa chừng để thử rollback.

## 2. Môi trường

| Thành phần | Giá trị thực tế |
| --- | --- |
| Hệ điều hành | macOS, Darwin 27.0.0, aarch64 |
| JDK | `openjdk version "25.0.4.1" 2026-08-18 LTS` — Temurin-25.0.4.1+1 (`javac 25.0.4.1`) |
| MySQL | `mysql:8.4` Docker, server **8.4.13**, container `bluemoon-mysql-test`, cổng host **3307**, root/`test`, `utf8mb4_unicode_ci` |
| Driver | `mysql-connector-j-8.3.0.jar` |
| Cấu hình | `db.properties` riêng trong thư mục tạm, đặt đầu classpath; `src/main/resources/db.properties` **không sửa** |

## 3. Lệnh đã chạy

```bash
# 1. Khởi động MySQL thử nghiệm
docker run -d --name bluemoon-mysql-test -e MYSQL_ROOT_PASSWORD=test -p 3307:3306 mysql:8.4 \
  --character-set-server=utf8mb4 --collation-server=utf8mb4_unicode_ci
docker exec bluemoon-mysql-test mysqladmin -uroot -ptest ping

# 2. Nạp script (kiểm tra script chạy được trên MySQL 8.4)
cat database/01_schema.sql database/02_du_lieu_mau.sql \
  | docker exec -i bluemoon-mysql-test mysql -uroot -ptest --default-character-set=utf8mb4

# 3. Cấu hình kết nối kiểm thử (thư mục tạm, không commit)
mkdir -p /tmp/bluemoon-test-cfg && cat > /tmp/bluemoon-test-cfg/db.properties <<'EOF'
db.url=jdbc:mysql://localhost:3307/bluemoon?createDatabaseIfNotExist=true&useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Ho_Chi_Minh
db.user=root
db.password=test
EOF

# 4. Biên dịch và chạy (từ thư mục gốc dự án)
javac -encoding UTF-8 -d /tmp/bm-classes $(find src -name "*.java")
java -cp /tmp/bm-classes com.bluemoon.KiemThuNghiepVu
java -Dbluemoon.tichhop.choPhepReset=true \
     -cp /tmp/bluemoon-test-cfg:/tmp/bm-classes:$HOME/.m2/repository/com/mysql/mysql-connector-j/8.3.0/mysql-connector-j-8.3.0.jar \
     com.bluemoon.KiemThuTichHop
```

(Khi chạy thực tế, thư mục tạm là scratchpad của phiên làm việc; đường dẫn `/tmp/...` ở trên là tương đương.)

Bộ tích hợp **từ chối chạy** (thoát mã 2) nếu thiếu `-Dbluemoon.tichhop.choPhepReset=true`, vì nó `DROP DATABASE bluemoon` trước mỗi nhóm ca.

## 4. Kết quả chi tiết

### 4.1. `KiemThuNghiepVu` (unit)

- HEAD `eecb84c`: **63 đạt, 0 trượt** (`ket_qua/KiemThuNghiepVu_2026-12-17_HEAD-eecb84c.txt`).
- Working tree: **105 đạt, 0 trượt** (`ket_qua/KiemThuNghiepVu_2026-12-17_working-tree.txt`). 42 ca tăng thêm do thành viên khác bổ sung (kiểm tra biển số, kỳ hoá đơn, đọc diện tích…).

### 4.2. `KiemThuTichHop` vòng 1 (working tree ~15:50) — theo module

| Module | Mã ca | Kiểm tra đạt | Kiểm tra trượt | Ca trượt |
| --- | --- | --- | --- | --- |
| AUTH | 14 | 18 | 0 | — |
| TK | 13 | 14 | 2 | IT-TK-12, IT-TK-13 (BUG-09) |
| HK | 17 | 26 | 2 | IT-HK-12 (BUG-06), IT-HK-17 (BUG-10) |
| NK | 13 | 19 | 0 | — |
| BD | 10 | 11 | 2 | IT-BD-09 (BUG-11), IT-BD-10 (BUG-12) |
| TTV | 10 | 17 | 0 | — |
| KT | 20 | 33 | 2 | IT-KT-07 (BUG-05), IT-KT-18 (BUG-03) |
| TP | 23 | 40 | 3 | IT-TP-22 (BUG-01), IT-TP-23 ×2 (BUG-02) |
| TKE | 13 | 26 | 0 | — |
| PT | 15 | 22 | 0 | — |
| HD | 14 | 24 | 0 | — |
| **Tổng** | **162** | **250** | **11** | 10 mã ca |

Nhật ký đầy đủ: `ket_qua/KiemThuTichHop_2026-12-17_working-tree.txt`.

Một số điểm đã kiểm chứng cụ thể trên CSDL thật (vòng 1; ở vòng 2 vẫn đúng, đồng thời các lỗi được nêu dưới đây đã được sửa):

- Phát sinh khoản thu trong một transaction: trùng tên + kỳ bị chặn và **không** để lại bản ghi `khoan_thu` thừa (rollback hoạt động).
- `SELECT … FOR UPDATE` đúng cho **cùng một dòng** `phai_thu`: hai lần nộp 100.000 đồng thời → cộng đủ 200.000; hai lần nộp 300.000 vào khoản còn nợ 476.000 → đúng một lần bị chặn “vượt quá” (IT-TP-20, IT-TP-21).
- Không bảo vệ được trường hợp **hai dòng khác nhau** (trùng mã phiếu, BUG-01) và **huỷ trùng** (BUG-02).
- Ba nguồn số liệu thống kê (tổng quan từ `phai_thu`, bảng chi tiết từ `phieu_thu`, đối chiếu từng dòng) khớp nhau cả trước và sau chuỗi nộp/huỷ.
- Xe đã ngừng gửi không được đếm khi tính phí gửi xe (IT-KT-05, IT-PT-12, IT-PT-14).

### 4.3. `KiemThuTichHop` vòng 2 (sau sửa lỗi, ~16:05) — theo module

| Module | Mã ca | Kiểm tra đạt | Kiểm tra trượt | Ghi chú |
| --- | --- | --- | --- | --- |
| AUTH | 14 | 18 | 0 | |
| TK | 13 | 16 | 0 | IT-TK-12, 13 đạt (BUG-09) |
| HK | 17 | 28 | 0 | IT-HK-12 (BUG-06), IT-HK-17 (BUG-10) đạt |
| NK | 13 | 19 | 0 | |
| BD | 10 | 17 | 0 | IT-BD-06, 07 viết lại; IT-BD-09 (BUG-11), IT-BD-10 (BUG-12) đạt |
| TTV | 10 | 17 | 0 | |
| KT | 20 | 35 | 0 | IT-KT-07 (BUG-05), IT-KT-18 (BUG-03) đạt |
| TP | 23 | 44 | 0 | IT-TP-11 viết lại (BUG-15); IT-TP-22 (BUG-01), IT-TP-23 (BUG-02) đạt |
| TKE | 13 | 26 | 0 | |
| PT | 15 | 22 | 0 | |
| HD | 14 | 24 | 0 | |
| BS (bổ sung) | 6 | 6 | 0 | Đóng/mở khoản thu (BUG-14), sửa trùng tên, tạm vắng chỉ cho người thường trú (BUG-13) |
| **Tổng** | **168** | **272** | **0** | |

### 4.4. Chạy tham chiếu trên HEAD `eecb84c`

Phiên bản **đầu** của `KiemThuTichHop` (209 kiểm tra, chưa có nhóm PT/HD vì `DichVuService` chưa có ở HEAD) được chạy trên bản xuất `git archive HEAD`: **200 đạt, 9 trượt** (`ket_qua/KiemThuTichHop_2026-12-17_HEAD-eecb84c_ban-dau.txt`). So với working tree, HEAD trượt thêm IT-HK-13 (BUG-04), IT-HK-15 (BUG-08), IT-TTV-10 (BUG-07) — xác nhận ba lỗi này có thật ở HEAD và đã được sửa trong working tree. Phiên bản hiện tại của bộ kiểm thử không biên dịch được trên HEAD (thiếu `DichVuService`, `PhuongTien`, `HoaDonDichVu`).

## 5. Độ bao phủ theo module

| Module | Unit | Integration | GUI thủ công | Đánh giá |
| --- | --- | --- | --- | --- |
| AUTH | Băm/kiểm tra PBKDF2 | Đủ các nhánh đăng nhập, khoá, đổi mật khẩu | Chưa chạy (3 ca) | Tốt ở service |
| TK | — | Đăng ký, khoá, hạ cấp, đặt lại mật khẩu, phân quyền service | Chưa chạy (2 ca) | BUG-09 đã sửa |
| HK | — | Thêm/sửa/xoá/tìm hộ, căn hộ, chủ hộ | Chưa chạy (3 ca) | BUG-04, 06, 08, 10 đã sửa |
| NK | — | Đủ kiểm tra hợp lệ, CCCD NULL, xoá chủ hộ | Chưa chạy (1 ca) | Tốt |
| BD | — | 5 loại biến động, ngày sai, hộ đích | Chưa chạy (1 ca) | BUG-11, 12 đã sửa; BUG-13 sửa, xác nhận bằng đọc mã |
| TTV | — | Thêm/xoá, trạng thái TAM_VANG | Chưa chạy (1 ca) | Tốt; BUG-07 đã sửa; thêm IT-BS-06 |
| KT | Công thức, làm tròn, kiểm tra hợp lệ | 3 cách tính, tự nguyện, trùng kỳ, rollback, sửa/xoá | Chưa chạy (3 ca) | BUG-03, 05 đã sửa; đóng/mở khoản (IT-BS-01..05) |
| TP | Chuyển trạng thái, đọc tiền | Nộp một phần/đủ/vượt, huỷ, đóng góp, đồng thời 2 luồng | Chưa chạy (4 ca: biên lai, in, nhập tiền, hiển thị lý do huỷ) | BUG-01, 02, 15 đã sửa |
| TKE | Tỷ lệ, CSV | Tổng quan, chi tiết, theo tháng, đóng góp, hộ chưa nộp, nhất quán, CSV | Chưa chạy (3 ca: Excel, biểu đồ, “—”) | Tốt |
| PT | Biển số | Thêm/sửa/ngừng/xoá, ảnh hưởng tính phí | Chưa chạy (1 ca) | Tốt |
| HD | Kỳ, số tiền | Thêm/sửa/xoá, trùng, tổng theo loại | Chưa chạy (1 ca) | Tốt |

Không đo độ bao phủ mã (line coverage) vì không dùng công cụ như JaCoCo.

## 6. Những gì **chưa** làm (ghi nhận trung thực)

1. **Không chạy giao diện Swing.**
   - Toàn bộ 23 ca GUI trong `TEST_CASES.md` và 5 kịch bản trong `TEST_SCENARIOS.md` vẫn “Chưa chạy”, kể cả nút “Đóng / Mở lại” khoản thu và dòng “Đã huỷ: <lý do>” mới thêm.
   - Các ca “Đạt (tự động)” chỉ chứng minh tầng service, không chứng minh màn hình hiển thị và thao tác đúng.
2. Không in biên lai ra máy in thật, không mở CSV bằng Excel.
3. Không kiểm thử trên Windows/Linux, không kiểm thử với MySQL 8.0.
4. Không kiểm thử hiệu năng (hàng trăm/nghìn hộ), không kiểm thử bảo mật chuyên sâu.
5. Chưa có ca cố ý làm hỏng lệnh ghi thứ hai để chứng minh rollback của `DatabaseConnection.giaoDich` (BUG-13).
6. Chưa có ca tự động riêng cho việc đổi hộ sang `DA_CHUYEN_DI` giải phóng căn hộ (OBS-02).
7. Schema đã thay đổi:
   - Đã thêm: các cột huỷ phiếu, `UNIQUE chu_ho_id`, khoá ngoại cho biến động.
   - CSDL cũ phải nạp lại `01_schema.sql`. Chưa kiểm thử kịch bản nâng cấp một CSDL đang có dữ liệu.
8. Tất cả bản sửa nằm trong working tree, **chưa commit**. Kết quả trên chỉ đúng với working tree lúc khoảng 16:05 ngày 2026-12-17.

## 7. Đề xuất

1. Commit toàn bộ bản sửa cùng bộ kiểm thử, rồi chạy lại `KiemThuNghiepVu` và `KiemThuTichHop` trên commit đó; cập nhật mã commit vào báo cáo này.
2. Phân công chạy các ca GUI theo `TEST_PLAN.md` mục 11, ưu tiên TC-KT-19, TC-TP-18 (tính năng mới) và 5 kịch bản; cập nhật cột “Kết quả thực tế”.
3. Bổ sung ca kiểm thử rollback cho BUG-13 và ca cho OBS-02.
4. Ghi chú trong README cách nâng cấp schema cho CSDL đã có dữ liệu.
5. Chạy lại toàn bộ theo `REGRESSION_CHECKLIST.md` trước khi đóng gói `bluemoon.jar`.
