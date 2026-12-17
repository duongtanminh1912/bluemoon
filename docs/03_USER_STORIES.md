# User Stories — BlueMoon

Vai trò dùng trong các story:

- **Trưởng ban** — tài khoản vai trò `TRUONG_BAN`.
- **Kế toán** — tài khoản vai trò `KE_TOAN`.
- **Thành viên Ban quản trị** — bất kỳ ai đã đăng nhập (cả hai vai trò).
- **Nhóm phát triển** — dùng cho story kỹ thuật.

Tiêu chí chấp nhận viết theo dạng Given / When / Then (Cho trước / Khi / Thì).

## Tổng quan Epic

| Epic | Tên | User stories | PBI |
| --- | --- | --- | --- |
| EP-01 | Xác thực và quản lý tài khoản | US-01 → US-07 | PBI-01, 02, 03 |
| EP-02 | Quản lý hộ khẩu, nhân khẩu | US-08 → US-15 | PBI-04, 05, 06, 07 |
| EP-03 | Tạm trú / tạm vắng | US-16 → US-18 | PBI-08 |
| EP-04 | Quản lý khoản thu | US-19 → US-23 | PBI-09, 10, 11 |
| EP-05 | Thu phí | US-24 → US-28 | PBI-12 → 16 |
| EP-06 | Thống kê và báo cáo | US-29 → US-31 | PBI-17, 18, 19 |
| EP-07 | Dịch vụ mở rộng (v2.0) | US-32 → US-33 | PBI-20, 21 |
| EP-08 | Chất lượng sản phẩm | US-34 | PBI-22 |

---

## EP-01 — Xác thực và quản lý tài khoản

### US-01 — Đăng nhập (PBI-01)
**Là** thành viên Ban quản trị, **tôi muốn** đăng nhập bằng tên đăng nhập và mật khẩu **để** chỉ người có thẩm quyền mới truy cập được dữ liệu thu phí.

- **Given** tài khoản `ketoan` đang hoạt động, **when** tôi nhập đúng tên và mật khẩu rồi bấm "Đăng nhập", **then** cửa sổ chính mở ra và thanh trên cùng hiện họ tên kèm vai trò.
- **Given** tôi nhập sai mật khẩu hoặc tên không tồn tại, **when** bấm "Đăng nhập", **then** hệ thống báo chung "Tên đăng nhập hoặc mật khẩu không đúng" (không tiết lộ tài khoản có tồn tại hay không).
- **Given** tài khoản đã bị khoá (`trang_thai = 0`), **when** tôi đăng nhập đúng mật khẩu, **then** hệ thống từ chối với thông báo "Tài khoản đã bị khoá, liên hệ Trưởng ban quản trị".
- **Given** tôi bỏ trống tên hoặc mật khẩu, **when** bấm "Đăng nhập", **then** hệ thống báo thiếu trường tương ứng.

### US-02 — Đăng xuất (PBI-01)
**Là** thành viên Ban quản trị, **tôi muốn** đăng xuất **để** người khác dùng chung máy không thao tác được bằng tài khoản của tôi.

- **Given** tôi đang đăng nhập, **when** bấm "Đăng xuất" và xác nhận, **then** phiên làm việc (`Session`) bị xoá và màn hình đăng nhập hiện lại.
- **Given** hộp xác nhận hiện ra, **when** tôi chọn không đồng ý, **then** tôi vẫn ở cửa sổ chính.

### US-03 — Đổi mật khẩu của tôi (PBI-02)
**Là** thành viên Ban quản trị, **tôi muốn** tự đổi mật khẩu **để** thay mật khẩu mặc định và bảo vệ tài khoản.

- **Given** tôi mở "Đổi mật khẩu", **when** nhập sai mật khẩu hiện tại, **then** hệ thống báo "Mật khẩu cũ không đúng".
- **Given** mật khẩu mới dưới 8 ký tự hoặc hai lần nhập không khớp, **when** lưu, **then** hệ thống từ chối và nêu lý do.
- **Given** mật khẩu mới trùng mật khẩu cũ, **when** lưu, **then** hệ thống báo "Mật khẩu mới phải khác mật khẩu cũ".
- **Given** dữ liệu hợp lệ, **when** lưu, **then** mật khẩu mới được băm PBKDF2 và lần đăng nhập sau dùng mật khẩu mới.

