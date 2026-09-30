package com.bluemoon.model;

import java.time.LocalDate;

/** Mot nguoi trong ho gia dinh. */
public class NhanKhau {

    public static final String THUONG_TRU   = "THUONG_TRU";
    public static final String TAM_VANG     = "TAM_VANG";
    public static final String DA_CHUYEN_DI = "DA_CHUYEN_DI";
    public static final String DA_MAT       = "DA_MAT";

    private int id;
    private String hoTen;
    private LocalDate ngaySinh;
    private String gioiTinh;
    private String cccd;
    private String soDienThoai;
    private Integer hoKhauId;
    private String quanHeChuHo;
    private LocalDate ngayThem;
    private String trangThai = THUONG_TRU;

    // Lay tu bang ho_khau va can_ho khi JOIN
    private String maHoKhau;
    private String soCanHo;

    public int getId()                    { return id; }
    public void setId(int id)             { this.id = id; }

    public String getHoTen()              { return hoTen; }
    public void setHoTen(String v)        { this.hoTen = v; }

    public LocalDate getNgaySinh()        { return ngaySinh; }
    public void setNgaySinh(LocalDate v)  { this.ngaySinh = v; }

    public String getGioiTinh()           { return gioiTinh; }
    public void setGioiTinh(String v)     { this.gioiTinh = v; }

    public String getCccd()               { return cccd; }
    public void setCccd(String v)         { this.cccd = v; }

    public String getSoDienThoai()        { return soDienThoai; }
    public void setSoDienThoai(String v)  { this.soDienThoai = v; }

    public Integer getHoKhauId()          { return hoKhauId; }
    public void setHoKhauId(Integer v)    { this.hoKhauId = v; }

    public String getQuanHeChuHo()        { return quanHeChuHo; }
    public void setQuanHeChuHo(String v)  { this.quanHeChuHo = v; }

    public LocalDate getNgayThem()        { return ngayThem; }
    public void setNgayThem(LocalDate v)  { this.ngayThem = v; }

    public String getTrangThai()          { return trangThai; }
    public void setTrangThai(String v)    { this.trangThai = v; }

    public String getMaHoKhau()           { return maHoKhau; }
    public void setMaHoKhau(String v)     { this.maHoKhau = v; }

    public String getSoCanHo()            { return soCanHo; }
    public void setSoCanHo(String v)      { this.soCanHo = v; }

    @Override
    public String toString() {
        return hoTen;
    }
}
