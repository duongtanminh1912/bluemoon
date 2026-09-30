package com.bluemoon.model;

import java.time.LocalDate;

/** Nhan khau dang ky tam vang, co thoi han va ly do. */
public class TamVang {

    private int id;
    private int nhanKhauId;
    private LocalDate tuNgay;
    private LocalDate denNgay;
    private String noiDen;
    private String lyDo;

    // Lay tu bang nhan_khau va can_ho khi JOIN
    private String tenNhanKhau;
    private String soCanHo;

    public int getId()                    { return id; }
    public void setId(int id)             { this.id = id; }

    public int getNhanKhauId()            { return nhanKhauId; }
    public void setNhanKhauId(int v)      { this.nhanKhauId = v; }

    public LocalDate getTuNgay()          { return tuNgay; }
    public void setTuNgay(LocalDate v)    { this.tuNgay = v; }

    public LocalDate getDenNgay()         { return denNgay; }
    public void setDenNgay(LocalDate v)   { this.denNgay = v; }

    public String getNoiDen()             { return noiDen; }
    public void setNoiDen(String v)       { this.noiDen = v; }

    public String getLyDo()               { return lyDo; }
    public void setLyDo(String v)         { this.lyDo = v; }

    public String getTenNhanKhau()        { return tenNhanKhau; }
    public void setTenNhanKhau(String v)  { this.tenNhanKhau = v; }

    public String getSoCanHo()            { return soCanHo; }
    public void setSoCanHo(String v)      { this.soCanHo = v; }

    public boolean conHieuLuc() {
        LocalDate homNay = LocalDate.now();
        return tuNgay != null && denNgay != null
            && !homNay.isBefore(tuNgay) && !homNay.isAfter(denNgay);
    }
}
