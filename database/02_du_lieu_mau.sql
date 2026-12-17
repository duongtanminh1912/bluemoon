-- =====================================================================
--  BlueMoon - Du lieu mau de chay thu va demo
--  Chay sau khi da chay 01_schema.sql
--
--  Hai tai khoan dang nhap san:
--     admin  / admin123     (Truong ban quan tri)
--     ketoan / ketoan123    (Ke toan)
--
--  Mat khau duoc luu duoi dang bam PBKDF2, khong phai chu thuong.
--  Muon doi mat khau mac dinh, sinh chuoi bam moi bang lenh:
--     java -cp target/classes com.bluemoon.util.PasswordUtil matkhaumoi
-- =====================================================================

USE bluemoon;

-- Bao cho may chu biet cac chuoi trong file nay la UTF-8.
-- Thieu dong nay, chu tieng Viet co the bi luu sai bang ma.
SET NAMES utf8mb4;

-- ---------------------------------------------------------------------
-- Tai khoan Ban quan tri
-- ---------------------------------------------------------------------
INSERT INTO tai_khoan
    (ten_dang_nhap, mat_khau_hash, ho_ten, so_dien_thoai, email, vai_tro)
VALUES
  ('admin',
   'pbkdf2$120000$dDlpQzBl7JfkdJy4yQfN9Q==$cE8lyROS/5QE6qrqGveT61JOTA+gUQssNyxVtZlnKNc=',
   'Nguyễn Văn Quản', '0912345678', 'quan.nv@bluemoon.vn', 'TRUONG_BAN'),
  ('ketoan',
   'pbkdf2$120000$wu5OK1/lp3S9aszVzf3tPQ==$/++T9OYif0vFS13Us5a4sVaRbOuNnw77qBBtmLCubjw=',
   'Trần Thị Kế', '0987654321', 'ke.tt@bluemoon.vn', 'KE_TOAN');

-- ---------------------------------------------------------------------
-- Can ho: 1 kiot tang 1, cac can ho thuong, 1 penthouse tang 30
-- ---------------------------------------------------------------------
INSERT INTO can_ho (so_can_ho, tang, dien_tich, loai, trang_thai) VALUES
  ('K101',  1,  45.00, 'KIOT',      'DANG_O'),
  ('0601',  6,  75.50, 'CAN_HO',    'DANG_O'),
  ('0602',  6,  92.00, 'CAN_HO',    'DANG_O'),
  ('0603',  6,  68.00, 'CAN_HO',    'DANG_O'),
  ('1201', 12,  75.50, 'CAN_HO',    'DANG_O'),
  ('1202', 12,  92.00, 'CAN_HO',    'DANG_O'),
  ('1203', 12,  68.33, 'CAN_HO',    'DANG_O'),
  ('1801', 18, 110.00, 'CAN_HO',    'DANG_O'),
  ('1802', 18,  85.00, 'CAN_HO',    'TRONG'),
  ('3001', 30, 180.00, 'PENTHOUSE', 'DANG_O');

-- ---------------------------------------------------------------------
-- Ho gia dinh (chua gan chu ho, se gan sau khi them nhan khau)
-- ---------------------------------------------------------------------
INSERT INTO ho_khau (ma_ho_khau, can_ho_id, ngay_lap, trang_thai) VALUES
  ('HK001', 1,  '2023-05-10', 'DANG_O'),
  ('HK002', 2,  '2023-06-01', 'DANG_O'),
  ('HK003', 3,  '2023-07-15', 'DANG_O'),
  ('HK004', 4,  '2023-09-01', 'DANG_O'),
  ('HK005', 5,  '2024-01-20', 'DANG_O'),
  ('HK006', 6,  '2024-03-05', 'DANG_O'),
  ('HK007', 7,  '2024-06-18', 'DANG_O'),
  ('HK008', 8,  '2024-08-30', 'DANG_O'),
  ('HK009', 10, '2023-10-20', 'DANG_O');

-- ---------------------------------------------------------------------
-- Nhan khau
-- ---------------------------------------------------------------------
INSERT INTO nhan_khau
    (ho_ten, ngay_sinh, gioi_tinh, cccd, so_dien_thoai,
     ho_khau_id, quan_he_chu_ho, ngay_them, trang_thai)
