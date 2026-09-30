package com.bluemoon.view.table;

import com.bluemoon.model.BienDongNhanKhau;
import com.bluemoon.util.CurrencyUtil;

/** Bang lich su bien dong nhan khau. */
public class BienDongTableModel extends BangModel<BienDongNhanKhau> {

    public BienDongTableModel() {
        super("Ngày", "Nhân khẩu", "Loại biến động", "Ghi chú");
    }

    @Override
    protected Object layGiaTri(BienDongNhanKhau bd, int cot) {
        return switch (cot) {
            case 0 -> CurrencyUtil.ngay(bd.getNgayBienDong());
            case 1 -> bd.getTenNhanKhau();
            case 2 -> bd.getTenLoai();
            case 3 -> bd.getGhiChu() == null ? "" : bd.getGhiChu();
            default -> "";
        };
    }
}
