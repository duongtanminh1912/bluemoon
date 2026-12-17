-- =====================================================================
--  BlueMoon - Phan mem quan ly thu phi chung cu
--  Script tao co so du lieu. Chay truoc 02_du_lieu_mau.sql
--  Yeu cau: MySQL 8.0.16 tro len (dung rang buoc CHECK)
-- =====================================================================

DROP DATABASE IF EXISTS bluemoon;
CREATE DATABASE bluemoon
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE bluemoon;

-- ---------------------------------------------------------------------
-- 1. Tai khoan dang nhap cua Ban quan tri
-- ---------------------------------------------------------------------
CREATE TABLE tai_khoan (
  id              INT AUTO_INCREMENT PRIMARY KEY,
  ten_dang_nhap   VARCHAR(50)  NOT NULL UNIQUE,
  mat_khau_hash   VARCHAR(255) NOT NULL,
  ho_ten          VARCHAR(100) NOT NULL,
  so_dien_thoai   VARCHAR(15),
  email           VARCHAR(100),
  vai_tro         ENUM('TRUONG_BAN','KE_TOAN') NOT NULL DEFAULT 'KE_TOAN',
  trang_thai      TINYINT(1) NOT NULL DEFAULT 1,
  ngay_tao        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 2. Can ho vat ly. Dien tich o day la can cu tinh phi dich vu, quan ly
-- ---------------------------------------------------------------------
CREATE TABLE can_ho (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  so_can_ho   VARCHAR(20) NOT NULL UNIQUE,
  tang        INT NOT NULL,
  dien_tich   DECIMAL(8,2) NOT NULL,
  loai        ENUM('KIOT','CAN_HO','PENTHOUSE') NOT NULL DEFAULT 'CAN_HO',
  trang_thai  ENUM('DANG_O','TRONG') NOT NULL DEFAULT 'TRONG',
  CONSTRAINT chk_dien_tich CHECK (dien_tich > 0),
  CONSTRAINT chk_tang      CHECK (tang BETWEEN 1 AND 30)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 3. Ho gia dinh - don vi nop tien
-- ---------------------------------------------------------------------
CREATE TABLE ho_khau (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  ma_ho_khau  VARCHAR(20) NOT NULL UNIQUE,
  can_ho_id   INT NOT NULL,
  chu_ho_id   INT NULL,
  ngay_lap    DATE NOT NULL,
  trang_thai  ENUM('DANG_O','DA_CHUYEN_DI') NOT NULL DEFAULT 'DANG_O',
  CONSTRAINT fk_hokhau_canho FOREIGN KEY (can_ho_id) REFERENCES can_ho(id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 4. Nhan khau - nguoi trong ho
-- ---------------------------------------------------------------------
CREATE TABLE nhan_khau (
  id               INT AUTO_INCREMENT PRIMARY KEY,
  ho_ten           VARCHAR(100) NOT NULL,
  ngay_sinh        DATE,
  gioi_tinh        ENUM('NAM','NU','KHAC'),
  cccd             VARCHAR(12) UNIQUE,
  so_dien_thoai    VARCHAR(15),
  ho_khau_id       INT,
  quan_he_chu_ho   VARCHAR(30),
  ngay_them        DATE NOT NULL,
  trang_thai       ENUM('THUONG_TRU','TAM_VANG','DA_CHUYEN_DI','DA_MAT')
                   NOT NULL DEFAULT 'THUONG_TRU',
  CONSTRAINT fk_nhankhau_hokhau FOREIGN KEY (ho_khau_id)
      REFERENCES ho_khau(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- Chu ho tro nguoc ve nhan_khau, nen phai them khoa ngoai sau.
-- UNIQUE: mot nguoi chi lam chu mot ho (NULL thi khong tinh trung).
ALTER TABLE ho_khau
  ADD CONSTRAINT fk_hokhau_chuho
  FOREIGN KEY (chu_ho_id) REFERENCES nhan_khau(id),
  ADD CONSTRAINT uq_hokhau_chuho UNIQUE (chu_ho_id);

-- ---------------------------------------------------------------------
-- 5. Bien dong nhan khau: chuyen den, chuyen di, sinh, tu, tach ho
-- ---------------------------------------------------------------------
CREATE TABLE bien_dong_nhan_khau (
  id              INT AUTO_INCREMENT PRIMARY KEY,
  nhan_khau_id    INT NOT NULL,
  loai_bien_dong  ENUM('CHUYEN_DEN','CHUYEN_DI','SINH','TU','TACH_HO') NOT NULL,
  ngay_bien_dong  DATE NOT NULL,
  ho_khau_cu_id   INT NULL,
  ho_khau_moi_id  INT NULL,
  ghi_chu         VARCHAR(255),
  CONSTRAINT fk_biendong_nhankhau FOREIGN KEY (nhan_khau_id)
      REFERENCES nhan_khau(id) ON DELETE CASCADE,
  CONSTRAINT fk_biendong_hokhau_cu  FOREIGN KEY (ho_khau_cu_id)
      REFERENCES ho_khau(id) ON DELETE SET NULL,
  CONSTRAINT fk_biendong_hokhau_moi FOREIGN KEY (ho_khau_moi_id)
      REFERENCES ho_khau(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 6. Tam tru - nguoi ngoai o nho tai mot ho
-- ---------------------------------------------------------------------
CREATE TABLE tam_tru (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  ho_ten      VARCHAR(100) NOT NULL,
  cccd        VARCHAR(12),
  ho_khau_id  INT NOT NULL,
  tu_ngay     DATE NOT NULL,
  den_ngay    DATE NOT NULL,
  ly_do       VARCHAR(255),
  CONSTRAINT fk_tamtru_hokhau FOREIGN KEY (ho_khau_id)
      REFERENCES ho_khau(id) ON DELETE CASCADE,
  CONSTRAINT chk_tamtru_ngay CHECK (den_ngay >= tu_ngay)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 7. Tam vang - nhan khau vang mat co thoi han
-- ---------------------------------------------------------------------
CREATE TABLE tam_vang (
  id            INT AUTO_INCREMENT PRIMARY KEY,
  nhan_khau_id  INT NOT NULL,
  tu_ngay       DATE NOT NULL,
  den_ngay      DATE NOT NULL,
  noi_den       VARCHAR(255),
  ly_do         VARCHAR(255),
  CONSTRAINT fk_tamvang_nhankhau FOREIGN KEY (nhan_khau_id)
      REFERENCES nhan_khau(id) ON DELETE CASCADE,
  CONSTRAINT chk_tamvang_ngay CHECK (den_ngay >= tu_ngay)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 8. Danh muc khoan thu
--    cach_tinh quyet dinh cong thuc ra so tien phai nop cua tung ho:
--      THEO_DIEN_TICH   -> dien_tich can ho x don_gia
--      THEO_SO_LUONG    -> so phuong tien x don_gia   (v2.0)
--      SO_TIEN_CO_DINH  -> don_gia
--
--    doi_tuong chi dung khi cach_tinh = THEO_SO_LUONG, cho biet dem loai xe
--    nao: 'XE_MAY' hay 'O_TO'. Cac cach tinh khac de NULL.
-- ---------------------------------------------------------------------
CREATE TABLE khoan_thu (
  id             INT AUTO_INCREMENT PRIMARY KEY,
  ten_khoan_thu  VARCHAR(150) NOT NULL,
  loai           ENUM('BAT_BUOC','TU_NGUYEN') NOT NULL,
  cach_tinh      ENUM('THEO_DIEN_TICH','THEO_SO_LUONG','SO_TIEN_CO_DINH')
                 NOT NULL,
  doi_tuong      VARCHAR(20) NULL,
  don_gia        DECIMAL(12,2) NOT NULL DEFAULT 0,
  ky_thu         VARCHAR(20) NOT NULL,
  ngay_bat_dau   DATE NOT NULL,
  han_nop        DATE NOT NULL,
  trang_thai     ENUM('DANG_THU','DA_DONG') NOT NULL DEFAULT 'DANG_THU',
  ghi_chu        VARCHAR(255),
  nguoi_tao_id   INT NOT NULL,
  ngay_tao       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uq_ten_ky UNIQUE (ten_khoan_thu, ky_thu),
  CONSTRAINT fk_khoanthu_taikhoan FOREIGN KEY (nguoi_tao_id)
      REFERENCES tai_khoan(id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 9. Phai thu - nghia vu cua mot ho voi mot khoan thu
--    Chi sinh cho khoan BAT_BUOC. Khoan tu nguyen khong co dong nao o day.
--    so_tien_da_nop luu du de tra loi nhanh "ho nao con no", duoc cap nhat
--    trong cung transaction voi phieu thu.
-- ---------------------------------------------------------------------
CREATE TABLE phai_thu (
  id                INT AUTO_INCREMENT PRIMARY KEY,
  khoan_thu_id      INT NOT NULL,
  ho_khau_id        INT NOT NULL,
  so_tien_phai_nop  DECIMAL(12,2) NOT NULL,
  so_tien_da_nop    DECIMAL(12,2) NOT NULL DEFAULT 0,
  trang_thai        ENUM('CHUA_NOP','NOP_MOT_PHAN','DA_NOP_DU')
                    NOT NULL DEFAULT 'CHUA_NOP',
  CONSTRAINT uq_khoan_ho UNIQUE (khoan_thu_id, ho_khau_id),
  CONSTRAINT fk_phaithu_khoanthu FOREIGN KEY (khoan_thu_id)
      REFERENCES khoan_thu(id) ON DELETE CASCADE,
  CONSTRAINT fk_phaithu_hokhau FOREIGN KEY (ho_khau_id)
      REFERENCES ho_khau(id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 10. Phieu thu - mot lan nop tien co that
--     phai_thu_id NULL khi la khoan dong gop tu nguyen.
--     Khong xoa cung: huy thi dat da_huy = 1 de giu lai vet.
-- ---------------------------------------------------------------------
CREATE TABLE phieu_thu (
  id            INT AUTO_INCREMENT PRIMARY KEY,
  ma_phieu      VARCHAR(20) NOT NULL UNIQUE,
  phai_thu_id   INT NULL,
  khoan_thu_id  INT NOT NULL,
  ho_khau_id    INT NOT NULL,
  so_tien       DECIMAL(12,2) NOT NULL,
  ngay_nop      DATE NOT NULL,
  hinh_thuc     ENUM('TIEN_MAT','CHUYEN_KHOAN') NOT NULL DEFAULT 'TIEN_MAT',
  nguoi_thu_id  INT NOT NULL,
  ghi_chu       VARCHAR(255),
  da_huy        TINYINT(1) NOT NULL DEFAULT 0,
  ly_do_huy     VARCHAR(255) NULL,
  ngay_huy      DATETIME NULL,
  nguoi_huy_id  INT NULL,
  ngay_tao      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_phieuthu_phaithu  FOREIGN KEY (phai_thu_id)
      REFERENCES phai_thu(id),
  CONSTRAINT fk_phieuthu_khoanthu FOREIGN KEY (khoan_thu_id)
      REFERENCES khoan_thu(id),
  CONSTRAINT fk_phieuthu_hokhau   FOREIGN KEY (ho_khau_id)
      REFERENCES ho_khau(id),
  CONSTRAINT fk_phieuthu_taikhoan FOREIGN KEY (nguoi_thu_id)
      REFERENCES tai_khoan(id),
  CONSTRAINT fk_phieuthu_nguoihuy FOREIGN KEY (nguoi_huy_id)
      REFERENCES tai_khoan(id),
  CONSTRAINT chk_so_tien CHECK (so_tien > 0)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 11. v2.0 - phuong tien de tinh phi gui xe
-- ---------------------------------------------------------------------
CREATE TABLE phuong_tien (
  id            INT AUTO_INCREMENT PRIMARY KEY,
  ho_khau_id    INT NOT NULL,
  bien_so       VARCHAR(15) NOT NULL UNIQUE,
  loai_xe       ENUM('XE_MAY','O_TO') NOT NULL,
  ngay_dang_ky  DATE NOT NULL,
  ngay_ngung    DATE NULL,
  CONSTRAINT fk_phuongtien_hokhau FOREIGN KEY (ho_khau_id)
      REFERENCES ho_khau(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 12. v2.0 - hoa don dien, nuoc, internet thu ho
-- ---------------------------------------------------------------------
CREATE TABLE hoa_don_dich_vu (
  id               INT AUTO_INCREMENT PRIMARY KEY,
  ho_khau_id       INT NOT NULL,
  loai             ENUM('DIEN','NUOC','INTERNET') NOT NULL,
  ky               VARCHAR(20) NOT NULL,
  so_tien          DECIMAL(12,2) NOT NULL,
  ngay_thong_bao   DATE NOT NULL,
  CONSTRAINT uq_ho_loai_ky UNIQUE (ho_khau_id, loai, ky),
  CONSTRAINT fk_hoadon_hokhau FOREIGN KEY (ho_khau_id)
      REFERENCES ho_khau(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Chi muc phuc vu tim kiem va thong ke
-- ---------------------------------------------------------------------
CREATE INDEX idx_phai_thu_trang_thai ON phai_thu(trang_thai);
CREATE INDEX idx_phai_thu_ho         ON phai_thu(ho_khau_id);
CREATE INDEX idx_phieu_thu_ngay      ON phieu_thu(ngay_nop);
CREATE INDEX idx_phieu_thu_ho        ON phieu_thu(ho_khau_id);
CREATE INDEX idx_khoan_thu_ky        ON khoan_thu(ky_thu);
CREATE INDEX idx_nhan_khau_ho        ON nhan_khau(ho_khau_id);
CREATE INDEX idx_nhan_khau_ten       ON nhan_khau(ho_ten);