### US-04 — Tạo tài khoản mới (PBI-03)
**Là** Trưởng ban, **tôi muốn** tạo tài khoản cho thành viên mới của Ban quản trị **để** họ có thể đăng nhập làm việc.

- **Given** tôi đăng nhập với vai trò Trưởng ban, **when** nhập tên đăng nhập (≥ 3 ký tự), họ tên, vai trò, mật khẩu hợp lệ và lưu, **then** tài khoản được tạo và xuất hiện trong bảng.
- **Given** tên đăng nhập đã tồn tại, **when** lưu, **then** hệ thống báo "Tên đăng nhập đã tồn tại, hãy chọn tên khác".
- **Given** email hoặc số điện thoại sai định dạng (SĐT phải bắt đầu bằng 0, 10–11 số), **when** lưu, **then** hệ thống từ chối.

### US-05 — Sửa, khoá tài khoản và đổi vai trò (PBI-03)
**Là** Trưởng ban, **tôi muốn** sửa thông tin, đổi vai trò hoặc khoá tài khoản **để** quản lý nhân sự Ban quản trị khi có thay đổi.

- **Given** tôi chọn một tài khoản, **when** bỏ chọn "Tài khoản đang hoạt động" và lưu, **then** tài khoản đó không đăng nhập được nữa.
- **Given** tài khoản là Trưởng ban duy nhất đang hoạt động, **when** tôi khoá hoặc đổi sang Kế toán, **then** hệ thống từ chối "Đây là Trưởng ban duy nhất đang hoạt động…".
- **Given** tôi sửa chính tài khoản đang đăng nhập, **when** lưu thành công, **then** thông tin phiên làm việc được cập nhật theo.

### US-06 — Đặt lại mật khẩu cho người khác (PBI-03)
**Là** Trưởng ban, **tôi muốn** đặt lại mật khẩu cho thành viên quên mật khẩu **để** họ tiếp tục làm việc mà không cần can thiệp CSDL.

- **Given** tôi là Trưởng ban và chọn một tài khoản, **when** nhập mật khẩu mới ≥ 8 ký tự, **then** mật khẩu của tài khoản đó được thay.
- **Given** người gọi không phải Trưởng ban, **when** `AuthService.datLaiMatKhau` được gọi, **then** hệ thống ném lỗi "Chỉ Trưởng ban mới được đặt lại mật khẩu".

### US-07 — Kế toán chỉ xem danh sách tài khoản (PBI-03)
**Là** Kế toán, **tôi muốn** xem danh sách tài khoản nhưng không thể sửa người khác **để** phân quyền được tôn trọng.

- **Given** tôi đăng nhập vai trò Kế toán, **when** mở tab "Tài khoản", **then** nút "Thêm tài khoản", "Sửa", "Đặt lại mật khẩu" bị vô hiệu và có dòng chú thích "Chỉ Trưởng ban mới quản lý được tài khoản khác".
- **Given** tôi là Kế toán, **when** bấm "Đổi mật khẩu của tôi", **then** tôi vẫn đổi được mật khẩu của chính mình.

---

## EP-02 — Quản lý hộ khẩu, nhân khẩu

### US-08 — Thêm hộ khẩu gắn với căn hộ trống (PBI-04, PBI-05)
**Là** thành viên Ban quản trị, **tôi muốn** lập hộ khẩu mới gắn với một căn hộ **để** hộ đó được tính phí theo diện tích căn hộ.

- **Given** tôi bấm "Thêm hộ", **when** hộp thoại mở, **then** ô "Căn hộ" chỉ liệt kê căn hộ còn trống.
- **Given** mã hộ khẩu đã tồn tại, **when** lưu, **then** hệ thống báo "Mã hộ khẩu đã tồn tại".
- **Given** ngày lập ở tương lai hoặc chưa chọn căn hộ, **when** lưu, **then** hệ thống từ chối và nêu lý do.

### US-09 — Sửa và tìm kiếm hộ khẩu (PBI-04)
**Là** thành viên Ban quản trị, **tôi muốn** tìm hộ theo số căn hộ, mã hộ hoặc tên chủ hộ và sửa thông tin **để** tra cứu nhanh khi cư dân đến làm việc.

- **Given** danh sách hộ đang hiển thị, **when** tôi nhập từ khoá và bấm "Tìm", **then** bảng chỉ còn các hộ khớp số căn hộ, mã hộ hoặc tên chủ hộ.
- **Given** tôi chọn một hộ, **when** xem bảng chi tiết bên phải, **then** thấy danh sách nhân khẩu trong hộ và tab "Công nợ".
- **Given** tôi sửa hộ và chọn chủ hộ trong số nhân khẩu đã có, **when** lưu, **then** chủ hộ mới hiển thị trong danh sách.

