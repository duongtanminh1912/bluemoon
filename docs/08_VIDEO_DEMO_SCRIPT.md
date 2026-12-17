# Kịch bản video demo BlueMoon (khoảng 8–10 phút)

**Chuẩn bị trước khi quay**

- Nạp lại dữ liệu mẫu (`01_schema.sql` rồi `02_du_lieu_mau.sql`) để số liệu khớp kịch bản.
- Đặt cửa sổ ứng dụng ở kích thước 1280×800. Tắt thông báo hệ điều hành.
- Mở sẵn: terminal ở thư mục dự án, MySQL đang chạy, IDE mở `KhoanThuService.java`.
- Công cụ quay: OBS Studio hoặc QuickTime (macOS). Có thu tiếng micro.

| # | Thời lượng | Người trình bày | Màn hình / thao tác | Lời thoại gợi ý |
|---|---|---|---|---|
| 1 | 0:00–0:40 | TV1 | Slide tiêu đề, sau đó mở README | Giới thiệu nhóm, bài toán thu phí chung cư BlueMoon, công nghệ Java Swing + MySQL, kiến trúc 3 lớp. |
| 2 | 0:40–1:20 | TV1 | `java -jar target/bluemoon.jar`, đăng nhập sai mật khẩu rồi đăng nhập `admin` | Mật khẩu băm PBKDF2, nhập sai thì báo lỗi, đăng nhập đúng vào màn hình chính có 9 tab. |
| 3 | 1:20–2:30 | TV2 | Tab **Hộ khẩu**: thêm căn hộ 1802, thêm hộ HK010, xem công nợ của hộ 0601 | Mỗi hộ gắn với một căn hộ trống. Bảng bên phải là công nợ còn lại của hộ đang chọn. |
| 4 | 2:30–3:30 | TV2 | Tab **Nhân khẩu**: thêm người vào HK010, ghi nhận biến động "Chuyển đi" | Biến động tự đổi trạng thái nhân khẩu, lưu lịch sử. |
| 5 | 3:30–4:15 | TV2 | Tab **Tạm trú / Tạm vắng**: đăng ký tạm vắng, quay lại tab Nhân khẩu thấy trạng thái "Tạm vắng", rồi kết thúc tạm vắng | Đăng ký và kết thúc tạm vắng tự cập nhật trạng thái nhân khẩu. |
| 6 | 4:15–5:00 | TV3 | Tab **Phương tiện**: đăng ký xe `29A1-77777` cho HK010, thử biển số sai, ngừng gửi một xe | Biển số được chuẩn hóa và kiểm tra định dạng. Xe ngừng gửi không bị tính phí gửi xe kỳ sau. |
| 7 | 5:00–6:15 | TV3 | Tab **Khoản thu**: tạo "Phí gửi xe máy" kỳ 2026-12 theo số lượng, 70.000đ/xe; mở chi tiết | Một thao tác sinh dòng phải thu cho mọi hộ đang ở, trong một transaction. Có ba cách tính tiền. Mở code `tinhSoTien` (10 giây). |
| 8 | 6:15–7:30 | TV4 | Tab **Thu phí**: chọn hộ 0601, thu một phần, thu nốt, xem biên lai, hủy một phiếu | Trạng thái chuyển Chưa nộp → Nộp một phần → Đã nộp đủ. Dùng `SELECT … FOR UPDATE` chống ghi đè. Hủy phiếu không xóa cứng. |
| 9 | 7:30–8:00 | TV4 | Tab **Điện nước**: nhập hóa đơn điện kỳ 2026-12, xem tổng theo loại | Hóa đơn thu hộ. Mỗi hộ, mỗi loại, mỗi kỳ chỉ có một hóa đơn. |
| 10 | 8:00–8:50 | TV4 | Tab **Thống kê**: chọn kỳ 2026-09, xem biểu đồ, danh sách hộ chưa nộp, xuất CSV và mở bằng Excel | Tỷ lệ hoàn thành; khoản tự nguyện hiện "—". File CSV có BOM UTF-8 nên mở bằng Excel không lỗi tiếng Việt. |
| 11 | 8:50–9:20 | TV1 | Đăng xuất, đăng nhập `ketoan`, tab **Tài khoản** bị khóa nút thêm/sửa | Phân quyền: chỉ trưởng ban quản lý được tài khoản. |
| 12 | 9:20–10:00 | TV1 | Terminal: chạy `KiemThuNghiepVu` và `KiemThuTichHop` | Kết quả kiểm thử tự động. Tổng kết và cảm ơn. |

**Sau khi quay**

- Cắt bỏ khoảng chờ. Chèn chú thích tên chức năng ở góc màn hình.
- Xuất MP4 1080p, tải lên Google Drive hoặc YouTube (chế độ không công khai), rồi dán link vào checklist mục 15.
