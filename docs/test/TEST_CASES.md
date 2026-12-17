# Ca kiểm thử — BlueMoon

Ngày cập nhật: 2026-12-17.

## Quy ước

- **ID**: `TC-<MODULE>-NN`. Module: AUTH, TK, HK, NK, BD, TTV, KT, TP, TKE, PT, HD.
- **Trạng thái**:
  - `Đạt (tự động)` / `Trượt (tự động)`: ca đã được kiểm chứng bằng bộ kiểm thử tích hợp `KiemThuTichHop` (gọi tầng service trên MySQL 8.4 thật) ngày 2026-12-17 trên working tree. Trạng thái ghi theo **vòng 2** (sau đợt sửa lỗi, 272/0); với ca từng trượt, cột “Kết quả thực tế” ghi cả kết quả vòng 1 (250/11) để giữ lịch sử. Cột “Kết quả thực tế” ghi mã ca tự động (`IT-…`). Lưu ý: kiểm thử tự động xác nhận **nghiệp vụ ở tầng service**, không xác nhận phần hiển thị giao diện.
  - `Chưa chạy`: ca giao diện (GUI) thủ công chưa có ai thực hiện. **Không** được ghi Đạt khi chưa chạy thật.
- Dữ liệu tham chiếu là dữ liệu mẫu trong `database/02_du_lieu_mau.sql` (xem `TEST_DATA.md`).
- Tài khoản mẫu: `admin/admin123` (Trưởng ban), `ketoan/ketoan123` (Kế toán).

---

## 1. AUTH — Đăng nhập, đổi mật khẩu

| ID | Mô tả | Tiền điều kiện | Bước | Dữ liệu | Kết quả mong đợi | Kết quả thực tế | Trạng thái |
| --- | --- | --- | --- | --- | --- | --- | --- |
| TC-AUTH-01 | Đăng nhập đúng | CSDL có dữ liệu mẫu | Nhập tên, mật khẩu, bấm Đăng nhập | admin / admin123 | Vào màn hình chính, vai trò Trưởng ban | IT-AUTH-01 đạt (service) | Đạt (tự động) |
| TC-AUTH-02 | Sai mật khẩu | Như trên | Nhập sai mật khẩu | admin / saimatkhau | Báo “Tên đăng nhập hoặc mật khẩu không đúng”, không vào hệ thống | IT-AUTH-02 đạt | Đạt (tự động) |
| TC-AUTH-03 | Tên đăng nhập không tồn tại | Như trên | Nhập tên không có | khongtontai / admin123 | Cùng thông báo gộp chung như TC-AUTH-02 (không lộ tài khoản nào tồn tại) | IT-AUTH-03 đạt | Đạt (tự động) |
| TC-AUTH-04 | Bỏ trống trường | Như trên | Để trống tên hoặc mật khẩu | "" | Báo “Chưa nhập tên đăng nhập” / “Chưa nhập mật khẩu” | IT-AUTH-04, IT-AUTH-05 đạt | Đạt (tự động) |
| TC-AUTH-05 | Tên có khoảng trắng đầu/cuối | Như trên | Nhập tên có dấu cách | "␣␣ketoan␣" / ketoan123 | Đăng nhập được (tên được cắt khoảng trắng) | IT-AUTH-06 đạt | Đạt (tự động) |
| TC-AUTH-06 | Tài khoản bị khoá | `ketoan` có `trang_thai = 0` | Đăng nhập | ketoan / ketoan123 | Báo “Tài khoản đã bị khoá…” | IT-AUTH-07 đạt | Đạt (tự động) |
| TC-AUTH-07 | Đổi mật khẩu — mật khẩu cũ sai | Đã đăng nhập ketoan | Mở Đổi mật khẩu, nhập cũ sai | cũ: sai | Báo “Mật khẩu cũ không đúng” | IT-AUTH-09 đạt | Đạt (tự động) |
| TC-AUTH-08 | Đổi mật khẩu — mới < 8 ký tự / không khớp / trùng cũ | Đã đăng nhập | Nhập lần lượt các bộ dữ liệu | ngan; matkhaumoi1≠matkhaumoi2; ketoan123 | Báo lỗi tương ứng, không đổi | IT-AUTH-10, 11, 12 đạt | Đạt (tự động) |
| TC-AUTH-09 | Đổi mật khẩu hợp lệ | Đã đăng nhập ketoan | Đổi, đăng xuất, đăng nhập lại | ketoan123 → matkhaumoi1 | Mật khẩu cũ bị từ chối, mật khẩu mới vào được; CSDL lưu chuỗi `pbkdf2$…` | IT-AUTH-13, IT-AUTH-14 đạt | Đạt (tự động) |
| TC-AUTH-10 | Đổi mật khẩu khi chưa đăng nhập | Không có phiên | Gọi đổi mật khẩu | — | Bị chặn “Chưa đăng nhập” | IT-AUTH-08 đạt | Đạt (tự động) |
| TC-AUTH-11 | GUI: màn hình đăng nhập báo lỗi kết nối CSDL | Tắt MySQL hoặc sai mật khẩu trong `db.properties` | Mở ứng dụng | — | Thông báo lỗi kết nối rõ ràng, không treo | — | Chưa chạy |
| TC-AUTH-12 | GUI: phím Enter để đăng nhập, ô mật khẩu che ký tự | Màn hình đăng nhập | Gõ mật khẩu, nhấn Enter | admin / admin123 | Ký tự hiển thị dạng chấm; Enter tương đương bấm nút | — | Chưa chạy |
| TC-AUTH-13 | GUI: đăng xuất | Đã đăng nhập | Bấm Đăng xuất | — | Quay về màn hình đăng nhập, phiên bị xoá | — | Chưa chạy |

## 2. TK — Quản lý tài khoản