### US-10 — Xoá hộ khẩu có ràng buộc (PBI-04)
**Là** thành viên Ban quản trị, **tôi muốn** hệ thống ngăn xoá hộ đã có lịch sử nộp tiền **để** không mất dữ liệu thu chi.

- **Given** hộ đã có phiếu thu, **when** tôi bấm "Xoá", **then** hệ thống từ chối và gợi ý đổi trạng thái sang "Đã chuyển đi".
- **Given** hộ còn nhân khẩu, **when** tôi bấm "Xoá", **then** hệ thống báo số nhân khẩu còn lại và yêu cầu chuyển/xoá trước.
- **Given** hộ chưa có giao dịch và không còn nhân khẩu, **when** xoá và xác nhận, **then** hộ bị xoá khỏi danh sách.

### US-11 — Thêm và sửa nhân khẩu (PBI-06)
**Là** thành viên Ban quản trị, **tôi muốn** khai báo nhân khẩu vào một hộ **để** quản lý đúng số người đang ở.

- **Given** tôi nhập CCCD không đủ 12 chữ số, **when** lưu, **then** hệ thống báo "CCCD phải gồm đúng 12 chữ số".
- **Given** CCCD đã thuộc người khác, **when** lưu, **then** hệ thống báo "Số CCCD đã tồn tại".
- **Given** ngày sinh ở tương lai, **when** lưu, **then** hệ thống từ chối.
- **Given** dữ liệu hợp lệ và không nhập ngày thêm, **when** lưu, **then** nhân khẩu được thêm với ngày thêm là hôm nay.

### US-12 — Tìm kiếm nhân khẩu (PBI-06)
**Là** thành viên Ban quản trị, **tôi muốn** tìm nhân khẩu theo tên, CCCD hoặc căn hộ **để** xác minh thông tin cư dân nhanh.

- **Given** tab "Nhân khẩu", **when** nhập từ khoá và bấm "Tìm" (hoặc Enter), **then** bảng chỉ hiện người khớp.
- **Given** ô tìm kiếm trống, **when** bấm "Tìm", **then** bảng hiện toàn bộ nhân khẩu.

### US-13 — Xoá nhân khẩu (PBI-06)
**Là** thành viên Ban quản trị, **tôi muốn** không xoá nhầm người đang là chủ hộ **để** hộ khẩu luôn có chủ hộ hợp lệ.

- **Given** nhân khẩu đang là chủ hộ, **when** tôi xoá, **then** hệ thống yêu cầu đổi chủ hộ trước.
- **Given** nhân khẩu không phải chủ hộ, **when** xoá và xác nhận, **then** người đó bị xoá khỏi danh sách.

### US-14 — Ghi nhận biến động nhân khẩu (PBI-07)
**Là** thành viên Ban quản trị, **tôi muốn** ghi nhận chuyển đến, chuyển đi, sinh, tử, tách hộ **để** trạng thái nhân khẩu luôn đúng thực tế.

- **Given** tôi ghi nhận biến động "Chuyển đi", **when** lưu, **then** trạng thái người đó đổi thành `DA_CHUYEN_DI`.
- **Given** biến động "Tử", **when** lưu, **then** trạng thái đổi thành `DA_MAT`; với "Chuyển đến" hoặc "Sinh" thì trạng thái là `THUONG_TRU`.
- **Given** ngày biến động ở tương lai hoặc bỏ trống, **when** lưu, **then** hệ thống từ chối.

### US-15 — Xem lịch sử biến động (PBI-07)
**Là** thành viên Ban quản trị, **tôi muốn** xem lịch sử biến động **để** đối chiếu khi báo cáo với tổ dân phố.

- **Given** tab "Nhân khẩu", **when** mở tab con "Lịch sử biến động", **then** thấy danh sách biến động gồm ngày, nhân khẩu, loại và ghi chú.
- **Given** vừa ghi nhận biến động mới, **when** danh sách nạp lại, **then** biến động mới xuất hiện.

---

## EP-03 — Tạm trú / tạm vắng

### US-16 — Đăng ký tạm trú (PBI-08)
**Là** thành viên Ban quản trị, **tôi muốn** đăng ký người ngoài ở nhờ tại một hộ **để** quản lý đúng người đang cư trú trong tòa nhà.

