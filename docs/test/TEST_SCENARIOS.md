# Kịch bản kiểm thử end-to-end — BlueMoon

Ngày lập: 2026-12-17. Các kịch bản dưới đây dùng cho **kiểm thử hệ thống và chấp nhận**, thao tác qua giao diện Swing. Trước mỗi kịch bản, nạp lại CSDL:

```bash
cat database/01_schema.sql database/02_du_lieu_mau.sql \
  | docker exec -i bluemoon-mysql-test mysql -uroot -ptest --default-character-set=utf8mb4
```

**Trạng thái thực hiện qua giao diện: tất cả 5 kịch bản đều _Chưa chạy_.** Phần nghiệp vụ của từng bước đã được kiểm chứng ở tầng service bằng `KiemThuTichHop` (mã ca ghi ở cột cuối); kết quả đó không thay thế cho việc chạy thật trên giao diện.

---

## KB-01 — Hộ mới chuyển đến → tạo khoản thu → thu phí → thống kê

**Mục tiêu**: luồng nghiệp vụ chính của đề bài, từ lúc có hộ mới đến lúc số liệu xuất hiện trong báo cáo.
**Vai trò**: admin (Trưởng ban) tạo hộ và khoản thu; ketoan thu tiền.

| Bước | Thao tác | Dữ liệu | Kết quả mong đợi | Kiểm chứng service |
| --- | --- | --- | --- | --- |
| 1 | Đăng nhập admin | admin / admin123 | Vào màn hình chính | IT-AUTH-01 |
| 2 | Tab Hộ khẩu → Thêm hộ, chọn căn 1802 (căn trống duy nhất) | HK010, ngày lập hôm nay | Hộ xuất hiện; căn 1802 biến mất khỏi danh sách căn trống | IT-HK-07 |
| 3 | Tab Nhân khẩu → thêm 2 người vào HK010 | Nguyễn Văn Mới, CCCD 001090123456, Chủ hộ; con nhỏ không CCCD | Lưu được | IT-NK-08, IT-NK-09 |
| 4 | Sửa HK010, chọn chủ hộ | Nguyễn Văn Mới | Bảng hộ hiện tên chủ hộ, số nhân khẩu 2 | — |
| 5 | Thêm một người chuyển đến: ghi nhận CHUYEN_DEN, hộ mới HK010 | Người con nhỏ, hôm nay | Thiếu hộ mới thì bị chặn; chọn HK010 thì người đó thuộc HK010, trạng thái Thường trú. (Không áp dụng cho chủ hộ: hệ thống chặn chuyển chủ hộ) | IT-BD-06 |
| 6 | Tab Khoản thu → tạo “Phí dịch vụ” kỳ 2026-12, THEO_DIEN_TICH, 8.500 đ/m² | — | Thông báo phát sinh **10 hộ**; HK010 (85 m²) phải nộp 722.500 | IT-KT-01 |
| 7 | Đăng xuất, đăng nhập ketoan | ketoan / ketoan123 | — | — |
| 8 | Tab Thu phí → chọn HK010 → nộp 300.000 tiền mặt | — | Phiếu `PT202612-0001`, trạng thái Nộp một phần, còn nợ 422.500 | IT-TP-04 |
| 9 | Nộp tiếp 500.000 | — | Bị chặn “Số tiền vượt quá số còn nợ (422.500 đ)” | IT-TP-05 |
| 10 | Nộp 422.500 chuyển khoản; xem biên lai | — | Đã nộp đủ; biên lai ghi “Bốn trăm hai mươi hai nghìn năm trăm đồng” | IT-TP-06 |
| 11 | Tab Thống kê → kỳ 2026-12 | — | Phải thu = tổng khoản bước 6; đã thu 722.500; HK010 không có trong “hộ chưa nộp” | IT-TKE-10, IT-TKE-11 |
| 12 | Xuất CSV, mở bằng Excel | — | Có dòng TỔNG CỘNG, tiếng Việt đúng | IT-TKE-13 (phần Excel chưa chạy) |

## KB-02 — Sai sót thu tiền và huỷ phiếu

**Mục tiêu**: kế toán nhập nhầm, huỷ phiếu, số liệu tự điều chỉnh, vẫn giữ vết.

