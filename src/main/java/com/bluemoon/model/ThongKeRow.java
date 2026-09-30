package com.bluemoon.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Mot dong trong bang thong ke: so lieu thu duoc cua mot khoan thu. */
public class ThongKeRow {

    private String tenKhoanThu;
    private String loai;
    private String kyThu;
    private int soHo;
    private int soHoDaNop;
    private BigDecimal phaiThu = BigDecimal.ZERO;
    private BigDecimal daThu   = BigDecimal.ZERO;

    public String getTenKhoanThu()           { return tenKhoanThu; }
    public void setTenKhoanThu(String v)     { this.tenKhoanThu = v; }

    public String getLoai()                  { return loai; }
    public void setLoai(String v)            { this.loai = v; }

    public String getKyThu()                 { return kyThu; }
    public void setKyThu(String v)           { this.kyThu = v; }

    public int getSoHo()                     { return soHo; }
    public void setSoHo(int v)               { this.soHo = v; }

    public int getSoHoDaNop()                { return soHoDaNop; }
    public void setSoHoDaNop(int v)          { this.soHoDaNop = v; }

    public BigDecimal getPhaiThu()           { return phaiThu; }
    public void setPhaiThu(BigDecimal v)     { this.phaiThu = v; }

    public BigDecimal getDaThu()             { return daThu; }
    public void setDaThu(BigDecimal v)       { this.daThu = v; }

    public BigDecimal getConNo() {
        BigDecimal con = phaiThu.subtract(daThu);
        return con.signum() < 0 ? BigDecimal.ZERO : con;
    }

    public boolean laTuNguyen() {
        return KhoanThu.TU_NGUYEN.equals(loai);
    }

    /**
     * Ty le hoan thanh, tinh theo phan tram.
     *
     * Khoan tu nguyen khong co so phai thu nen khong co ty le - tra ve null de
     * bang hien o trong thay vi hien 0% (dieu do se bi hieu nham la khong ai nop).
     */
    public BigDecimal getTyLe() {
        if (laTuNguyen() || phaiThu.signum() == 0) {
            return null;
        }
        return daThu.multiply(BigDecimal.valueOf(100))
                    .divide(phaiThu, 1, RoundingMode.HALF_UP);
    }
}