- **Given** tab "Tạm trú / Tạm vắng", **when** nhập họ tên, CCCD, hộ, từ ngày, đến ngày, lý do và lưu, **then** bản ghi tạm trú xuất hiện trong danh sách.
- **Given** bỏ trống họ tên, **when** lưu, **then** hệ thống báo "Chưa nhập họ tên".
- **Given** ngày kết thúc trước ngày bắt đầu, **when** lưu, **then** hệ thống báo "Ngày kết thúc không được trước ngày bắt đầu".

### US-17 — Đăng ký tạm vắng (PBI-08)
**Là** thành viên Ban quản trị, **tôi muốn** đăng ký tạm vắng cho một nhân khẩu **để** biết ai đang vắng mặt có thời hạn.

- **Given** tôi chọn nhân khẩu, nhập khoảng ngày, nơi đến, lý do, **when** lưu, **then** bản ghi tạm vắng được thêm và trạng thái nhân khẩu đổi thành `TAM_VANG`.
- **Given** chưa chọn nhân khẩu, **when** lưu, **then** hệ thống báo "Chưa chọn nhân khẩu".
- **Given** thiếu ngày bắt đầu hoặc kết thúc, **when** lưu, **then** hệ thống báo "Chưa nhập đủ ngày bắt đầu và kết thúc".

### US-18 — Xoá bản ghi tạm trú / tạm vắng (PBI-08)
**Là** thành viên Ban quản trị, **tôi muốn** xoá bản ghi tạm trú hoặc tạm vắng nhập sai **để** danh sách luôn chính xác.

- **Given** tôi chọn một bản ghi trong danh sách tạm trú hoặc tạm vắng, **when** bấm xoá và xác nhận, **then** bản ghi biến mất khỏi danh sách.
- **Given** tôi kết thúc (xoá) một đăng ký tạm vắng của người đang ở trạng thái `TAM_VANG`, **when** xác nhận, **then** người đó trở lại trạng thái `THUONG_TRU` (`HoKhauService.xoaTamVang`).
- **Given** chưa chọn dòng nào, **when** bấm xoá, **then** hệ thống nhắc chọn một dòng.

---

## EP-04 — Quản lý khoản thu

### US-19 — Tạo khoản thu bắt buộc và phát sinh danh sách phải nộp (PBI-09)
**Là** Kế toán, **tôi muốn** tạo một khoản phí bắt buộc cho một kỳ và để hệ thống tự sinh số phải nộp cho mọi hộ đang ở **để** không phải tính tay từng hộ.

- **Given** có các hộ đang ở, **when** tôi tạo khoản bắt buộc với đơn giá > 0, **then** mỗi hộ đang ở có một dòng `phai_thu` trạng thái `CHUA_NOP`, và hệ thống báo số hộ phát sinh cùng tổng dự kiến.
- **Given** kỳ đã có khoản thu cùng tên, **when** lưu, **then** hệ thống báo "Kỳ … đã có khoản thu tên …" và không ghi gì.
- **Given** một căn hộ chưa khai diện tích (với cách tính theo diện tích) hoặc chưa có hộ nào đang ở, **when** lưu, **then** toàn bộ thao tác bị rollback và hệ thống nêu rõ nguyên nhân.
- **Given** hạn nộp trước ngày bắt đầu, **when** lưu, **then** hệ thống từ chối.

### US-20 — Tạo khoản đóng góp tự nguyện (PBI-09)
**Là** Kế toán, **tôi muốn** tạo khoản đóng góp tự nguyện (ví dụ quỹ từ thiện) **để** ghi nhận đóng góp mà không ép buộc hộ nào.

- **Given** loại là tự nguyện, **when** lưu với đơn giá 0, **then** khoản thu được tạo và không sinh dòng `phai_thu` nào.
- **Given** khoản tự nguyện đã tạo, **when** xem thống kê, **then** cột tỷ lệ của khoản này hiển thị "—" thay vì 0%.

### US-21 — Tính phí theo diện tích hoặc số tiền cố định (PBI-10)
**Là** Kế toán, **tôi muốn** chọn cách tính theo diện tích hoặc cố định **để** áp dụng đúng quy định từng loại phí.

