package com.bluemoon.model;

import java.time.LocalDate;

/** Mot lan bien dong nhan khau: chuyen den, chuyen di, sinh, tu, tach ho. */
public class BienDongNhanKhau {

    public static final String CHUYEN_DEN = "CHUYEN_DEN";
    public static final String CHUYEN_DI  = "CHUYEN_DI";
    public static final String SINH       = "SINH";
    public static final String TU         = "TU";
    public static final String TACH_HO    = "TACH_HO";

    private int id;
    private int nhanKhauId;
    private String loaiBienDong;
    private LocalDate ngayBienDong;
    private Integer hoKhauCuId;
    private Integer hoKhauMoiId;
    private String ghiChu;

    // Lay tu bang nhan_khau khi JOIN
    private String tenNhanKhau;

    public int getId()                        { return id; }
    public void setId(int id)                 { this.id = id; }

    public int getNhanKhauId()                { return nhanKhauId; }
    public void setNhanKhauId(int v)          { this.nhanKhauId = v; }

    public String getLoaiBienDong()           { return loaiBienDong; }
    public void setLoaiBienDong(String v)     { this.loaiBienDong = v; }

    public LocalDate getNgayBienDong()        { return ngayBienDong; }
    public void setNgayBienDong(LocalDate v)  { this.ngayBienDong = v; }

    public Integer getHoKhauCuId()            { return hoKhauCuId; }
    public void setHoKhauCuId(Integer v)      { this.hoKhauCuId = v; }

    public Integer getHoKhauMoiId()           { return hoKhauMoiId; }
    public void setHoKhauMoiId(Integer v)     { this.hoKhauMoiId = v; }

    public String getGhiChu()                 { return ghiChu; }
    public void setGhiChu(String v)           { this.ghiChu = v; }

    public String getTenNhanKhau()            { return tenNhanKhau; }
    public void setTenNhanKhau(String v)      { this.tenNhanKhau = v; }

    /** Ten loai bien dong hien thi tren giao dien. */
    public String getTenLoai() {
        return switch (loaiBienDong == null ? "" : loaiBienDong) {
            case CHUYEN_DEN -> "Chuyển đến";
            case CHUYEN_DI  -> "Chuyển đi";
            case SINH       -> "Sinh";
            case TU         -> "Tử";
            case TACH_HO    -> "Tách hộ";
            default         -> loaiBienDong;
        };
    }
}