VALUES
  -- HK001 - kiot
  ('Lê Văn Hùng',   '1978-03-12', 'NAM', '001078001234', '0901112233',
   1, 'Chủ hộ',     '2023-05-10', 'THUONG_TRU'),

  -- HK002
  ('Phạm Minh Tuấn', '1985-07-22', 'NAM', '001085002345', '0902223344',
   2, 'Chủ hộ',     '2023-06-01', 'THUONG_TRU'),
  ('Ngô Thị Lan',    '1988-11-05', 'NU',  '001088003456', '0903334455',
   2, 'Vợ',          '2023-06-01', 'THUONG_TRU'),
  ('Phạm Minh Anh',  '2015-02-18', 'NU',  NULL, NULL,
   2, 'Con',         '2023-06-01', 'THUONG_TRU'),

  -- HK003
  ('Trần Quốc Bảo',  '1980-01-30', 'NAM', '001080004567', '0904445566',
   3, 'Chủ hộ',     '2023-07-15', 'THUONG_TRU'),
  ('Đỗ Thị Hạnh',    '1983-09-14', 'NU',  '001083005678', '0905556677',
   3, 'Vợ',          '2023-07-15', 'THUONG_TRU'),

  -- HK004
  ('Vũ Thị Mai',     '1975-05-08', 'NU',  '001075006789', '0906667788',
   4, 'Chủ hộ',     '2023-09-01', 'THUONG_TRU'),
  ('Vũ Đức Thành',   '2003-12-25', 'NAM', '001003007890', '0907778899',
   4, 'Con',         '2023-09-01', 'TAM_VANG'),

  -- HK005
  ('Hoàng Văn Nam',  '1990-04-17', 'NAM', '001090008901', '0908889900',
   5, 'Chủ hộ',     '2024-01-20', 'THUONG_TRU'),

  -- HK006
  ('Bùi Thị Thu',    '1987-08-09', 'NU',  '001087009012', '0909990011',
   6, 'Chủ hộ',     '2024-03-05', 'THUONG_TRU'),
  ('Bùi Gia Bảo',    '2018-06-30', 'NAM', NULL, NULL,
   6, 'Con',         '2024-03-05', 'THUONG_TRU'),

  -- HK007
  ('Đặng Hữu Phước', '1982-02-14', 'NAM', '001082010123', '0911001122',
   7, 'Chủ hộ',     '2024-06-18', 'THUONG_TRU'),

  -- HK008
  ('Lý Thị Kim',     '1979-10-03', 'NU',  '001079011234', '0912112233',
   8, 'Chủ hộ',     '2024-08-30', 'THUONG_TRU'),

  -- HK009 - penthouse
  ('Trịnh Đại Dương', '1970-12-01', 'NAM', '001070012345', '0913223344',
   9, 'Chủ hộ',     '2023-10-20', 'THUONG_TRU'),
  ('Mai Thị Ngọc',    '1974-03-27', 'NU',  '001074013456', '0914334455',
   9, 'Vợ',          '2023-10-20', 'THUONG_TRU');

-- Gan chu ho cho tung ho
UPDATE ho_khau SET chu_ho_id =  1 WHERE ma_ho_khau = 'HK001';
UPDATE ho_khau SET chu_ho_id =  2 WHERE ma_ho_khau = 'HK002';
UPDATE ho_khau SET chu_ho_id =  5 WHERE ma_ho_khau = 'HK003';
UPDATE ho_khau SET chu_ho_id =  7 WHERE ma_ho_khau = 'HK004';
UPDATE ho_khau SET chu_ho_id =  9 WHERE ma_ho_khau = 'HK005';
UPDATE ho_khau SET chu_ho_id = 10 WHERE ma_ho_khau = 'HK006';
UPDATE ho_khau SET chu_ho_id = 12 WHERE ma_ho_khau = 'HK007';
UPDATE ho_khau SET chu_ho_id = 13 WHERE ma_ho_khau = 'HK008';
UPDATE ho_khau SET chu_ho_id = 14 WHERE ma_ho_khau = 'HK009';

-- ---------------------------------------------------------------------
-- Bien dong nhan khau, tam tru, tam vang
-- ---------------------------------------------------------------------
INSERT INTO bien_dong_nhan_khau
    (nhan_khau_id, loai_bien_dong, ngay_bien_dong, ho_khau_moi_id, ghi_chu)