| Bước | Thao tác | Kết quả mong đợi | Kiểm chứng service |
| --- | --- | --- | --- |
| 1 | ketoan nộp 382.500 cho HK001 – Phí dịch vụ 2026-09 | HK001 Đã nộp đủ | IT-TP-06 |
| 2 | Phát hiện nhầm hộ → Huỷ phiếu, bỏ trống lý do | Bị chặn “Phải nhập lý do huỷ” | IT-TP-10 |
| 3 | Huỷ phiếu với lý do “Nhầm hộ” | Lịch sử hiện “Đã huỷ: Nhầm hộ” (lý do lưu ở cột `ly_do_huy`, có người huỷ và thời điểm); HK001 về Chưa nộp | IT-TP-11, IT-TP-14 |
| 4 | Huỷ lại phiếu đó | Bị chặn “đã bị huỷ” | IT-TP-12 |
| 5 | Thống kê kỳ 2026-09 | Đã thu trở về 4.426.250; biểu đồ tháng không tính phiếu huỷ | IT-TKE-10 |
| 6 | (Tuỳ chọn, hai máy) Hai kế toán cùng bấm Huỷ một phiếu | Chỉ một lần thành công | IT-TP-23 (vòng 1 trượt — BUG-02; vòng 2 đạt sau khi sửa) |

## KB-03 — Nhân khẩu đi vắng, chuyển đi, hộ chuyển đi

| Bước | Thao tác | Kết quả mong đợi | Kiểm chứng service |
| --- | --- | --- | --- |
| 1 | Tab Tạm trú / Tạm vắng → đăng ký tạm vắng cho Đỗ Thị Hạnh (HK003), 6 tháng | Trạng thái Tạm vắng; HK003 vẫn tính 2 nhân khẩu | IT-TTV-06 |
| 2 | Người đó về sớm → xoá bản ghi tạm vắng | Trạng thái về Thường trú | IT-TTV-10 (BUG-07 đã sửa, chờ commit) |
| 3 | Ghi nhận CHUYEN_DI cho Ngô Thị Lan (HK002) | Trạng thái Đã chuyển đi; HK002 còn 2 nhân khẩu | IT-BD-04 |
| 4 | Đổi HK008 sang “Đã chuyển đi” | Lưu được | IT-KT-14 |
| 5 | Tạo khoản cố định 10.000 kỳ 2026-12 | Phát sinh 8 hộ (không có HK008) | IT-KT-14 |
| 6 | Thử xoá HK008 | Bị chặn vì đã có lịch sử nộp tiền | IT-HK-10 |

## KB-04 — Phí gửi xe theo phương tiện (v2.0)

| Bước | Thao tác | Kết quả mong đợi | Kiểm chứng service |
| --- | --- | --- | --- |
| 1 | Tab Phương tiện → thêm xe máy cho HK004 nhập “ 29e5 - 56789 ” | Lưu thành `29E5-56789` | IT-PT-02 |
| 2 | Thêm lại “29a1-12345” cho HK005 | Bị chặn “đã được đăng ký” | IT-PT-03 |
| 3 | Ngừng gửi xe 29A1-12346 của HK002 từ hôm nay | Xe hiện ngày ngừng | IT-PT-11 |
| 4 | Tạo khoản “Phí gửi xe máy” THEO_SO_LUONG, XE_MAY, 70.000, kỳ 2026-12 | HK002 = 70.000 (1 xe); tổng dự kiến = số xe máy đang gửi × 70.000 | IT-PT-14 |
| 5 | Thống kê → hộ chưa nộp của khoản này | Chỉ các hộ có xe (hộ không xe không được phát sinh) | IT-KT-07 (vòng 1 trượt — BUG-05; vòng 2 đạt) |

## KB-05 — Hoá đơn điện nước và phân quyền

| Bước | Thao tác | Kết quả mong đợi | Kiểm chứng service |
| --- | --- | --- | --- |
| 1 | Tab Điện nước, lọc kỳ 2026-10 | 9 hoá đơn; tổng điện 4.537.500, nước 441.000, internet 550.000 | IT-HD-01, IT-HD-03 |
| 2 | Thêm hoá đơn điện HK004 kỳ 2026-12, 450.000 | Lưu; kỳ 2026-12 lên đầu danh sách | IT-HD-05 |
| 3 | Thêm lại hoá đơn điện HK004 kỳ 2026-12 | Bị chặn, gợi ý sửa hoá đơn cũ | IT-HD-06 |
| 4 | Đăng nhập ketoan, mở tab Tài khoản | Chỉ xem, không có nút Thêm/Sửa/Đặt lại | — (GUI, chưa chạy) |
| 5 | admin khoá tài khoản ketoan, ketoan đăng nhập lại | Báo tài khoản bị khoá | IT-TK-09 |
| 6 | admin thử khoá chính mình (Trưởng ban duy nhất) | Bị chặn | IT-TK-07 |
| 7 | admin vào tab Khoản thu, bấm “Đóng” khoản Phí dịch vụ 2026-09; ketoan thử thu tiền khoản đó | Bị chặn “đã đóng”; sau “Mở lại” thì thu được | IT-BS-01..04 |
