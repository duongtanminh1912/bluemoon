# Sơ đồ thực thể – liên kết (ERD) — BlueMoon

Sơ đồ khớp với `database/01_schema.sql` (MySQL 8.0.16+, InnoDB, `utf8mb4`).
Mermaid `erDiagram` không cho phép dấu ngoặc trong kiểu dữ liệu, nên độ dài
(`VARCHAR(50)`, `DECIMAL(12,2)`) và giá trị `ENUM` được ghi trong phần chú thích của cột.

Ký hiệu bản số (crow's foot):

| Ký hiệu | Ý nghĩa |
| --- | --- |
| `\|\|` | đúng một |
| `\|o` | không hoặc một |
| `o{` | không hoặc nhiều |
| `o\|` / `\|o` ở cả hai đầu | một – một tuỳ chọn (ví dụ chủ hộ, nhờ UNIQUE `uq_hokhau_chuho`) |

Mọi đường nối trong sơ đồ đều tương ứng với một khoá ngoại thật trong CSDL.

## 1. Sơ đồ

```mermaid
erDiagram
    tai_khoan {
        int id PK "AUTO_INCREMENT"
        varchar ten_dang_nhap UK "50, NOT NULL"
        varchar mat_khau_hash "255, NOT NULL, PBKDF2"
        varchar ho_ten "100, NOT NULL"
        varchar so_dien_thoai "15"
        varchar email "100"
        enum vai_tro "TRUONG_BAN | KE_TOAN, mặc định KE_TOAN"
        tinyint trang_thai "1 = hoạt động, mặc định 1"
        datetime ngay_tao "mặc định CURRENT_TIMESTAMP"
    }

    can_ho {
        int id PK
        varchar so_can_ho UK "20, NOT NULL"
        int tang "CHECK 1..30"
        decimal dien_tich "8,2 - CHECK > 0"
        enum loai "KIOT | CAN_HO | PENTHOUSE"
        enum trang_thai "DANG_O | TRONG, mặc định TRONG"
    }

    ho_khau {
        int id PK
        varchar ma_ho_khau UK "20, NOT NULL"
        int can_ho_id FK "NOT NULL"
        int chu_ho_id FK,UK "NULL, UNIQUE uq_hokhau_chuho"
        date ngay_lap "NOT NULL"
        enum trang_thai "DANG_O | DA_CHUYEN_DI"
    }

    nhan_khau {
        int id PK
        varchar ho_ten "100, NOT NULL"
        date ngay_sinh
        enum gioi_tinh "NAM | NU | KHAC"
        varchar cccd UK "12, NULL"
        varchar so_dien_thoai "15"
        int ho_khau_id FK "NULL, ON DELETE SET NULL"
        varchar quan_he_chu_ho "30"
        date ngay_them "NOT NULL"
        enum trang_thai "THUONG_TRU | TAM_VANG | DA_CHUYEN_DI | DA_MAT"
    }

    bien_dong_nhan_khau {
        int id PK
        int nhan_khau_id FK "NOT NULL, ON DELETE CASCADE"
        enum loai_bien_dong "CHUYEN_DEN | CHUYEN_DI | SINH | TU | TACH_HO"
        date ngay_bien_dong "NOT NULL"
        int ho_khau_cu_id FK "NULL, ON DELETE SET NULL"
        int ho_khau_moi_id FK "NULL, ON DELETE SET NULL"
        varchar ghi_chu "255"
    }

    tam_tru {
        int id PK
        varchar ho_ten "100, NOT NULL"
        varchar cccd "12"
        int ho_khau_id FK "NOT NULL, ON DELETE CASCADE"
        date tu_ngay "NOT NULL"
        date den_ngay "NOT NULL, CHECK >= tu_ngay"
        varchar ly_do "255"
    }

    tam_vang {
        int id PK
        int nhan_khau_id FK "NOT NULL, ON DELETE CASCADE"
        date tu_ngay "NOT NULL"
        date den_ngay "NOT NULL, CHECK >= tu_ngay"
        varchar noi_den "255"
        varchar ly_do "255"
    }

    khoan_thu {
        int id PK
        varchar ten_khoan_thu UK "150, UK cùng ky_thu"
        enum loai "BAT_BUOC | TU_NGUYEN"
        enum cach_tinh "THEO_DIEN_TICH | THEO_SO_LUONG | SO_TIEN_CO_DINH"
        varchar doi_tuong "20, NULL, XE_MAY | O_TO"
        decimal don_gia "12,2 - mặc định 0"
        varchar ky_thu UK "20, ví dụ 2026-09"
        date ngay_bat_dau "NOT NULL"
        date han_nop "NOT NULL"
        enum trang_thai "DANG_THU | DA_DONG"
        varchar ghi_chu "255"
        int nguoi_tao_id FK "NOT NULL"
        datetime ngay_tao "CURRENT_TIMESTAMP"
    }

    phai_thu {
        int id PK
        int khoan_thu_id FK,UK "ON DELETE CASCADE, UK cùng ho_khau_id"
        int ho_khau_id FK,UK "NOT NULL"
        decimal so_tien_phai_nop "12,2 - NOT NULL"
        decimal so_tien_da_nop "12,2 - mặc định 0"
        enum trang_thai "CHUA_NOP | NOP_MOT_PHAN | DA_NOP_DU"
    }

    phieu_thu {
        int id PK
        varchar ma_phieu UK "20, dạng PTyyyyMM-nnnn"
        int phai_thu_id FK "NULL khi khoản tự nguyện"
        int khoan_thu_id FK "NOT NULL"
        int ho_khau_id FK "NOT NULL"
        decimal so_tien "12,2 - CHECK > 0"
        date ngay_nop "NOT NULL"
        enum hinh_thuc "TIEN_MAT | CHUYEN_KHOAN"
        int nguoi_thu_id FK "NOT NULL"
        varchar ghi_chu "255"
        tinyint da_huy "0 | 1, mặc định 0"
        varchar ly_do_huy "255, NULL"
        datetime ngay_huy "NULL"
        int nguoi_huy_id FK "NULL"
        datetime ngay_tao "CURRENT_TIMESTAMP"
    }

    phuong_tien {
        int id PK
        int ho_khau_id FK "NOT NULL, ON DELETE CASCADE"
        varchar bien_so UK "15, NOT NULL"
        enum loai_xe "XE_MAY | O_TO"
        date ngay_dang_ky "NOT NULL"
        date ngay_ngung "NULL = đang dùng"
    }

    hoa_don_dich_vu {
        int id PK
        int ho_khau_id FK,UK "ON DELETE CASCADE, UK cùng loai, ky"
        enum loai UK "DIEN | NUOC | INTERNET"
        varchar ky UK "20, NOT NULL"
        decimal so_tien "12,2 - NOT NULL"
        date ngay_thong_bao "NOT NULL"
    }

    can_ho ||--o{ ho_khau : "có"
    ho_khau |o--o{ nhan_khau : "gồm"
    nhan_khau |o--o| ho_khau : "làm chủ hộ"
    nhan_khau ||--o{ bien_dong_nhan_khau : "có biến động"
    ho_khau |o--o{ bien_dong_nhan_khau : "là hộ cũ"
    ho_khau |o--o{ bien_dong_nhan_khau : "là hộ mới"
    ho_khau ||--o{ tam_tru : "cho tạm trú"
    nhan_khau ||--o{ tam_vang : "đăng ký tạm vắng"
    tai_khoan ||--o{ khoan_thu : "tạo"
    khoan_thu ||--o{ phai_thu : "phát sinh"
    ho_khau ||--o{ phai_thu : "phải nộp"
    phai_thu |o--o{ phieu_thu : "được thanh toán bởi"
    khoan_thu ||--o{ phieu_thu : "thuộc"
    ho_khau ||--o{ phieu_thu : "nộp"
    tai_khoan ||--o{ phieu_thu : "thu tiền"
    tai_khoan |o--o{ phieu_thu : "huỷ phiếu"
    ho_khau ||--o{ phuong_tien : "sở hữu"
    ho_khau ||--o{ hoa_don_dich_vu : "nhận hoá đơn"
```

## 2. Mô tả thực thể

| Bảng | Ý nghĩa | Khoá và ràng buộc chính |
| --- | --- | --- |
| `tai_khoan` | Tài khoản đăng nhập của Ban quản trị. | PK `id`; UNIQUE `ten_dang_nhap`; `vai_tro` ENUM `TRUONG_BAN`/`KE_TOAN`; `trang_thai` 1 = hoạt động, 0 = khoá. |
| `can_ho` | Căn hộ vật lý; `dien_tich` là căn cứ tính phí theo diện tích. | PK `id`; UNIQUE `so_can_ho`; CHECK `chk_dien_tich` (`dien_tich > 0`); CHECK `chk_tang` (`tang BETWEEN 1 AND 30`). |
| `ho_khau` | Hộ gia đình — đơn vị nộp tiền. | PK `id`; UNIQUE `ma_ho_khau`; FK `can_ho_id` → `can_ho` (NOT NULL, RESTRICT); FK `chu_ho_id` → `nhan_khau` (NULL, RESTRICT) và UNIQUE `uq_hokhau_chuho` — mỗi người làm chủ tối đa một hộ; cả hai được thêm bằng `ALTER TABLE` sau khi tạo `nhan_khau` vì tham chiếu vòng. |
| `nhan_khau` | Người thuộc một hộ. | PK `id`; UNIQUE `cccd` (cho phép nhiều NULL); FK `ho_khau_id` → `ho_khau` **ON DELETE SET NULL**. Chỉ mục `idx_nhan_khau_ho`, `idx_nhan_khau_ten`. |
| `bien_dong_nhan_khau` | Lịch sử chuyển đến, chuyển đi, sinh, tử, tách hộ. | FK `nhan_khau_id` → `nhan_khau` **ON DELETE CASCADE**; FK `fk_biendong_hokhau_cu` (`ho_khau_cu_id`) và `fk_biendong_hokhau_moi` (`ho_khau_moi_id`) → `ho_khau` **ON DELETE SET NULL**. |
| `tam_tru` | Người ngoài ở nhờ tại một hộ. | FK `ho_khau_id` → `ho_khau` **ON DELETE CASCADE**; CHECK `chk_tamtru_ngay` (`den_ngay >= tu_ngay`). |
| `tam_vang` | Nhân khẩu vắng mặt có thời hạn. | FK `nhan_khau_id` → `nhan_khau` **ON DELETE CASCADE**; CHECK `chk_tamvang_ngay` (`den_ngay >= tu_ngay`). |
| `khoan_thu` | Danh mục khoản thu theo kỳ; `cach_tinh` + `don_gia` quyết định công thức. | UNIQUE `uq_ten_ky` (`ten_khoan_thu`, `ky_thu`); FK `nguoi_tao_id` → `tai_khoan` (RESTRICT). Chỉ mục `idx_khoan_thu_ky`. `doi_tuong` chỉ dùng khi `THEO_SO_LUONG`. |
| `phai_thu` | Nghĩa vụ của một hộ với một khoản **bắt buộc** (khoản tự nguyện không có dòng nào). | UNIQUE `uq_khoan_ho` (`khoan_thu_id`, `ho_khau_id`) — mỗi hộ chỉ một nghĩa vụ cho mỗi khoản; FK `khoan_thu_id` → `khoan_thu` **ON DELETE CASCADE**; FK `ho_khau_id` → `ho_khau` (RESTRICT). Chỉ mục `idx_phai_thu_trang_thai`, `idx_phai_thu_ho`. |
| `phieu_thu` | Một lần nộp tiền thực tế. Không xoá cứng: huỷ bằng `da_huy = 1`, lưu `ly_do_huy`, `ngay_huy`, `nguoi_huy_id`. | UNIQUE `ma_phieu`; FK `phai_thu_id` → `phai_thu` (NULL với khoản tự nguyện); FK `khoan_thu_id`, `ho_khau_id`, `nguoi_thu_id` (đều RESTRICT); FK `fk_phieuthu_nguoihuy` (`nguoi_huy_id`) → `tai_khoan` (NULL, RESTRICT); CHECK `chk_so_tien` (`so_tien > 0`). Chỉ mục `idx_phieu_thu_ngay`, `idx_phieu_thu_ho`. |
| `phuong_tien` | v2.0 — xe của hộ, căn cứ tính phí gửi xe (`THEO_SO_LUONG`). | UNIQUE `bien_so`; FK `ho_khau_id` → `ho_khau` **ON DELETE CASCADE**. `ngay_ngung IS NULL` nghĩa là xe đang được tính phí. |
| `hoa_don_dich_vu` | v2.0 — hoá đơn điện, nước, internet thu hộ. | UNIQUE `uq_ho_loai_ky` (`ho_khau_id`, `loai`, `ky`); FK `ho_khau_id` → `ho_khau` **ON DELETE CASCADE**. |

## 3. Tóm tắt hành vi ON DELETE

| Xoá bản ghi ở bảng | Ảnh hưởng |
| --- | --- |
| `ho_khau` | `nhan_khau.ho_khau_id`, `bien_dong_nhan_khau.ho_khau_cu_id` / `ho_khau_moi_id` → NULL; xoá theo `tam_tru`, `phuong_tien`, `hoa_don_dich_vu`; **bị chặn** nếu còn `phai_thu` hoặc `phieu_thu` tham chiếu (RESTRICT). |
| `nhan_khau` | Xoá theo `bien_dong_nhan_khau`, `tam_vang`; **bị chặn** nếu đang là `ho_khau.chu_ho_id`. |
| `khoan_thu` | Xoá theo `phai_thu`; **bị chặn** nếu đã có `phieu_thu`. |
| `phai_thu` | **Bị chặn** nếu đã có `phieu_thu` tham chiếu. |
| `tai_khoan` | **Bị chặn** nếu đã tạo `khoan_thu`, thu hoặc huỷ `phieu_thu`. Ứng dụng không xoá tài khoản, chỉ khoá (`trang_thai = 0`). |
| `can_ho` | **Bị chặn** nếu còn `ho_khau`. |

## 4. Ghi chú thiết kế

- **Phụ thuộc vòng `ho_khau` ↔ `nhan_khau`**: hộ trỏ tới chủ hộ, nhân khẩu trỏ tới hộ.
  Giải quyết bằng `chu_ho_id NULL` và thêm khoá ngoại sau bằng `ALTER TABLE`.
  Ràng buộc UNIQUE trên `chu_ho_id` bảo đảm một người không làm chủ hai hộ; tầng
  service cũng kiểm tra trước bằng `HoKhauDAO.laChuHoNoiKhac` để báo lỗi dễ hiểu.
- **Dữ liệu dư có chủ đích**: `phai_thu.so_tien_da_nop` là tổng các `phieu_thu.so_tien`
  chưa huỷ của dòng đó. Giữ sẵn để trả lời nhanh "hộ nào còn nợ"; luôn được cập nhật
  trong cùng transaction với `phieu_thu` (`ThuPhiService.ghiNhanNop`, `huyPhieu`).
- **`phieu_thu` lặp `khoan_thu_id`, `ho_khau_id`** dù đã suy ra được từ `phai_thu_id`:
  cần thiết vì khoản tự nguyện có `phai_thu_id = NULL`.
- **Vết huỷ phiếu**: `PhieuThuDAO.danhDauHuy(c, id, lyDo, nguoiHuyId)` ghi `da_huy = 1`,
  `ly_do_huy`, `ngay_huy = NOW()`, `nguoi_huy_id` với điều kiện `da_huy = 0`, nên một
  phiếu chỉ huỷ được đúng một lần.
- **Mã phiếu** `PTyyyyMM-nnnn` lấy số lớn nhất trong tháng cộng 1, chỉ sinh khi đang giữ
  khoá MySQL `GET_LOCK('bluemoon.sinh_ma_phieu')`, nên hai máy không sinh trùng mã.
