package com.bluemoon.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Nghia vu nop tien cua mot ho voi mot khoan thu.
 *
 * Day la bang tra loi cau hoi "ho nao con no bao nhieu". No ton tai ngay ca khi
 * ho chua nop dong nao, nen khong the thay the bang cach cong cac phieu thu.
 */
public class PhaiThu {

    public static final String CHUA_NOP     = "CHUA_NOP";
    public static final String NOP_MOT_PHAN = "NOP_MOT_PHAN";
    public static final String DA_NOP_DU    = "DA_NOP_DU";

    private int id;
    private int khoanThuId;
    private int hoKhauId;
    private BigDecimal soTienPhaiNop = BigDecimal.ZERO;
    private BigDecimal soTienDaNop   = BigDecimal.ZERO;
    private String trangThai = CHUA_NOP;

    // Lay tu bang khoan_thu, ho_khau, can_ho, nhan_khau khi JOIN
    private String tenKhoanThu;
    private String kyThu;
    private LocalDate hanNop;
    private String loaiKhoanThu;
    private String maHoKhau;
    private String soCanHo;
    private String tenChuHo;
    private String soDienThoaiChuHo;

    public int getId()                          { return id; }
    public void setId(int id)                   { this.id = id; }

    public int getKhoanThuId()                  { return khoanThuId; }
    public void setKhoanThuId(int v)            { this.khoanThuId = v; }

    public int getHoKhauId()                    { return hoKhauId; }
    public void setHoKhauId(int v)              { this.hoKhauId = v; }

    public BigDecimal getSoTienPhaiNop()        { return soTienPhaiNop; }
    public void setSoTienPhaiNop(BigDecimal v)  { this.soTienPhaiNop = v; }

    public BigDecimal getSoTienDaNop()          { return soTienDaNop; }
    public void setSoTienDaNop(BigDecimal v)    { this.soTienDaNop = v; }

    public String getTrangThai()                { return trangThai; }
    public void setTrangThai(String v)          { this.trangThai = v; }

    public String getTenKhoanThu()              { return tenKhoanThu; }
    public void setTenKhoanThu(String v)        { this.tenKhoanThu = v; }

    public String getKyThu()                    { return kyThu; }
    public void setKyThu(String v)              { this.kyThu = v; }

    public LocalDate getHanNop()                { return hanNop; }
    public void setHanNop(LocalDate v)          { this.hanNop = v; }

    public String getLoaiKhoanThu()             { return loaiKhoanThu; }
    public void setLoaiKhoanThu(String v)       { this.loaiKhoanThu = v; }

    public String getMaHoKhau()                 { return maHoKhau; }
    public void setMaHoKhau(String v)           { this.maHoKhau = v; }

    public String getSoCanHo()                  { return soCanHo; }
    public void setSoCanHo(String v)            { this.soCanHo = v; }

    public String getTenChuHo()                 { return tenChuHo; }
    public void setTenChuHo(String v)           { this.tenChuHo = v; }

    public String getSoDienThoaiChuHo()         { return soDienThoaiChuHo; }
    public void setSoDienThoaiChuHo(String v)   { this.soDienThoaiChuHo = v; }

    /** So tien con thieu. Khong bao gio tra ve so am. */
    public BigDecimal getConNo() {
        BigDecimal con = soTienPhaiNop.subtract(soTienDaNop);
        return con.signum() < 0 ? BigDecimal.ZERO : con;
    }

    public boolean laBatBuoc() {
        return KhoanThu.BAT_BUOC.equals(loaiKhoanThu);
    }

    public boolean quaHan() {
        return hanNop != null
            && !DA_NOP_DU.equals(trangThai)
            && hanNop.isBefore(LocalDate.now());
    }

    public String getTenTrangThai() {
        return switch (trangThai == null ? "" : trangThai) {
            case CHUA_NOP     -> "Chưa nộp";
            case NOP_MOT_PHAN -> "Nộp một phần";
            case DA_NOP_DU    -> "Đã nộp đủ";
            default           -> trangThai;
        };
    }

    /**
     * Tinh lai trang thai tu hai con so. Dung o mot cho duy nhat de moi noi
     * trong chuong trinh deu cho ra cung ket qua.
     */
    public static String tinhTrangThai(BigDecimal daNop, BigDecimal phaiNop) {
        if (daNop.signum() <= 0) {
            return CHUA_NOP;
        }
        return daNop.compareTo(phaiNop) >= 0 ? DA_NOP_DU : NOP_MOT_PHAN;
    }
}