- **Given** cách tính `THEO_DIEN_TICH`, đơn giá 7.000 đ/m², căn hộ 75,5 m², **when** phát sinh, **then** hộ phải nộp 528.500 đ (làm tròn đến đồng).
- **Given** cách tính `SO_TIEN_CO_DINH`, đơn giá 200.000 đ, **when** phát sinh, **then** mọi hộ đang ở phải nộp 200.000 đ.

### US-22 — Tính phí gửi xe theo số lượng phương tiện (PBI-10, PBI-20)
**Là** Kế toán, **tôi muốn** thu phí gửi xe theo số xe của từng hộ **để** hộ nhiều xe nộp nhiều hơn.

- **Given** cách tính `THEO_SO_LUONG`, **when** chưa chọn loại xe, **then** hệ thống báo "Cách tính theo số lượng phải chọn loại xe".
- **Given** loại xe `XE_MAY`, đơn giá 70.000 đ, hộ có 2 xe máy còn hoạt động (`ngay_ngung` rỗng), **when** phát sinh, **then** hộ phải nộp 140.000 đ.
- **Given** hộ không có xe loại đó, **when** phát sinh, **then** số phải nộp của hộ là 0 đ.

### US-23 — Sửa / xoá khoản thu (PBI-11)
**Là** Kế toán, **tôi muốn** sửa hoặc xoá khoản thu nhập nhầm **để** sửa sai trước khi bắt đầu thu.

- **Given** khoản thu chưa có phiếu thu nào, **when** sửa hoặc xoá, **then** thao tác thành công.
- **Given** khoản thu đã có phiếu thu, **when** sửa, **then** hệ thống từ chối và gợi ý tạo khoản bổ sung ở kỳ sau; khi xoá thì báo "…không thể xoá".

---

## EP-05 — Thu phí

### US-24 — Ghi nhận nộp tiền khoản bắt buộc (PBI-12)
**Là** Kế toán, **tôi muốn** chọn hộ, chọn khoản còn nợ và ghi số tiền hộ nộp **để** cập nhật công nợ ngay khi thu.

- **Given** hộ có khoản còn nợ 500.000 đ, **when** tôi ghi nhận nộp 200.000 đ, **then** phiếu thu mã `PTyyyyMM-nnnn` được sinh và trạng thái khoản đổi thành `NOP_MOT_PHAN`.
- **Given** số còn nợ 300.000 đ, **when** tôi bấm "Điền số còn nợ" rồi xác nhận, **then** khoản chuyển sang `DA_NOP_DU` và biến mất khỏi bảng công nợ.
- **Given** số tiền vượt số còn nợ, bằng 0, hoặc ngày nộp ở tương lai, **when** xác nhận, **then** hệ thống từ chối và không ghi phiếu.
- **Given** hai máy cùng thu một khoản cùng lúc, **when** cả hai xác nhận, **then** nhờ `SELECT … FOR UPDATE` người sau đọc được số đã cập nhật, không ghi đè.

### US-25 — Ghi nhận đóng góp tự nguyện (PBI-13)
**Là** Kế toán, **tôi muốn** ghi nhận số tiền hộ tự nguyện đóng góp **để** có số liệu minh bạch cho từng đợt quyên góp.

- **Given** có khoản tự nguyện đang thu, **when** tôi chọn hộ, bấm "Ghi nhận đóng góp tự nguyện", chọn khoản và nhập số tiền, **then** phiếu thu được tạo với `phai_thu_id` rỗng.
- **Given** chưa có khoản tự nguyện nào đang mở, **when** bấm nút, **then** hệ thống nhắc tạo ở tab "Khoản thu" trước.
- **Given** chưa chọn hộ, **when** bấm nút, **then** hệ thống nhắc chọn hộ trước.

### US-26 — Xem và in biên lai (PBI-15)
**Là** Kế toán, **tôi muốn** xem và in biên lai cho phiếu thu **để** giao cho cư dân làm bằng chứng đã nộp.

- **Given** tôi chọn một phiếu trong lịch sử nộp tiền, **when** bấm "Xem và in biên lai", **then** biên lai hiện đủ mã phiếu, hộ, khoản thu, số tiền bằng số và bằng chữ.
- **Given** biên lai đang mở, **when** bấm "In biên lai", **then** hộp thoại in của hệ điều hành xuất hiện.
- **Given** chưa chọn phiếu, **when** bấm nút, **then** hệ thống nhắc chọn phiếu.