VALUES
  (11, 'SINH',       '2018-06-30', 6, 'Sinh tại Bệnh viện Phụ sản Hà Nội'),
  (13, 'CHUYEN_DEN', '2024-08-30', 8, 'Chuyển từ quận Thanh Xuân'),
  ( 8, 'CHUYEN_DI',  '2025-09-01', NULL, 'Đi học đại học tại TP.HCM');

INSERT INTO tam_vang (nhan_khau_id, tu_ngay, den_ngay, noi_den, ly_do) VALUES
  (8, '2025-09-01', '2026-06-30', 'TP. Hồ Chí Minh', 'Đi học đại học');

INSERT INTO tam_tru (ho_ten, cccd, ho_khau_id, tu_ngay, den_ngay, ly_do) VALUES
  ('Nguyễn Thị Hoa', '001095020111', 5, '2026-08-01', '2026-12-31',
   'Giúp việc gia đình'),
  ('Lê Quang Huy',   '001099021222', 9, '2026-09-01', '2027-03-01',
   'Ở nhờ trong thời gian thực tập');

-- ---------------------------------------------------------------------
-- Phuong tien (dung cho v2.0 - phi gui xe)
-- ---------------------------------------------------------------------
INSERT INTO phuong_tien (ho_khau_id, bien_so, loai_xe, ngay_dang_ky) VALUES
  (2, '29A1-12345', 'XE_MAY', '2023-06-01'),
  (2, '29A1-12346', 'XE_MAY', '2023-06-01'),
  (2, '30G-88888',  'O_TO',   '2023-08-15'),
  (3, '29B2-23456', 'XE_MAY', '2023-07-20'),
  (5, '29C3-34567', 'XE_MAY', '2024-02-01'),
  (9, '30H-99999',  'O_TO',   '2023-11-01'),
  (9, '29D4-45678', 'XE_MAY', '2023-11-01');

-- ---------------------------------------------------------------------
-- Khoan thu ky 2026-09
--
-- Luu y: script nay chen thang vao bang de co du lieu demo. Trong ung dung,
-- viec tao khoan thu bat buoc se TU DONG sinh cac dong phai_thu cho moi ho -
-- day chinh la luong nghiep vu 2. Cac dong phai_thu duoi day duoc tinh san
-- theo dung cong thuc de ban co du lieu doi chieu.
-- ---------------------------------------------------------------------
INSERT INTO khoan_thu
    (ten_khoan_thu, loai, cach_tinh, doi_tuong, don_gia, ky_thu,
     ngay_bat_dau, han_nop, trang_thai, nguoi_tao_id)
VALUES
  ('Phí dịch vụ',        'BAT_BUOC',  'THEO_DIEN_TICH',  NULL, 8500, '2026-09',
   '2026-09-01', '2026-09-20', 'DANG_THU', 1),
  ('Phí quản lý',        'BAT_BUOC',  'THEO_DIEN_TICH',  NULL, 7000, '2026-09',
   '2026-09-01', '2026-09-20', 'DANG_THU', 1),
  ('Quỹ vì người nghèo', 'TU_NGUYEN', 'SO_TIEN_CO_DINH', NULL,    0, '2026-09',
   '2026-09-01', '2026-10-31', 'DANG_THU', 1),
  ('Phí dịch vụ',        'BAT_BUOC',  'THEO_DIEN_TICH',  NULL, 8500, '2026-08',
   '2026-08-01', '2026-08-20', 'DA_DONG',  1);

-- Phi dich vu thang 9: dien tich x 8.500
INSERT INTO phai_thu (khoan_thu_id, ho_khau_id, so_tien_phai_nop) VALUES
  (1, 1,  382500),   -- K101   45,00 m2
  (1, 2,  641750),   -- 0601   75,50 m2
  (1, 3,  782000),   -- 0602   92,00 m2
  (1, 4,  578000),   -- 0603   68,00 m2
  (1, 5,  641750),   -- 1201   75,50 m2
  (1, 6,  782000),   -- 1202   92,00 m2
  (1, 7,  580805),   -- 1203   68,33 m2
  (1, 8,  935000),   -- 1801  110,00 m2
  (1, 9, 1530000);   -- 3001  180,00 m2

