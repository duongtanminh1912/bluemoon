# Checklist kiểm thử hồi quy — BlueMoon

Chạy lại **trước mỗi lần phát hành** (nộp bài, đóng gói `bluemoon.jar`, demo). Sao chép bảng này vào ghi chú phát hành và tích từng mục.

Phiên bản: ________ · Ngày: ________ · Người chạy: ________

## A. Chuẩn bị

- [ ] `git status` sạch, đã ghi lại mã commit đang kiểm thử.
- [ ] `src/main/resources/db.properties` vẫn để **mật khẩu rỗng** (không lộ mật khẩu thật).
- [ ] Container kiểm thử chạy: `docker exec bluemoon-mysql-test mysqladmin -uroot -ptest ping` → `mysqld is alive` (nếu chưa có, xem `TEST_REPORT.md` mục 3).
- [ ] Có tệp `db.properties` kiểm thử (cổng 3307) ở thư mục tạm, **không** nằm trong repo.

## B. Build và kiểm thử tự động (bắt buộc)

- [ ] `javac -encoding UTF-8 -d <thư mục> $(find src -name "*.java")` không lỗi.
- [ ] `mvn clean package` tạo được `target/bluemoon.jar`.
- [ ] Nếu schema thay đổi (ví dụ đợt sửa 2026-12-17 thêm cột huỷ phiếu, `UNIQUE chu_ho_id`, khoá ngoại biến động), CSDL demo/thật đã được nâng cấp hoặc nạp lại.
- [ ] Script `01_schema.sql` + `02_du_lieu_mau.sql` chạy không lỗi; dòng kiểm tra cuối cho 9 hộ / 15 nhân khẩu / 4 khoản thu / 27 phải thu / 19 phiếu thu / 7 phương tiện / 16 hoá đơn.
- [ ] `java -cp <thư mục> com.bluemoon.KiemThuNghiepVu` → `0 truot`.
- [ ] `java -Dbluemoon.tichhop.choPhepReset=true -cp <cfg>:<thư mục>:<connector.jar> com.bluemoon.KiemThuTichHop` → ghi lại `X dat, Y truot`.
- [ ] Mức chuẩn hiện tại (2026-12-17, sau đợt sửa lỗi): `KiemThuTichHop` **272 dat, 0 truot**; `KiemThuNghiepVu` **105 dat, 0 truot**. Số ca có thể tăng khi thêm ca mới, nhưng **không được có ca trượt**.
- [ ] Nếu có ca trượt, phải ghi vào `BUG_REPORT.md` trước khi phát hành.
- [ ] 15 lỗi đã sửa không tái xuất hiện. Các ca xác nhận phải đạt:
  - BUG-01: IT-TP-22
  - BUG-02: IT-TP-23
  - BUG-03: IT-KT-18, IT-BS-05
  - BUG-04: IT-HK-13
  - BUG-05: IT-KT-07
  - BUG-06: IT-HK-12
  - BUG-07: IT-TTV-10
  - BUG-08: IT-HK-15
  - BUG-09: IT-TK-12, IT-TK-13
  - BUG-10: IT-HK-17
  - BUG-11: IT-BD-06, IT-BD-07, IT-BD-09
  - BUG-12: IT-BD-10
  - BUG-13: IT-BS-06
  - BUG-14: IT-BS-01..04
  - BUG-15: IT-TP-11
- [ ] Hai ca đồng thời IT-TP-22, IT-TP-23 đạt ở **3 lần chạy liên tiếp**.

## C. Smoke test giao diện (bắt buộc, ~15 phút)

- [ ] Mở `java -jar target/bluemoon.jar`, đăng nhập `admin/admin123` thành công; sai mật khẩu báo lỗi gộp chung.
- [ ] Đủ 9 tab: Hộ khẩu, Nhân khẩu, Tạm trú / Tạm vắng, Phương tiện, Khoản thu, Thu phí, Điện nước, Thống kê, Tài khoản.
- [ ] Tiếng Việt có dấu hiển thị đúng trên mọi bảng (ví dụ “Trịnh Đại Dương”, “Phí dịch vụ”).
- [ ] Thêm một hộ vào căn trống → hộ hiện trong bảng.
- [ ] Tạo một khoản thu bắt buộc → thông báo đúng số hộ phát sinh.
- [ ] Thu tiền một phần cho một hộ → biên lai hiện số tiền bằng chữ đúng.
- [ ] Huỷ phiếu vừa thu (có lý do) → công nợ trở lại như cũ; lịch sử nộp hiện “Đã huỷ: <lý do>”.
- [ ] Tab Khoản thu: bấm “Đóng” một khoản → không thu tiền được cho khoản đó; bấm “Mở lại” → thu được.
- [ ] Thống kê kỳ 2026-09 (dữ liệu mẫu): phải thu 12.498.115, đã thu 4.426.250, tỷ lệ 35,4%; biểu đồ vẽ được.
- [ ] Xuất CSV thống kê, mở bằng Excel không lỗi font.
- [ ] Đăng nhập `ketoan` → tab Tài khoản không cho thêm/sửa.
- [ ] Đăng xuất quay về màn hình đăng nhập.

## D. Kiểm tra theo vùng thay đổi

Đánh dấu module có sửa đổi trong lần phát hành này và chạy toàn bộ ca `TC-<MODULE>-*` tương ứng trong `TEST_CASES.md`:

- [ ] AUTH / TK — đặc biệt TC-TK-04, 05 (Trưởng ban cuối cùng), TC-TK-11, 12 (phân quyền service)
- [ ] HK / NK — TC-HK-06, 07, 08, 09 (chặn xoá, trả căn hộ), TC-HK-16 (chủ hộ duy nhất), TC-NK-05 (CCCD trùng)
- [ ] BD / TTV — TC-BD-05, 06, 09, 10 (hộ mới khi tách/chuyển đến), TC-TTV-05, 07, 09 (trạng thái TAM_VANG)
- [ ] KT — TC-KT-01 → 05 (ba cách tính), TC-KT-06 (hộ 0 đ), TC-KT-08 (rollback trùng kỳ), TC-KT-13 (sửa đơn giá phát sinh lại), TC-KT-17 → 20 (đóng/mở, trùng tên khi sửa)
- [ ] TP — TC-TP-02 → 07, TC-TP-11 → 14 (đồng thời)
- [ ] TKE — TC-TKE-01, 07 (nhất quán)
- [ ] PT / HD — TC-PT-06 (ngừng gửi ảnh hưởng phí), TC-HD-04 (trùng hộ–loại–kỳ)

## E. Dữ liệu và đóng gói

- [ ] Sau khi chạy kiểm thử, CSDL demo đã được nạp lại dữ liệu mẫu (bộ tích hợp tự làm ở cuối; nếu dừng giữa chừng thì nạp tay).
- [ ] Mật khẩu mặc định `admin123` / `ketoan123` đã được đổi nếu bản này dùng thật (README mục 6).
- [ ] Cập nhật `TEST_REPORT.md` (ngày, phiên bản, số đạt/trượt) và `BUG_REPORT.md` (trạng thái lỗi).

## F. Quyết định phát hành

- [ ] Không còn lỗi mức **Cao** ở trạng thái Mở, hoặc nhóm đã ghi nhận chấp nhận rủi ro.
- [ ] Trưởng nhóm kiểm thử (TV1) ký duyệt: ________
