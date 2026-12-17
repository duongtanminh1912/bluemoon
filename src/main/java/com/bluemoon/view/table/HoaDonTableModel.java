package com.bluemoon.view.table;

import com.bluemoon.model.HoaDonDichVu;
import com.bluemoon.util.CurrencyUtil;

/** Bang hoa don dien, nuoc, internet. */
public class HoaDonTableModel extends BangModel<HoaDonDichVu> {

    public HoaDonTableModel() {
        super("Kỳ", "Căn hộ", "Mã hộ", "Loại", "Số tiền", "Ngày thông báo");
    }

    @Override
    protected Object layGiaTri(HoaDonDichVu hd, int cot) {
        return switch (cot) {
            case 0 -> hd.getKy();
            case 1 -> hd.getSoCanHo();
            case 2 -> hd.getMaHoKhau();
            case 3 -> hd.getTenLoai();
            case 4 -> CurrencyUtil.tien(hd.getSoTien());
            case 5 -> CurrencyUtil.ngay(hd.getNgayThongBao());
            default -> "";
        };
    }
}