### US-27 — Huỷ phiếu thu (PBI-14)
**Là** Kế toán, **tôi muốn** huỷ phiếu thu ghi nhầm nhưng vẫn giữ vết **để** sổ sách đối chiếu được khi có khiếu nại.

- **Given** phiếu chưa huỷ, **when** tôi bấm "Huỷ phiếu thu" và nhập lý do, **then** phiếu được đánh dấu `da_huy = 1`, lý do nối vào ghi chú với tiền tố `[HUY]`, số đã nộp của khoản bị trừ lại và trạng thái tính lại.
- **Given** tôi để trống lý do, **when** xác nhận, **then** hệ thống báo "Phải nhập lý do huỷ".
- **Given** phiếu đã huỷ, **when** huỷ lần nữa, **then** hệ thống báo "Phiếu này đã bị huỷ".

### US-28 — Tra cứu công nợ và lịch sử nộp của hộ (PBI-16)
**Là** thành viên Ban quản trị, **tôi muốn** xem hộ còn nợ những khoản nào và đã nộp những phiếu nào **để** trả lời cư dân ngay tại quầy.

- **Given** tab "Thu phí", **when** chọn một hộ, **then** bảng "Các khoản còn phải nộp" và tổng nợ hiện ra, cùng bảng "Lịch sử nộp tiền của hộ".
- **Given** hộ đã nộp đủ mọi khoản, **when** chọn hộ, **then** dòng tóm tắt hiện "Hộ này không còn khoản nào phải nộp".
- **Given** tab "Hộ khẩu", **when** chọn một hộ và mở tab "Công nợ", **then** thấy công nợ của hộ đó.

---

## EP-06 — Thống kê và báo cáo

### US-29 — Xem thống kê thu phí theo kỳ kèm biểu đồ (PBI-17)
**Là** Trưởng ban, **tôi muốn** xem tổng phải thu, đã thu, còn nợ và tỷ lệ hoàn thành của một kỳ **để** báo cáo tình hình thu phí.

- **Given** chọn kỳ thu, **when** bấm "Xem thống kê", **then** 4 ô số liệu, bảng chi tiết theo khoản và biểu đồ cột phải thu/đã thu được cập nhật.
- **Given** kỳ có khoản tự nguyện, **when** xem thống kê, **then** khoản tự nguyện không vẽ trên biểu đồ, và dòng cuối màn hình hiện số hộ đóng góp, tổng thu, mức trung bình.
- **Given** chưa có khoản thu nào, **when** mở tab, **then** kỳ hiện tại được chọn sẵn và màn hình không báo lỗi.

### US-30 — Xem danh sách hộ chưa nộp (PBI-18)
**Là** Kế toán, **tôi muốn** xem các hộ chưa nộp đủ một khoản **để** đi nhắc nộp.

- **Given** chọn một khoản bắt buộc trong bảng thống kê, **when** bấm "Xem hộ chưa nộp", **then** hiện danh sách hộ còn nợ kèm số còn nợ, hạn nộp.
- **Given** chọn khoản tự nguyện, **when** bấm nút, **then** hệ thống giải thích khoản tự nguyện không có danh sách hộ chưa nộp.
- **Given** mọi hộ đã nộp đủ, **when** bấm nút, **then** hệ thống báo "Mọi hộ đã nộp đủ khoản này".

### US-31 — Xuất báo cáo CSV (PBI-19)
**Là** Kế toán, **tôi muốn** xuất bảng thống kê và danh sách hộ chưa nộp ra file **để** mở bằng Excel, in hoặc gửi cho Ban quản trị.

- **Given** kỳ có dữ liệu, **when** bấm "Xuất báo cáo" và chọn nơi lưu, **then** file `.csv` (UTF-8 có BOM, ngăn cột bằng `;`) được tạo, có dòng "TỔNG CỘNG".
- **Given** danh sách hộ chưa nộp đang mở, **when** bấm "Xuất danh sách này", **then** file CSV có cột "Quá hạn" đánh dấu `x` cho hộ quá hạn.
- **Given** kỳ chưa có dữ liệu, **when** bấm "Xuất báo cáo", **then** hệ thống báo "Kỳ này chưa có dữ liệu để xuất".
- **Given** file đã tồn tại, **when** lưu, **then** hệ thống hỏi xác nhận ghi đè.

---

## EP-07 — Dịch vụ mở rộng (v2.0)

