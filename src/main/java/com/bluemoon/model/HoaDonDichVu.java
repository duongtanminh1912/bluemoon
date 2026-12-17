package com.bluemoon.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Hoa don dien, nuoc, internet ma Ban quan tri thu ho nha cung cap (v2.0).
 *
 * Khac voi khoan thu, so tien moi ho moi thang mot khac (theo chi so cong to),
 * nen moi dong la mot so tien cu the do nguoi dung nhap. Moi ho chi co toi da
 * mot hoa don cho moi loai trong moi ky (rang buoc uq_ho_loai_ky).
 */
public class HoaDonDichVu {

    public static final String DIEN     = "DIEN";
    public static final String NUOC     = "NUOC";
    public static final String INTERNET = "INTERNET";

    private int id;
    private int hoKhauId;
    private String loai = DIEN;
    private String ky;
    private BigDecimal soTien;
    private LocalDate ngayThongBao;

    // Lay tu bang ho_khau va can_ho khi JOIN
    private String maHoKhau;
    private String soCanHo;

    public int getId()                        { return id; }
    public void setId(int id)                 { this.id = id; }

    public int getHoKhauId()                  { return hoKhauId; }
    public void setHoKhauId(int v)            { this.hoKhauId = v; }

    public String getLoai()                   { return loai; }
    public void setLoai(String v)             { this.loai = v; }

    public String getKy()                     { return ky; }
    public void setKy(String v)               { this.ky = v; }

    public BigDecimal getSoTien()             { return soTien; }
    public void setSoTien(BigDecimal v)       { this.soTien = v; }

    public LocalDate getNgayThongBao()        { return ngayThongBao; }
    public void setNgayThongBao(LocalDate v)  { this.ngayThongBao = v; }

    public String getMaHoKhau()               { return maHoKhau; }
    public void setMaHoKhau(String v)         { this.maHoKhau = v; }

    public String getSoCanHo()                { return soCanHo; }
    public void setSoCanHo(String v)          { this.soCanHo = v; }

    public String getTenLoai() {
        return tenLoai(loai);
    }

    public static String tenLoai(String loai) {
        if (loai == null) {
            return "";
        }
        return switch (loai) {
            case DIEN     -> "Điện";
            case NUOC     -> "Nước";
            case INTERNET -> "Internet";
            default       -> loai;
        };
    }
}
