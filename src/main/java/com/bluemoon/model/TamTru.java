package com.bluemoon.model;

import java.time.LocalDate;

/** Nguoi ngoai dang ky tam tru tai mot ho, co thoi han. */
public class TamTru {

    private int id;
    private String hoTen;
    private String cccd;
    private int hoKhauId;
    private LocalDate tuNgay;
    private LocalDate denNgay;
    private String lyDo;

    // Lay tu bang ho_khau va can_ho khi JOIN
    private String soCanHo;
    private String maHoKhau;

    public int getId()                    { return id; }
    public void setId(int id)             { this.id = id; }

    public String getHoTen()              { return hoTen; }
    public void setHoTen(String v)        { this.hoTen = v; }

    public String getCccd()               { return cccd; }
    public void setCccd(String v)         { this.cccd = v; }

    public int getHoKhauId()              { return hoKhauId; }
    public void setHoKhauId(int v)        { this.hoKhauId = v; }

    public LocalDate getTuNgay()          { return tuNgay; }
    public void setTuNgay(LocalDate v)    { this.tuNgay = v; }

    public LocalDate getDenNgay()         { return denNgay; }
    public void setDenNgay(LocalDate v)   { this.denNgay = v; }

    public String getLyDo()               { return lyDo; }
    public void setLyDo(String v)         { this.lyDo = v; }

    public String getSoCanHo()            { return soCanHo; }
    public void setSoCanHo(String v)      { this.soCanHo = v; }

    public String getMaHoKhau()           { return maHoKhau; }
    public void setMaHoKhau(String v)     { this.maHoKhau = v; }

    /** Con hieu luc tinh den hom nay hay khong. */
    public boolean conHieuLuc() {
        LocalDate homNay = LocalDate.now();
        return tuNgay != null && denNgay != null
            && !homNay.isBefore(tuNgay) && !homNay.isAfter(denNgay);
    }
}
