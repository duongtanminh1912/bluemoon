package com.bluemoon.model;

import java.math.BigDecimal;

/** Can ho vat ly. Dien tich la can cu tinh phi dich vu va phi quan ly. */
public class CanHo {

    public static final String KIOT      = "KIOT";
    public static final String CAN_HO    = "CAN_HO";
    public static final String PENTHOUSE = "PENTHOUSE";

    private int id;
    private String soCanHo;
    private int tang;
    private BigDecimal dienTich;
    private String loai = CAN_HO;
    private String trangThai = "TRONG";

    public int getId()                    { return id; }
    public void setId(int id)             { this.id = id; }

    public String getSoCanHo()            { return soCanHo; }
    public void setSoCanHo(String v)      { this.soCanHo = v; }

    public int getTang()                  { return tang; }
    public void setTang(int v)            { this.tang = v; }

    public BigDecimal getDienTich()       { return dienTich; }
    public void setDienTich(BigDecimal v) { this.dienTich = v; }

    public String getLoai()               { return loai; }
    public void setLoai(String v)         { this.loai = v; }

    public String getTrangThai()          { return trangThai; }
    public void setTrangThai(String v)    { this.trangThai = v; }

    @Override
    public String toString() {
        return soCanHo + " (" + dienTich + " m²)";
    }
}