| ID | Mô tả | Tiền điều kiện | Bước | Dữ liệu | Kết quả mong đợi | Kết quả thực tế | Trạng thái |
| --- | --- | --- | --- | --- | --- | --- | --- |
| TC-TK-01 | Thêm tài khoản hợp lệ | Đăng nhập admin | Tab Tài khoản → Thêm | thuquy / Phạm Thu Quỹ / 0901234567 / quy@bluemoon.vn / thuquy123 | Lưu thành công, danh sách có 3 tài khoản, đăng nhập được | IT-TK-01, IT-TK-06 đạt | Đạt (tự động) |
| TC-TK-02 | Trùng tên đăng nhập | Như trên | Thêm tài khoản tên `admin` | admin | Báo “Tên đăng nhập đã tồn tại…” | IT-TK-02 đạt | Đạt (tự động) |
| TC-TK-03 | Kiểm tra hợp lệ thông tin | Như trên | Nhập tên 2 ký tự / email sai / SĐT sai | ab; khong-phai-email; 12345 | Báo lỗi tương ứng | IT-TK-03, 04, 05 đạt | Đạt (tự động) |
| TC-TK-04 | Không khoá Trưởng ban duy nhất | Chỉ admin là Trưởng ban | Sửa admin, bỏ chọn Hoạt động | — | Báo “Đây là Trưởng ban duy nhất…” | IT-TK-07 đạt | Đạt (tự động) |
| TC-TK-05 | Không hạ cấp Trưởng ban duy nhất | Như trên | Đổi vai trò admin sang Kế toán | — | Bị chặn như TC-TK-04 | IT-TK-08 đạt | Đạt (tự động) |
| TC-TK-06 | Khoá tài khoản kế toán | Đăng nhập admin | Sửa ketoan, bỏ Hoạt động | — | Lưu được; ketoan không đăng nhập được nữa | IT-TK-09 đạt | Đạt (tự động) |
| TC-TK-07 | Kế toán không được đặt lại mật khẩu | Đăng nhập tài khoản Kế toán | Gọi đặt lại mật khẩu | — | Bị chặn “Chỉ Trưởng ban…” | IT-TK-10 đạt | Đạt (tự động) |
| TC-TK-08 | Trưởng ban đặt lại mật khẩu | Đăng nhập admin | Chọn tài khoản → Đặt lại mật khẩu | datlai1234 | Tài khoản đăng nhập được bằng mật khẩu mới | IT-TK-11 đạt | Đạt (tự động) |
| TC-TK-11 | Kế toán tạo tài khoản Trưởng ban qua tầng service | Đăng nhập tài khoản Kế toán | Gọi `AuthService.dangKy` với vai trò TRUONG_BAN | hacker1 | Bị chặn (chỉ Trưởng ban được tạo tài khoản) | Vòng 1: IT-TK-12 trượt (tạo được). Vòng 2: IT-TK-12 đạt | Đạt (tự động) — BUG-09 đã sửa, chờ commit |
| TC-TK-12 | Kế toán tự nâng vai trò | Đăng nhập tài khoản Kế toán | Gọi `AuthService.capNhat` đổi vai trò của chính mình | TRUONG_BAN | Bị chặn | Vòng 1: IT-TK-13 trượt (lưu được). Vòng 2: IT-TK-13 đạt | Đạt (tự động) — BUG-09 đã sửa, chờ commit |
| TC-TK-09 | GUI: Kế toán chỉ xem tab Tài khoản | Đăng nhập ketoan | Mở tab Tài khoản | — | Nút Thêm/Sửa/Đặt lại mật khẩu bị ẩn hoặc vô hiệu | — | Chưa chạy |
| TC-TK-10 | GUI: bảng tài khoản hiển thị đúng cột, vai trò tiếng Việt | Đăng nhập admin | Mở tab | — | Hiển thị tên, họ tên, vai trò, trạng thái đúng dữ liệu mẫu | — | Chưa chạy |

## 3. HK — Hộ khẩu và căn hộ

