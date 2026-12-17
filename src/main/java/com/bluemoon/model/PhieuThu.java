package com.bluemoon.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Mot lan nop tien co that.
 *
 * phaiThuId co the NULL khi la khoan dong gop tu nguyen, vi khoan do khong sinh
 * dong phai thu nao. Khi do khoanThuId va hoKhauId van du de biet ai nop cho
 * khoan gi.
 */
public class PhieuThu {

    public static final String TIEN_MAT      = "TIEN_MAT";
    public static final String CHUYEN_KHOAN  = "CHUYEN_KHOAN";

    private int id;
    private String maPhieu;
    private Integer phaiThuId;
    private int khoanThuId;
    private int hoKhauId;
    private BigDecimal soTien;
    private LocalDate ngayNop;
    private String hinhThuc = TIEN_MAT;
    private int nguoiThuId;
    private String ghiChu;
    private boolean daHuy;
    private LocalDateTime ngayTao;

    // Lay tu bang khac khi JOIN
    private String tenKhoanThu;
    private String kyThu;
    private String soCanHo;
    private String maHoKhau;
    private String tenChuHo;
    private String tenNguoiThu;

    public int getId()                        { return id; }
    public void setId(int id)                 { this.id = id; }

    public String getMaPhieu()                { return maPhieu; }
    public void setMaPhieu(String v)          { this.maPhieu = v; }

    public Integer getPhaiThuId()             { return phaiThuId; }
    public void setPhaiThuId(Integer v)       { this.phaiThuId = v; }

    public int getKhoanThuId()                { return khoanThuId; }
    public void setKhoanThuId(int v)          { this.khoanThuId = v; }

    public int getHoKhauId()                  { return hoKhauId; }
    public void setHoKhauId(int v)            { this.hoKhauId = v; }

    public BigDecimal getSoTien()             { return soTien; }
    public void setSoTien(BigDecimal v)       { this.soTien = v; }

    public LocalDate getNgayNop()             { return ngayNop; }
    public void setNgayNop(LocalDate v)       { this.ngayNop = v; }

    public String getHinhThuc()               { return hinhThuc; }
    public void setHinhThuc(String v)         { this.hinhThuc = v; }

    public int getNguoiThuId()                { return nguoiThuId; }
    public void setNguoiThuId(int v)          { this.nguoiThuId = v; }

    public String getGhiChu()                 { return ghiChu; }
    public void setGhiChu(String v)           { this.ghiChu = v; }

    /** Ly do huy phieu, luu o cot rieng ly_do_huy thay vi chen vao ghi chu. */
    private String lyDoHuy;
    public String getLyDoHuy()                { return lyDoHuy; }
    public void setLyDoHuy(String v)          { this.lyDoHuy = v; }

    public boolean isDaHuy()                  { return daHuy; }
    public void setDaHuy(boolean v)           { this.daHuy = v; }

    public LocalDateTime getNgayTao()         { return ngayTao; }
    public void setNgayTao(LocalDateTime v)   { this.ngayTao = v; }

    public String getTenKhoanThu()            { return tenKhoanThu; }
    public void setTenKhoanThu(String v)      { this.tenKhoanThu = v; }

    public String getKyThu()                  { return kyThu; }
    public void setKyThu(String v)            { this.kyThu = v; }

    public String getSoCanHo()                { return soCanHo; }
    public void setSoCanHo(String v)          { this.soCanHo = v; }

    public String getMaHoKhau()               { return maHoKhau; }
    public void setMaHoKhau(String v)         { this.maHoKhau = v; }

    public String getTenChuHo()               { return tenChuHo; }
    public void setTenChuHo(String v)         { this.tenChuHo = v; }

    public String getTenNguoiThu()            { return tenNguoiThu; }
    public void setTenNguoiThu(String v)      { this.tenNguoiThu = v; }

    public String getTenHinhThuc() {
        return TIEN_MAT.equals(hinhThuc) ? "Tiền mặt" : "Chuyển khoản";
    }

    @Override
    public String toString() {
        return maPhieu;
    }
}
