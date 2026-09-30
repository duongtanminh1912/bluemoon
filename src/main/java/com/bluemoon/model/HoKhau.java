package com.bluemoon.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Ho gia dinh - don vi nop tien.
 *
 * Ngoai cac cot cua bang ho_khau, lop nay con giu vai truong lay tu bang khac
 * (so can ho, dien tich, ten chu ho, so nhan khau) de bang danh sach tren giao
 * dien hien duoc ngay ma khong phai truy van them cho tung dong.
 */
public class HoKhau {

    public static final String DANG_O       = "DANG_O";
    public static final String DA_CHUYEN_DI = "DA_CHUYEN_DI";

    private int id;
    private String maHoKhau;
    private int canHoId;
    private Integer chuHoId;
    private LocalDate ngayLap;
    private String trangThai = DANG_O;

    // Lay tu bang can_ho va nhan_khau khi JOIN
    private String soCanHo;
    private int tang;
    private BigDecimal dienTich;
    private String tenChuHo;
    private int soNhanKhau;

    /** So luong phuong tien dung de tinh phi gui xe (v2.0). */
    private int soLuongTinhPhi;

    public int getId()                      { return id; }
    public void setId(int id)               { this.id = id; }

    public String getMaHoKhau()             { return maHoKhau; }
    public void setMaHoKhau(String v)       { this.maHoKhau = v; }

    public int getCanHoId()                 { return canHoId; }
    public void setCanHoId(int v)           { this.canHoId = v; }

    public Integer getChuHoId()             { return chuHoId; }
    public void setChuHoId(Integer v)       { this.chuHoId = v; }

    public LocalDate getNgayLap()           { return ngayLap; }
    public void setNgayLap(LocalDate v)     { this.ngayLap = v; }

    public String getTrangThai()            { return trangThai; }
    public void setTrangThai(String v)      { this.trangThai = v; }

    public String getSoCanHo()              { return soCanHo; }
    public void setSoCanHo(String v)        { this.soCanHo = v; }

    public int getTang()                    { return tang; }
    public void setTang(int v)              { this.tang = v; }

    public BigDecimal getDienTich()         { return dienTich; }
    public void setDienTich(BigDecimal v)   { this.dienTich = v; }

    public String getTenChuHo()             { return tenChuHo; }
    public void setTenChuHo(String v)       { this.tenChuHo = v; }

    public int getSoNhanKhau()              { return soNhanKhau; }
    public void setSoNhanKhau(int v)        { this.soNhanKhau = v; }

    public int getSoLuongTinhPhi()          { return soLuongTinhPhi; }
    public void setSoLuongTinhPhi(int v)    { this.soLuongTinhPhi = v; }

    @Override
    public String toString() {
        return soCanHo + " - " + (tenChuHo == null ? "chưa có chủ hộ" : tenChuHo);
    }
}