| ID | Mô tả | Tiền điều kiện | Bước | Dữ liệu | Kết quả mong đợi | Kết quả thực tế | Trạng thái |
| --- | --- | --- | --- | --- | --- | --- | --- |
| TC-HK-01 | Danh sách hộ | Dữ liệu mẫu | Mở tab Hộ khẩu | — | 9 hộ | IT-HK-01 đạt | Đạt (tự động) |
| TC-HK-02 | Tìm kiếm hộ | Như trên | Gõ từ khoá | 1201; Trịnh; HK00 | Lần lượt 1, 1, 9 kết quả | IT-HK-02 đạt | Đạt (tự động) |
| TC-HK-03 | Thêm hộ thiếu thông tin / ngày lập tương lai / trùng mã | Như trên | Thêm hộ | mã rỗng; chưa chọn căn hộ; ngày mai; HK001 | Báo lỗi tương ứng, không lưu | IT-HK-03 → 06 đạt | Đạt (tự động) |
| TC-HK-04 | Thêm hộ hợp lệ | Căn 1802 đang TRONG | Thêm hộ HK010, căn 1802 | HK010 / 1802 / hôm nay | Lưu được; căn 1802 chuyển DANG_O | IT-HK-07 đạt | Đạt (tự động) |
| TC-HK-05 | Sửa mã hộ | Có hộ HK010 | Sửa mã thành HK002 rồi HK010A | — | HK002 bị chặn (trùng); HK010A lưu được | IT-HK-08, 09 đạt | Đạt (tự động) |
| TC-HK-06 | Xoá hộ đã có phiếu thu | HK002 có phiếu | Xoá HK002 | — | Bị chặn “đã có lịch sử nộp tiền…” | IT-HK-10 đạt | Đạt (tự động) |
| TC-HK-07 | Xoá hộ còn nhân khẩu | Hộ mới có 1 nhân khẩu, chưa có giao dịch | Xoá hộ | — | Bị chặn “còn 1 nhân khẩu…” | IT-HK-11 đạt | Đạt (tự động) |
| TC-HK-08 | Xoá hộ trống | Hộ mới, không nhân khẩu, không công nợ | Xoá hộ | — | Xoá được; căn hộ trở về TRONG | Vòng 1: IT-HK-12 trượt (căn vẫn DANG_O). Vòng 2: IT-HK-12 đạt | Đạt (tự động) — BUG-06 đã sửa, chờ commit |
| TC-HK-09 | Xoá hộ chưa nộp tiền nhưng đã có dòng phải thu | Hộ mới + đã tạo 1 khoản bắt buộc | Xoá hộ | — | Báo lỗi nghiệp vụ “đã có khoản phải thu…”, hộ vẫn còn | HEAD: lỗi SQL khoá ngoại; vòng 1 và 2: IT-HK-13 đạt | Đạt (tự động) — BUG-04 đã sửa, chờ commit |
| TC-HK-10 | Thêm căn hộ: tầng ngoài 1–30, diện tích ≤ 0 | — | Thêm căn hộ | tầng 31; diện tích 0 | Báo lỗi tương ứng | IT-HK-14 đạt | Đạt (tự động) |
| TC-HK-11 | Thêm căn hộ trùng số | Có căn 0601 | Thêm căn 0601 | 0601 | Báo “Căn hộ 0601 đã tồn tại” | HEAD: lỗi SQL Duplicate; vòng 1 và 2: IT-HK-15 đạt | Đạt (tự động) — BUG-08 đã sửa, chờ commit |
| TC-HK-12 | Thêm căn hộ hợp lệ | — | Thêm căn 2001 tầng 20, 88,8 m² | 2001 / 20 / 88.8 | Lưu được, trạng thái TRONG, có trong danh sách căn trống | IT-HK-16 đạt | Đạt (tự động) |
| TC-HK-16 | Một người làm chủ hộ của hai hộ | Người id 1 là chủ hộ HK001 | Sửa HK002, chọn chủ hộ là người id 1 | chu_ho_id = 1 | Bị chặn | Vòng 1: IT-HK-17 trượt (lưu được). Vòng 2: IT-HK-17 đạt | Đạt (tự động) — BUG-10 đã sửa, chờ commit |
| TC-HK-13 | GUI: hộp thoại thêm hộ chỉ liệt kê căn hộ trống | Có căn TRONG | Bấm Thêm hộ | — | Combobox chỉ có căn TRONG | — | Chưa chạy |
| TC-HK-14 | GUI: xem nhân khẩu và công nợ của hộ | Chọn HK002 | Mở chi tiết hộ | — | 3 nhân khẩu; tab Công nợ hiển thị đúng khoản còn nợ | — | Chưa chạy |
| TC-HK-15 | GUI: thông báo lỗi khi xoá hộ bị chặn | Chọn HK002 | Bấm Xoá → Có | — | Hộp thoại cảnh báo (màu vàng), nội dung tiếng Việt có dấu | — | Chưa chạy |

## 4. NK — Nhân khẩu

| ID | Mô tả | Tiền điều kiện | Bước | Dữ liệu | Kết quả mong đợi | Kết quả thực tế | Trạng thái |
| --- | --- | --- | --- | --- | --- | --- | --- |
| TC-NK-01 | Danh sách / tìm kiếm | Dữ liệu mẫu | Mở tab Nhân khẩu, tìm theo CCCD | 001085002345 | 15 nhân khẩu; tìm ra 1 người | IT-NK-01, 02 đạt | Đạt (tự động) |
| TC-NK-02 | Nhân khẩu của một hộ | Như trên | Xem HK002 | — | 3 người | IT-NK-03 đạt | Đạt (tự động) |
| TC-NK-03 | Thiếu họ tên | — | Thêm nhân khẩu | họ tên rỗng | Báo “Chưa nhập họ tên” | IT-NK-04 đạt | Đạt (tự động) |
| TC-NK-04 | CCCD sai định dạng | — | Thêm | 00120000000 (11 số); 00120000000A | Báo “CCCD phải gồm đúng 12 chữ số” | IT-NK-05 đạt | Đạt (tự động) |
| TC-NK-05 | CCCD trùng | — | Thêm | 001078001234 | Báo “Số CCCD đã tồn tại” | IT-NK-06 đạt | Đạt (tự động) |
| TC-NK-06 | Ngày sinh tương lai | — | Thêm | hôm nay + 3 ngày | Báo lỗi | IT-NK-07 đạt | Đạt (tự động) |
| TC-NK-07 | Thêm hợp lệ, tiếng Việt có dấu | — | Thêm vào HK007 | Đặng Thị Hoa / 001200000001 | Lưu được, họ tên đúng dấu trong CSDL | IT-NK-08 đạt | Đạt (tự động) |
| TC-NK-08 | Trẻ em không có CCCD | — | Thêm 3 người CCCD null/rỗng | "", null | Lưu được (CCCD lưu NULL, không trùng UNIQUE) | IT-NK-09 đạt | Đạt (tự động) |
| TC-NK-09 | Sửa nhân khẩu | Có nhân khẩu vừa thêm | Sửa SĐT; sửa CCCD thành của người khác | 0988000111; 001078001234 | Sửa SĐT được; CCCD trùng bị chặn | IT-NK-10, 11 đạt | Đạt (tự động) |
| TC-NK-10 | Xoá chủ hộ | Người id 12 là chủ hộ HK007 | Xoá | — | Bị chặn “đang là chủ hộ” | IT-NK-12 đạt | Đạt (tự động) |
| TC-NK-11 | Xoá nhân khẩu thường | — | Xoá người vừa thêm | — | Xoá khỏi CSDL | IT-NK-13 đạt | Đạt (tự động) |
| TC-NK-12 | GUI: chọn ngày sinh, giới tính, quan hệ chủ hộ | Mở hộp thoại thêm | Nhập đầy đủ | — | Các trường hiển thị/chọn được, lưu đúng | — | Chưa chạy |

