package com.bluemoon.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Mot khoan thu trong danh muc.
 *
 * Toan bo cac loai phi cua chung cu dung chung bang nay. Cot cachTinh quyet
 * dinh cong thuc ra so tien phai nop, nho vay them mot loai phi moi khong phai
 * sua cau truc bang.
 */
public class KhoanThu {

    public static final String BAT_BUOC  = "BAT_BUOC";
    public static final String TU_NGUYEN = "TU_NGUYEN";

    public static final String THEO_DIEN_TICH  = "THEO_DIEN_TICH";
    public static final String THEO_SO_LUONG   = "THEO_SO_LUONG";
    public static final String SO_TIEN_CO_DINH = "SO_TIEN_CO_DINH";

    public static final String DANG_THU = "DANG_THU";
    public static final String DA_DONG  = "DA_DONG";

    /** Gia tri cua cot doi_tuong, khop voi ENUM loai_xe cua bang phuong_tien. */
    public static final String XE_MAY = "XE_MAY";
    public static final String O_TO   = "O_TO";

    private int id;
    private String tenKhoanThu;
    private String loai = BAT_BUOC;
    private String cachTinh = THEO_DIEN_TICH;
    /** Chi dung khi cachTinh = THEO_SO_LUONG: dem loai xe nao (XE_MAY / O_TO). */
    private String doiTuong;
    private BigDecimal donGia = BigDecimal.ZERO;
    private String kyThu;
    private LocalDate ngayBatDau;
    private LocalDate hanNop;
    private String trangThai = DANG_THU;
    private String ghiChu;
    private int nguoiTaoId;
    private LocalDateTime ngayTao;

    public int getId()                       { return id; }
    public void setId(int id)                { this.id = id; }

    public String getTenKhoanThu()           { return tenKhoanThu; }
    public void setTenKhoanThu(String v)     { this.tenKhoanThu = v; }

    public String getLoai()                  { return loai; }
    public void setLoai(String v)            { this.loai = v; }

    public String getCachTinh()              { return cachTinh; }
    public void setCachTinh(String v)        { this.cachTinh = v; }

    public String getDoiTuong()              { return doiTuong; }
    public void setDoiTuong(String v)        { this.doiTuong = v; }

    public BigDecimal getDonGia()            { return donGia; }
    public void setDonGia(BigDecimal v)      { this.donGia = v; }

    public String getKyThu()                 { return kyThu; }
    public void setKyThu(String v)           { this.kyThu = v; }

    public LocalDate getNgayBatDau()         { return ngayBatDau; }
    public void setNgayBatDau(LocalDate v)   { this.ngayBatDau = v; }

    public LocalDate getHanNop()             { return hanNop; }
    public void setHanNop(LocalDate v)       { this.hanNop = v; }

    public String getTrangThai()             { return trangThai; }
    public void setTrangThai(String v)       { this.trangThai = v; }

    public String getGhiChu()                { return ghiChu; }
    public void setGhiChu(String v)          { this.ghiChu = v; }

    public int getNguoiTaoId()               { return nguoiTaoId; }
    public void setNguoiTaoId(int v)         { this.nguoiTaoId = v; }

    public LocalDateTime getNgayTao()        { return ngayTao; }
    public void setNgayTao(LocalDateTime v)  { this.ngayTao = v; }

    public boolean laBatBuoc() {
        return BAT_BUOC.equals(loai);
    }

    public String getTenLoai() {
        return laBatBuoc() ? "Bắt buộc" : "Tự nguyện";
    }

    public String getTenCachTinh() {
        return switch (cachTinh == null ? "" : cachTinh) {
            case THEO_DIEN_TICH  -> "Theo diện tích";
            case THEO_SO_LUONG   -> "Theo số lượng";
            case SO_TIEN_CO_DINH -> "Số tiền cố định";
            default              -> cachTinh;
        };
    }

    @Override
    public String toString() {
        return tenKhoanThu + " (" + kyThu + ")";
    }
}