-- Phi quan ly thang 9: dien tich x 7.000
INSERT INTO phai_thu (khoan_thu_id, ho_khau_id, so_tien_phai_nop) VALUES
  (2, 1,  315000),
  (2, 2,  528500),
  (2, 3,  644000),
  (2, 4,  476000),
  (2, 5,  528500),
  (2, 6,  644000),
  (2, 7,  478310),
  (2, 8,  770000),
  (2, 9, 1260000);

-- Phi dich vu thang 8 (ky da dong, moi ho deu da nop du)
INSERT INTO phai_thu
    (khoan_thu_id, ho_khau_id, so_tien_phai_nop, so_tien_da_nop, trang_thai)
VALUES
  (4, 1,  382500,  382500, 'DA_NOP_DU'),
  (4, 2,  641750,  641750, 'DA_NOP_DU'),
  (4, 3,  782000,  782000, 'DA_NOP_DU'),
  (4, 4,  578000,  578000, 'DA_NOP_DU'),
  (4, 5,  641750,  641750, 'DA_NOP_DU'),
  (4, 6,  782000,  782000, 'DA_NOP_DU'),
  (4, 7,  580805,  580805, 'DA_NOP_DU'),
  (4, 8,  935000,  935000, 'DA_NOP_DU'),
  (4, 9, 1530000, 1530000, 'DA_NOP_DU');

-- ---------------------------------------------------------------------
-- Phieu thu ky 2026-09
--
-- Co du ba trang thai de man hinh thong ke co gi de hien:
--   - HK002, HK003, HK009 da nop du phi dich vu
--   - HK004 moi nop mot phan
--   - Cac ho con lai chua nop
-- ---------------------------------------------------------------------
INSERT INTO phieu_thu
    (ma_phieu, phai_thu_id, khoan_thu_id, ho_khau_id, so_tien,
     ngay_nop, hinh_thuc, nguoi_thu_id, ghi_chu)
VALUES
  ('PT202609-0001',  2, 1, 2,  641750, '2026-09-05', 'TIEN_MAT',     2, NULL),
  ('PT202609-0002',  3, 1, 3,  782000, '2026-09-06', 'CHUYEN_KHOAN', 2, NULL),
  ('PT202609-0003',  9, 1, 9, 1530000, '2026-09-08', 'CHUYEN_KHOAN', 2, NULL),
  ('PT202609-0004',  4, 1, 4,  300000, '2026-09-10', 'TIEN_MAT',     2,
   'Nộp trước một phần, phần còn lại hẹn cuối tháng'),
  ('PT202609-0005', 11, 2, 2,  528500, '2026-09-05', 'TIEN_MAT',     2, NULL),
  ('PT202609-0006', 12, 2, 3,  644000, '2026-09-06', 'CHUYEN_KHOAN', 2, NULL);

-- Cap nhat so da nop cho dung voi cac phieu thu o tren.
-- Trong ung dung, buoc nay do ThuPhiService lam trong cung transaction voi
-- viec chen phieu thu - o day chi la du lieu mau nen phai cap nhat tay.
UPDATE phai_thu SET so_tien_da_nop =  641750, trang_thai = 'DA_NOP_DU'    WHERE id = 2;
UPDATE phai_thu SET so_tien_da_nop =  782000, trang_thai = 'DA_NOP_DU'    WHERE id = 3;
UPDATE phai_thu SET so_tien_da_nop = 1530000, trang_thai = 'DA_NOP_DU'    WHERE id = 9;
UPDATE phai_thu SET so_tien_da_nop =  300000, trang_thai = 'NOP_MOT_PHAN' WHERE id = 4;
UPDATE phai_thu SET so_tien_da_nop =  528500, trang_thai = 'DA_NOP_DU'    WHERE id = 11;
UPDATE phai_thu SET so_tien_da_nop =  644000, trang_thai = 'DA_NOP_DU'    WHERE id = 12;

-- Cac khoan dong gop tu nguyen: khong co dong phai_thu, chi co phieu thu
INSERT INTO phieu_thu
    (ma_phieu, phai_thu_id, khoan_thu_id, ho_khau_id, so_tien,
     ngay_nop, hinh_thuc, nguoi_thu_id, ghi_chu)