## 5. BD — Biến động nhân khẩu

| ID | Mô tả | Tiền điều kiện | Bước | Dữ liệu | Kết quả mong đợi | Kết quả thực tế | Trạng thái |
| --- | --- | --- | --- | --- | --- | --- | --- |
| TC-BD-01 | Lịch sử biến động mẫu | Dữ liệu mẫu | Mở danh sách biến động | — | 3 bản ghi | IT-BD-01 đạt | Đạt (tự động) |
| TC-BD-02 | Thiếu ngày / ngày tương lai | — | Ghi nhận biến động | null; ngày mai | Báo lỗi, không lưu bản ghi | IT-BD-02, 03 đạt | Đạt (tự động) |
| TC-BD-03 | Chuyển đi | Ngô Thị Lan (id 3) THUONG_TRU | Ghi nhận CHUYEN_DI | hôm nay | Trạng thái → DA_CHUYEN_DI; số nhân khẩu HK002 còn 2 | IT-BD-04 đạt | Đạt (tự động) |
| TC-BD-04 | Qua đời | Mai Thị Ngọc (id 15) | Ghi nhận TU | hôm nay | Trạng thái → DA_MAT | IT-BD-05 đạt | Đạt (tự động) |
| TC-BD-05 | Chuyển đến | Người id 3 đang DA_CHUYEN_DI | Ghi nhận CHUYEN_DEN | hôm nay; hộ mới | Thiếu hộ mới: bị chặn. Có hộ mới (DANG_O): trạng thái → THUONG_TRU, chuyển sang hộ mới | Vòng 2: IT-BD-06 đạt (thiếu hộ mới bị chặn; có hộ mới → THUONG_TRU) | Đạt (tự động) |
| TC-BD-06 | Tách hộ | Người id 4 | Ghi nhận TACH_HO | hộ mới: không chọn; HK002; HK005 | Thiếu hộ mới / tách vào chính hộ đang ở / tách chủ hộ: bị chặn. Hợp lệ: vẫn THUONG_TRU | Vòng 2: IT-BD-07 đạt | Đạt (tự động) |
| TC-BD-07 | Lịch sử theo người | Sau TC-BD-03, 05 | Xem lịch sử người id 3 | — | 2 bản ghi | IT-BD-08 đạt | Đạt (tự động) |
| TC-BD-09 | Tách hộ đổi hộ khẩu của người | Người id 4 thuộc HK002 | Ghi nhận TACH_HO, hộ cũ HK002, hộ mới HK005 | — | `nhan_khau.ho_khau_id` = 5 | Vòng 1: IT-BD-09 trượt (vẫn 2). Vòng 2: IT-BD-09 đạt | Đạt (tự động) — BUG-11 đã sửa, chờ commit |
| TC-BD-10 | Biến động trỏ tới hộ không tồn tại | — | Ghi nhận CHUYEN_DEN với hộ mới id 99999 | — | Bị chặn | Vòng 1: IT-BD-10 trượt (lưu được). Vòng 2: IT-BD-10 đạt | Đạt (tự động) — BUG-12 đã sửa, chờ commit |
| TC-BD-08 | GUI: hộp thoại biến động hiển thị loại tiếng Việt | — | Mở hộp thoại | — | “Chuyển đến, Chuyển đi, Sinh, Tử, Tách hộ” | — | Chưa chạy |

## 6. TTV — Tạm trú / tạm vắng

| ID | Mô tả | Tiền điều kiện | Bước | Dữ liệu | Kết quả mong đợi | Kết quả thực tế | Trạng thái |
| --- | --- | --- | --- | --- | --- | --- | --- |
| TC-TTV-01 | Danh sách mẫu | Dữ liệu mẫu | Mở tab Tạm trú / Tạm vắng | — | 2 tạm trú, 1 tạm vắng | IT-TTV-01 đạt | Đạt (tự động) |
| TC-TTV-02 | Thêm tạm trú hợp lệ | — | Thêm tạm trú cho HK003 | Hồ Văn Khách, 3 tháng | Lưu được, danh sách 3 bản ghi | IT-TTV-02 đạt | Đạt (tự động) |
| TC-TTV-03 | Tạm trú: đến ngày trước từ ngày / thiếu họ tên | — | Thêm | đến = từ − 1; họ tên " " | Báo lỗi tương ứng | IT-TTV-03, 04 đạt | Đạt (tự động) |
| TC-TTV-04 | Xoá tạm trú | Có bản ghi vừa thêm | Xoá | — | Còn 2 bản ghi | IT-TTV-05 đạt | Đạt (tự động) |
| TC-TTV-05 | Đăng ký tạm vắng | Đỗ Thị Hạnh (id 6) THUONG_TRU | Thêm tạm vắng 6 tháng | Đà Nẵng, Công tác | Trạng thái → TAM_VANG; vẫn tính vào số nhân khẩu của hộ | IT-TTV-06 đạt | Đạt (tự động) |
| TC-TTV-06 | Tạm vắng: chưa chọn nhân khẩu / khoảng ngày sai | — | Thêm | — | Báo lỗi; trạng thái người khác không bị đổi | IT-TTV-07, 08 đạt | Đạt (tự động) |
| TC-TTV-07 | Xoá tạm vắng | Có bản ghi TC-TTV-05 | Xoá | — | Bản ghi bị xoá; trạng thái nhân khẩu trở về THUONG_TRU | HEAD: IT-TTV-10 trượt; vòng 1 và 2: IT-TTV-09, 10 đạt | Đạt (tự động) — BUG-07 đã sửa, chờ commit |
| TC-TTV-09 | Tạm vắng chỉ cho người thường trú | Nhân khẩu không ở trạng thái THUONG_TRU (ví dụ đang TAM_VANG/đã chuyển đi) | Đăng ký tạm vắng | — | Bị chặn, thông báo nêu yêu cầu “thường trú” | Vòng 2: IT-BS-06 đạt | Đạt (tự động) |
| TC-TTV-08 | GUI: tab Tạm trú / Tạm vắng, hộp thoại thêm | — | Thêm/xoá qua giao diện | — | Bảng cập nhật ngay sau thao tác | — | Chưa chạy |

