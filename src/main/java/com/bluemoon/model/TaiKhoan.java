package com.bluemoon.model;

import java.time.LocalDateTime;

/** Tai khoan dang nhap cua thanh vien Ban quan tri. */
public class TaiKhoan {

    public static final String TRUONG_BAN = "TRUONG_BAN";
    public static final String KE_TOAN     = "KE_TOAN";

    private int id;
    private String tenDangNhap;
    private String matKhauHash;
    private String hoTen;
    private String soDienThoai;
    private String email;
    private String vaiTro = KE_TOAN;
    private boolean hoatDong = true;
    private LocalDateTime ngayTao;

    public int getId()                        { return id; }
    public void setId(int id)                 { this.id = id; }

    public String getTenDangNhap()            { return tenDangNhap; }
    public void setTenDangNhap(String v)      { this.tenDangNhap = v; }

    public String getMatKhauHash()            { return matKhauHash; }
    public void setMatKhauHash(String v)      { this.matKhauHash = v; }

    public String getHoTen()                  { return hoTen; }
    public void setHoTen(String v)            { this.hoTen = v; }

    public String getSoDienThoai()            { return soDienThoai; }
    public void setSoDienThoai(String v)      { this.soDienThoai = v; }

    public String getEmail()                  { return email; }
    public void setEmail(String v)            { this.email = v; }

    public String getVaiTro()                 { return vaiTro; }
    public void setVaiTro(String v)           { this.vaiTro = v; }

    public boolean isHoatDong()               { return hoatDong; }
    public void setHoatDong(boolean v)        { this.hoatDong = v; }

    public LocalDateTime getNgayTao()         { return ngayTao; }
    public void setNgayTao(LocalDateTime v)   { this.ngayTao = v; }

    /** Ten vai tro hien thi tren giao dien. */
    public String getTenVaiTro() {
        return TRUONG_BAN.equals(vaiTro) ? "Trưởng ban" : "Kế toán";
    }

    @Override
    public String toString() {
        return hoTen + " (" + tenDangNhap + ")";
    }
}