### US-32 — Quản lý phương tiện của hộ (PBI-20)
**Là** thành viên Ban quản trị, **tôi muốn** đăng ký xe máy, ô tô cho từng hộ **để** làm căn cứ thu phí gửi xe.

- **Given** tab "Phương tiện", **when** tôi chọn hộ, nhập biển số, loại xe (`XE_MAY`/`O_TO`), ngày đăng ký và lưu, **then** xe xuất hiện trong danh sách của hộ.
- **Given** tôi nhập biển số " 29a1 - 12345 ", **when** lưu, **then** biển số được chuẩn hoá thành `29A1-12345`; biển số sai dạng (ví dụ `ABC`) bị từ chối (`DichVuService.kiemTraPhuongTien`).
- **Given** biển số đã được đăng ký, **when** lưu, **then** hệ thống báo "Biển số … đã được đăng ký".
- **Given** xe đang gửi, **when** bấm "Ngừng gửi" và nhập ngày, **then** xe chuyển "Đã ngừng" nhưng vẫn còn trong lịch sử.
- **Given** xe đã có ngày ngừng, **when** tạo khoản phí gửi xe `THEO_SO_LUONG`, **then** xe đó không được đếm.

### US-33 — Ghi nhận hoá đơn điện, nước, internet (PBI-21)
**Là** Kế toán, **tôi muốn** ghi nhận hoá đơn điện, nước, internet của từng hộ theo kỳ **để** theo dõi các khoản thu hộ tập trung.

- **Given** tab "Điện nước", **when** chọn hộ, loại (`DIEN`/`NUOC`/`INTERNET`), kỳ, số tiền, ngày thông báo và lưu, **then** hoá đơn xuất hiện trong danh sách.
- **Given** hộ đã có hoá đơn cùng loại trong cùng kỳ, **when** lưu, **then** hệ thống báo đã có hoá đơn và gợi ý sửa hoá đơn cũ (`DichVuService.themHoaDon`, ràng buộc `uq_ho_loai_ky`).
- **Given** số tiền ≤ 0 hoặc kỳ không đúng dạng `yyyy-MM`, **when** lưu, **then** hệ thống từ chối.
- **Given** chọn một kỳ trong ô "Kỳ", **when** danh sách nạp xong, **then** dòng tóm tắt hiện tổng tiền điện, nước, internet và tổng cộng của kỳ.
- **Given** hộ bị xoá khỏi hệ thống, **when** CSDL thực hiện xoá, **then** các hoá đơn của hộ cũng bị xoá theo (`ON DELETE CASCADE`), không để lại dữ liệu mồ côi.

---

## EP-08 — Chất lượng sản phẩm

### US-34 — Bộ kiểm thử logic nghiệp vụ (PBI-22)
**Là** nhóm phát triển, **tôi muốn** có bộ kiểm thử chạy không cần MySQL **để** phát hiện sai công thức tính phí trước mỗi lần bàn giao.

- **Given** mã nguồn đã biên dịch, **when** chạy `java -cp target/classes com.bluemoon.KiemThuNghiepVu`, **then** kết quả là `=== KET QUA: 105 dat, 0 truot ===` (0 ca trượt).
- **Given** một thay đổi làm sai `KhoanThuService.tinhSoTien` hoặc `PhaiThu.tinhTrangThai`, **when** chạy bộ kiểm thử, **then** ít nhất một ca trượt và in chi tiết mong đợi/thực tế.

---

## Bảng truy vết PBI → User story

| PBI | User stories |
| --- | --- |
| PBI-01 | US-01, US-02 |
| PBI-02 | US-03 |
| PBI-03 | US-04, US-05, US-06, US-07 |
| PBI-04 | US-08, US-09, US-10 |
| PBI-05 | US-08 |
| PBI-06 | US-11, US-12, US-13 |
| PBI-07 | US-14, US-15 |
| PBI-08 | US-16, US-17, US-18 |
| PBI-09 | US-19, US-20 |
| PBI-10 | US-21, US-22 |
| PBI-11 | US-23 |
| PBI-12 | US-24 |
| PBI-13 | US-25 |
| PBI-14 | US-27 |
| PBI-15 | US-26 |
| PBI-16 | US-28 |
| PBI-17 | US-29 |
| PBI-18 | US-30 |
| PBI-19 | US-31 |
| PBI-20 | US-22, US-32 |
| PBI-21 | US-33 |
| PBI-22 | US-34 |
| PBI-23 | — (hạng mục tài liệu, không có user story chức năng) |