## 7. KT — Khoản thu

| ID | Mô tả | Tiền điều kiện | Bước | Dữ liệu | Kết quả mong đợi | Kết quả thực tế | Trạng thái |
| --- | --- | --- | --- | --- | --- | --- | --- |
| TC-KT-01 | Tạo khoản THEO_DIEN_TICH | 9 hộ đang ở | Tạo khoản bắt buộc | Phí dịch vụ, 10.000 đ/m², kỳ 2026-12 | Sinh 9 dòng `phai_thu`; căn 1203 = 683.300; tổng = 8.063.300 | IT-KT-01 đạt | Đạt (tự động) |
| TC-KT-02 | Làm tròn về đồng | — | Tạo khoản đơn giá lẻ | 1.234,5 đ/m² | 68,33 × 1.234,5 = 84.353 | IT-KT-02 đạt | Đạt (tự động) |
| TC-KT-03 | Tạo khoản SO_TIEN_CO_DINH | — | Tạo | 50.000 đ/hộ | 9 dòng × 50.000; tổng 450.000 | IT-KT-03 đạt | Đạt (tự động) |
| TC-KT-04 | Tạo khoản THEO_SO_LUONG xe máy | Dữ liệu mẫu có 5 xe máy đang gửi + 1 xe đã ngừng | Tạo | 70.000 đ/xe máy | HK002 = 140.000; xe đã ngừng không tính; tổng 350.000 | IT-KT-04, 05 đạt | Đạt (tự động) |
| TC-KT-05 | Tạo khoản THEO_SO_LUONG ô tô | 2 ô tô | Tạo | 1.200.000 đ/ô tô | Tổng 2.400.000 | IT-KT-06 đạt | Đạt (tự động) |
| TC-KT-06 | Hộ không có xe trong khoản gửi xe | Sau TC-KT-04 | Xem “hộ chưa nộp” của khoản | — | Hộ phải nộp 0 đ không có dòng phải thu, không bị liệt kê là chưa nộp | Vòng 1: IT-KT-07 trượt (5 hộ 0 đ bị liệt kê). Vòng 2: IT-KT-07 đạt (hộ 0 đ không được phát sinh) | Đạt (tự động) — BUG-05 đã sửa, chờ commit |
| TC-KT-07 | Khoản tự nguyện | — | Tạo khoản TU_NGUYEN | Quỹ khuyến học | Không sinh dòng `phai_thu` nào | IT-KT-08 đạt | Đạt (tự động) |
| TC-KT-08 | Trùng tên trong cùng kỳ | Có “Phí dịch vụ” kỳ 2026-09 | Tạo lại | Phí dịch vụ / 2026-09 | Bị chặn; không có bản ghi thừa (rollback) | IT-KT-09 đạt | Đạt (tự động) |
| TC-KT-09 | Cùng tên khác kỳ | — | Tạo | Phí dịch vụ / 2026-10 | Cho phép | IT-KT-10 đạt | Đạt (tự động) |
| TC-KT-10 | Kiểm tra hợp lệ | — | Tạo | bắt buộc đơn giá 0; hạn nộp < ngày bắt đầu; theo số lượng chưa chọn loại xe | Báo lỗi tương ứng | IT-KT-11, 12, 13 đạt | Đạt (tự động) |
| TC-KT-11 | Hộ đã chuyển đi không bị phát sinh | HK008 → DA_CHUYEN_DI | Tạo khoản cố định | — | 8 dòng | IT-KT-14 đạt | Đạt (tự động) |
| TC-KT-12 | Sửa / xoá khoản đã có phiếu | Khoản 1 có phiếu | Sửa, xoá | — | Bị chặn | IT-KT-15, 16 đạt | Đạt (tự động) |
| TC-KT-13 | Sửa đơn giá khoản chưa có phiếu | Khoản cố định 50.000 vừa tạo | Đổi đơn giá 60.000 | 60.000 | Lưu được và số phải nộp của các hộ cập nhật 60.000 | Vòng 1: IT-KT-18 trượt (`phai_thu` vẫn 50.000). Vòng 2: IT-KT-17, 18 đạt | Đạt (tự động) — BUG-03 đã sửa, chờ commit |
| TC-KT-14 | Xoá khoản chưa có phiếu | — | Xoá | — | Xoá khoản và các dòng `phai_thu` (cascade) | IT-KT-19 đạt | Đạt (tự động) |
| TC-KT-17 | Đóng khoản thu | Khoản 1 đang DANG_THU | Đóng khoản; thử nộp tiền vào khoản đó | — | Trạng thái DA_DONG; nộp tiền bị chặn “đã đóng” | Vòng 2: IT-BS-01, 02 đạt | Đạt (tự động) |
| TC-KT-18 | Đóng khoản tự nguyện, mở lại khoản | Khoản 3 (tự nguyện), khoản 1 đã đóng | Đóng khoản 3, ghi nhận đóng góp; mở lại khoản 1, nộp tiền | — | Đóng góp vào khoản đã đóng bị chặn; sau khi mở lại thì nộp được | Vòng 2: IT-BS-03, 04 đạt | Đạt (tự động) |
| TC-KT-20 | Sửa khoản thu thành tên đã có trong cùng kỳ | Hai khoản khác tên cùng kỳ, chưa có phiếu | Sửa tên khoản B thành tên khoản A | — | Bị chặn “đã có khoản thu…” | Vòng 2: IT-BS-05 đạt | Đạt (tự động) |
| TC-KT-15 | GUI: hộp thoại khoản thu ẩn/hiện ô “loại xe” theo cách tính | — | Đổi cách tính | — | Ô loại xe chỉ bật khi THEO_SO_LUONG | — | Chưa chạy |
| TC-KT-16 | GUI: thông báo sau khi tạo khoản | — | Tạo khoản bắt buộc | — | Hiện số hộ phát sinh và tổng dự kiến | — | Chưa chạy |
| TC-KT-19 | GUI: nút “Đóng / Mở lại” trong tab Khoản thu | Có khoản DANG_THU | Chọn khoản, bấm Đóng rồi Mở lại | — | Cột trạng thái đổi tương ứng; khoản đã đóng không còn trong danh sách thu phí | — | Chưa chạy |