VALUES
  ('PT202609-0007', NULL, 3, 2,  500000, '2026-09-12', 'TIEN_MAT',     2, NULL),
  ('PT202609-0008', NULL, 3, 3,  200000, '2026-09-12', 'TIEN_MAT',     2, NULL),
  ('PT202609-0009', NULL, 3, 9, 2000000, '2026-09-15', 'CHUYEN_KHOAN', 1, NULL),
  ('PT202609-0010', NULL, 3, 6,  300000, '2026-09-16', 'TIEN_MAT',     2, NULL);

-- Phieu thu ky thang 8
INSERT INTO phieu_thu
    (ma_phieu, phai_thu_id, khoan_thu_id, ho_khau_id, so_tien,
     ngay_nop, hinh_thuc, nguoi_thu_id)
VALUES
  ('PT202608-0001', 19, 4, 1,  382500, '2026-08-08', 'TIEN_MAT',     2),
  ('PT202608-0002', 20, 4, 2,  641750, '2026-08-08', 'TIEN_MAT',     2),
  ('PT202608-0003', 21, 4, 3,  782000, '2026-08-09', 'CHUYEN_KHOAN', 2),
  ('PT202608-0004', 22, 4, 4,  578000, '2026-08-10', 'TIEN_MAT',     2),
  ('PT202608-0005', 23, 4, 5,  641750, '2026-08-10', 'TIEN_MAT',     2),
  ('PT202608-0006', 24, 4, 6,  782000, '2026-08-12', 'CHUYEN_KHOAN', 2),
  ('PT202608-0007', 25, 4, 7,  580805, '2026-08-14', 'TIEN_MAT',     2),
  ('PT202608-0008', 26, 4, 8,  935000, '2026-08-15', 'TIEN_MAT',     2),
  ('PT202608-0009', 27, 4, 9, 1530000, '2026-08-15', 'CHUYEN_KHOAN', 1);

-- ---------------------------------------------------------------------
-- Hoa don dien, nuoc, internet thu ho (v2.0) - ky 2026-10 va 2026-11
-- ---------------------------------------------------------------------
INSERT INTO hoa_don_dich_vu (ho_khau_id, loai, ky, so_tien, ngay_thong_bao) VALUES
  (1, 'DIEN',     '2026-10',  612000, '2026-11-05'),
  (1, 'NUOC',     '2026-10',   98000, '2026-11-05'),
  (2, 'DIEN',     '2026-10',  845000, '2026-11-05'),
  (2, 'NUOC',     '2026-10',  156000, '2026-11-05'),
  (2, 'INTERNET', '2026-10',  220000, '2026-11-05'),
  (3, 'DIEN',     '2026-10',  930500, '2026-11-05'),
  (3, 'NUOC',     '2026-10',  187000, '2026-11-05'),
  (9, 'DIEN',     '2026-10', 2150000, '2026-11-05'),
  (9, 'INTERNET', '2026-10',  330000, '2026-11-05'),
  (1, 'DIEN',     '2026-11',  587000, '2026-12-05'),
  (2, 'DIEN',     '2026-11',  792000, '2026-12-05'),
  (2, 'NUOC',     '2026-11',  149000, '2026-12-05'),
  (2, 'INTERNET', '2026-11',  220000, '2026-12-05'),
  (3, 'DIEN',     '2026-11',  901000, '2026-12-05'),
  (5, 'DIEN',     '2026-11',  455000, '2026-12-05'),
  (9, 'DIEN',     '2026-11', 1985000, '2026-12-05');

-- ---------------------------------------------------------------------
-- Kiem tra nhanh sau khi chay xong
-- ---------------------------------------------------------------------
SELECT 'So ho dang o'      AS chi_tieu, COUNT(*) AS gia_tri FROM ho_khau  WHERE trang_thai = 'DANG_O'
UNION ALL
SELECT 'So nhan khau',     COUNT(*) FROM nhan_khau WHERE trang_thai IN ('THUONG_TRU','TAM_VANG')
UNION ALL
SELECT 'So khoan thu',     COUNT(*) FROM khoan_thu
UNION ALL
SELECT 'So dong phai thu', COUNT(*) FROM phai_thu
UNION ALL
SELECT 'So phieu thu',     COUNT(*) FROM phieu_thu
UNION ALL
SELECT 'So phuong tien',   COUNT(*) FROM phuong_tien
UNION ALL
SELECT 'So hoa don dv',    COUNT(*) FROM hoa_don_dich_vu;