## 8. TP — Thu phí

| ID | Mô tả | Tiền điều kiện | Bước | Dữ liệu | Kết quả mong đợi | Kết quả thực tế | Trạng thái |
| --- | --- | --- | --- | --- | --- | --- | --- |
| TC-TP-01 | Số tiền ≤ 0 / ngày tương lai / khoản không tồn tại | Đăng nhập ketoan | Ghi nhận nộp | 0; −1; ngày mai; id 99999 | Báo lỗi tương ứng | IT-TP-01, 02, 03 đạt | Đạt (tự động) |
| TC-TP-02 | Nộp một phần | HK001 nợ phí dịch vụ 09: 382.500 | Nộp 100.000 | 100.000 | Phiếu `PT202612-0001`; trạng thái NOP_MOT_PHAN; người thu = ketoan | IT-TP-04 đạt | Đạt (tự động) |
| TC-TP-03 | Nộp vượt số còn nợ | Còn nợ 282.500 | Nộp 282.501 | — | Bị chặn “vượt quá”; không sinh phiếu; số đã nộp không đổi | IT-TP-05 đạt | Đạt (tự động) |
| TC-TP-04 | Nộp đủ | Còn nợ 282.500 | Nộp 282.500 | chuyển khoản | Phiếu `…-0002`; DA_NOP_DU; nộp thêm bị chặn “đã nộp đủ” | IT-TP-06, 07 đạt | Đạt (tự động) |
| TC-TP-05 | Mã phiếu theo tháng của ngày nộp | Có 10 phiếu tháng 09 | Nộp với ngày 25/09/2026 | — | `PT202609-0011` | IT-TP-08 đạt | Đạt (tự động) |
| TC-TP-06 | Công nợ và lịch sử của hộ | Sau TC-TP-04 | Xem HK001 | — | Còn 1 khoản nợ; 3 phiếu | IT-TP-09 đạt | Đạt (tự động) |
| TC-TP-07 | Huỷ phiếu | Có phiếu 282.500 | Huỷ, nhập lý do | “Nhập nhầm số tiền” | `da_huy = 1`; lý do lưu ở cột `ly_do_huy`, có `nguoi_huy_id` và `ngay_huy`; số đã nộp trừ lại; trạng thái tính lại; huỷ lần 2 bị chặn; thiếu lý do bị chặn | Vòng 2: IT-TP-10 → 14 đạt | Đạt (tự động) |
| TC-TP-08 | Đóng góp tự nguyện | Khoản 3 (Quỹ vì người nghèo) | Ghi nhận 150.000 cho HK001; huỷ | — | Phiếu không gắn `phai_thu`; số tiền 0 bị chặn; huỷ được | IT-TP-15, 16, 17 đạt | Đạt (tự động) |
| TC-TP-09 | Sổ quỹ theo khoảng ngày | — | Xem sổ quỹ tháng 12 | 01/12 → hôm nay | Liệt kê đúng số phiếu (kể cả đã huỷ) | IT-TP-18 đạt | Đạt (tự động) |
| TC-TP-10 | Thu tiền khi chưa đăng nhập | Không có phiên | Ghi nhận nộp | — | Bị chặn | IT-TP-19 đạt | Đạt (tự động) |
| TC-TP-11 | Hai máy cùng nộp cho một khoản | 2 luồng cùng lúc | Mỗi luồng nộp 100.000 vào phai_thu 5 | — | Cả hai thành công, số đã nộp = 200.000, mã phiếu khác nhau | IT-TP-20 đạt | Đạt (tự động) |
| TC-TP-12 | Hai máy cùng nộp vượt tổng nợ | Còn nợ 476.000 | Mỗi luồng nộp 300.000 | — | Đúng 1 lần thành công, 1 lần bị chặn “vượt quá” | IT-TP-21 đạt | Đạt (tự động) |
| TC-TP-13 | Hai máy thu tiền hai hộ khác nhau cùng lúc | 2 luồng, 5 vòng | Mỗi luồng nộp 1.000 cho một hộ khác nhau | — | Tất cả thành công, không trùng mã phiếu | Vòng 1: IT-TP-22 có 5/10 lần lỗi `Duplicate entry … ma_phieu`. Vòng 2: IT-TP-22 đạt 10/10 | Đạt (tự động) — BUG-01 đã sửa, chờ commit |
| TC-TP-14 | Hai máy cùng huỷ một phiếu | Phiếu 50.000 trên khoản đã nộp 250.000 | 2 luồng huỷ cùng lúc | — | Chỉ 1 lần thành công; số đã nộp = 200.000 | Vòng 1: IT-TP-23 cả 2 lần thành công, còn 150.000. Vòng 2: IT-TP-23 đạt (1 lần thành công, 1 lần “đã bị huỷ”, còn 200.000) | Đạt (tự động) — BUG-02 đã sửa, chờ commit |
| TC-TP-15 | GUI: biên lai và in | Có phiếu | Bấm Xem biên lai, In | — | Biên lai có số tiền bằng chữ đúng, in qua máy in hệ thống | — | Chưa chạy |
| TC-TP-16 | GUI: ô nhập số tiền chấp nhận “1.000.000”, “1,000,000” | Hộp thoại thu tiền | Gõ số tiền | — | Đọc đúng 1.000.000 | (Hàm đọc tiền đã có ca unit trong KiemThuNghiepVu) | Chưa chạy |
| TC-TP-17 | GUI: danh sách khoản còn nợ chỉ hiện khoản chưa đủ | Chọn HK004 | Mở tab Thu phí | — | Hiện Phí dịch vụ (còn 278.000) và Phí quản lý | — | Chưa chạy |
| TC-TP-18 | GUI: phiếu đã huỷ hiển thị lý do | Có phiếu đã huỷ | Xem lịch sử nộp của hộ | — | Dòng phiếu hiện “Đã huỷ: <lý do>” | — | Chưa chạy |

## 9. TKE — Thống kê

| ID | Mô tả | Tiền điều kiện | Bước | Dữ liệu | Kết quả mong đợi | Kết quả thực tế | Trạng thái |
| --- | --- | --- | --- | --- | --- | --- | --- |
| TC-TKE-01 | Tổng quan kỳ 2026-09 | Dữ liệu mẫu | Chọn kỳ 2026-09 | — | Phải thu 12.498.115; đã thu 4.426.250; còn nợ 8.071.865; tỷ lệ 35,4% | IT-TKE-01, 02 đạt | Đạt (tự động) |
| TC-TKE-02 | Chi tiết theo khoản | Như trên | Xem bảng | — | 3 dòng (gồm khoản tự nguyện); tổng khớp tổng quan | IT-TKE-03, 04 đạt | Đạt (tự động) |
| TC-TKE-03 | Kỳ trống | — | Chọn kỳ 2030-01 | — | Tổng 0, tỷ lệ 0, không lỗi chia cho 0 | IT-TKE-05 đạt | Đạt (tự động) |
| TC-TKE-04 | Thống kê đóng góp | Như trên | Xem phần tự nguyện | — | 4 hộ, 3.000.000, trung bình 750.000; tỷ lệ tham gia “4 / 9 hộ (44%)” | IT-TKE-06, 07 đạt | Đạt (tự động) |
| TC-TKE-05 | Số thu theo tháng | — | Khoảng 01/08 → 30/09/2026 | — | 08: 6.853.805; 09: 7.426.250 | IT-TKE-08 đạt | Đạt (tự động) |
| TC-TKE-06 | Hộ chưa nộp | — | Khoản 1 | — | 6 hộ | IT-TKE-09 đạt | Đạt (tự động) |
| TC-TKE-07 | Nhất quán sau nộp/huỷ | Nộp 3 phiếu, đóng góp 1, huỷ 1 | Xem lại kỳ 2026-09 | — | Đã thu 5.086.750; tổng phải thu không đổi; 3 nguồn số liệu khớp; còn 4 hộ chưa nộp | IT-TKE-10, 11, 12 đạt | Đạt (tự động) |
| TC-TKE-08 | Xuất CSV | — | Xuất thống kê | — | File có dòng “TỔNG CỘNG”, tiếng Việt đúng | IT-TKE-13 đạt (service) | Đạt (tự động) |
| TC-TKE-09 | GUI: mở CSV bằng Excel | Có file CSV | Mở bằng Excel | — | Tiếng Việt không lỗi font, cột tách bằng `;` | — | Chưa chạy |
| TC-TKE-10 | GUI: biểu đồ cột phải thu/đã thu | Kỳ 2026-09 | Mở tab Thống kê | — | Biểu đồ vẽ đúng tỷ lệ, chú thích rõ | — | Chưa chạy |
| TC-TKE-11 | GUI: khoản tự nguyện hiển thị tỷ lệ “—” | Kỳ 2026-09 | Xem bảng | — | Cột tỷ lệ của Quỹ vì người nghèo là “—” | — | Chưa chạy |

## 10. PT — Phương tiện (v2.0)

> Kiểm thử tự động gọi `DichVuService` trên working tree ngày 2026-12-17 (mã v2.0 chưa commit).

| ID | Mô tả | Tiền điều kiện | Bước | Dữ liệu | Kết quả mong đợi | Kết quả thực tế | Trạng thái |
| --- | --- | --- | --- | --- | --- | --- | --- |
| TC-PT-01 | Danh sách / tìm xe | Dữ liệu mẫu | Mở tab Phương tiện, tìm “30G” | — | 7 xe; tìm ra 1 | IT-PT-01 đạt | Đạt (tự động) |
| TC-PT-02 | Thêm xe, chuẩn hoá biển số | — | Thêm xe cho HK004 | " 29e5 - 56789 ", XE_MAY | Lưu thành `29E5-56789` | IT-PT-02 đạt | Đạt (tự động) |
| TC-PT-03 | Biển số trùng (khác hoa/thường, có dấu cách) | Có 29A1-12345 | Thêm | "29a1-12345 " | Báo “đã được đăng ký” | IT-PT-03 đạt | Đạt (tự động) |
| TC-PT-04 | Biển số sai dạng / chưa chọn hộ / ngày đăng ký tương lai | — | Thêm | ABC-123; hộ 0; ngày mai | Báo lỗi tương ứng, không lưu | IT-PT-04, 05, 06 đạt | Đạt (tự động) |
| TC-PT-05 | Sửa xe | Xe vừa thêm | Đổi loại sang O_TO, biển 30E-555.55; rồi đổi sang biển của xe khác | 30G-88888 | Lần 1 lưu được; lần 2 bị chặn | IT-PT-07, 08 đạt | Đạt (tự động) |
| TC-PT-06 | Ngừng gửi xe | HK002 có 2 xe máy đang gửi | Ngừng xe 29A1-12346 (thử ngày 2020-01-01 trước, rồi hôm nay) | — | Ngày trước đăng ký bị chặn; lưu ngày ngừng; `findDangO(XE_MAY)` chỉ còn đếm 1 xe; khoản gửi xe máy mới tính HK002 = 70.000, tổng 280.000 | IT-PT-09 → 12, 14 đạt | Đạt (tự động) |
| TC-PT-07 | Ngừng gửi xe đã ngừng | Sau TC-PT-06 | Ngừng lần nữa | — | Báo “Xe này đã ngừng gửi từ trước” | IT-PT-13 đạt | Đạt (tự động) |
| TC-PT-08 | Xoá xe | — | Xoá | — | Xe không còn trong CSDL | IT-PT-15 đạt | Đạt (tự động) |
| TC-PT-09 | GUI: tab Phương tiện, hộp thoại thêm/sửa, nút Ngừng gửi | — | Thao tác qua giao diện | — | Bảng cập nhật, thông báo lỗi tiếng Việt | — | Chưa chạy |

## 11. HD — Hóa đơn điện, nước, internet (v2.0)

| ID | Mô tả | Tiền điều kiện | Bước | Dữ liệu | Kết quả mong đợi | Kết quả thực tế | Trạng thái |
| --- | --- | --- | --- | --- | --- | --- | --- |
| TC-HD-01 | Danh sách, kỳ hoá đơn | Dữ liệu mẫu (16 hoá đơn) | Mở tab Điện nước | — | 16 hoá đơn; kỳ 2026-10 có 9; danh sách kỳ [2026-11, 2026-10] | IT-HD-01, 02 đạt | Đạt (tự động) |
| TC-HD-02 | Tổng theo loại | Như trên | Xem tổng kỳ 2026-10, 2026-11, 2030-01 | — | 10: điện 4.537.500, nước 441.000, internet 550.000; 11: 4.720.000 / 149.000 / 220.000; kỳ trống: 3 loại = 0 | IT-HD-03, 04 đạt | Đạt (tự động) |
| TC-HD-03 | Thêm hoá đơn hợp lệ | — | Thêm | HK004, DIEN, " 2026-12 ", 450.000 | Lưu, kỳ cắt khoảng trắng; 2026-12 đứng đầu danh sách kỳ | IT-HD-05 đạt | Đạt (tự động) |
| TC-HD-04 | Trùng hộ–loại–kỳ / khác loại | Có TC-HD-03 | Thêm DIEN 2026-12 lần nữa; thêm NUOC 2026-12 | — | DIEN bị chặn “đã có hóa đơn…”; NUOC được phép | IT-HD-06, 07 đạt | Đạt (tự động) |
| TC-HD-05 | Kỳ sai / số tiền 0 / ngày thông báo tương lai | — | Thêm | 2026-13; 0; ngày mai | Báo lỗi tương ứng | IT-HD-08, 09, 10 đạt | Đạt (tự động) |
| TC-HD-06 | Sửa hoá đơn | Có TC-HD-03 | Sửa số tiền 480.000; đổi loại sang NUOC (đã có) | — | Lưu số tiền; đổi loại trùng bị chặn; tổng điện 2026-12 = 480.000 | IT-HD-11, 12, 13 đạt | Đạt (tự động) |
| TC-HD-07 | Xoá hoá đơn | — | Xoá | — | Còn 17 hoá đơn | IT-HD-14 đạt | Đạt (tự động) |
| TC-HD-08 | GUI: tab Điện nước, lọc theo kỳ, dòng tổng | — | Thao tác qua giao diện | — | Hiển thị đúng, tiền định dạng “1.234.000 đ” | — | Chưa chạy |

---

## Tổng hợp

Theo vòng 2 (sau đợt sửa lỗi, 2026-12-17 ~16:05):

| Module | Tổng ca | Đạt (tự động) | Trượt (tự động) | Chưa chạy |
| --- | --- | --- | --- | --- |
| AUTH | 13 | 10 | 0 | 3 |
| TK | 12 | 10 | 0 | 2 |
| HK | 16 | 13 | 0 | 3 |
| NK | 12 | 11 | 0 | 1 |
| BD | 10 | 9 | 0 | 1 |
| TTV | 9 | 8 | 0 | 1 |
| KT | 20 | 17 | 0 | 3 |
| TP | 18 | 14 | 0 | 4 |
| TKE | 11 | 8 | 0 | 3 |
| PT | 9 | 8 | 0 | 1 |
| HD | 8 | 7 | 0 | 1 |
| **Tổng** | **138** | **115** | **0** | **23** |

Lịch sử: ở vòng 1 (250/11) có 10 ca trượt: TC-TK-11, 12; TC-HK-08, 16; TC-BD-09, 10; TC-KT-06, 13; TC-TP-13, 14. Tất cả đã đạt ở vòng 2.

Ghi chú:
- “Đạt (tự động)” chỉ có nghĩa là nghiệp vụ ở tầng service đã đạt. Phần thao tác trên giao diện vẫn phải chạy thủ công.
- 23 ca GUI vẫn **Chưa chạy**, trong đó có TC-KT-19 (nút Đóng/Mở lại) và TC-TP-18 (hiển thị lý do huỷ) dành cho các tính năng mới.
- Mọi bản sửa đều **chưa commit**; HEAD `eecb84c` vẫn chứa các lỗi.
