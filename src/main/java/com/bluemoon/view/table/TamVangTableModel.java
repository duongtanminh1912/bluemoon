package com.bluemoon.view.table;

import com.bluemoon.model.TamVang;
import com.bluemoon.util.CurrencyUtil;

/** Bang danh sach nhan khau dang ky tam vang. */
public class TamVangTableModel extends BangModel<TamVang> {

    public TamVangTableModel() {
        super("Nhân khẩu", "Căn hộ", "Từ ngày", "Đến ngày", "Nơi đến", "Lý do");
    }

    @Override
    protected Object layGiaTri(TamVang tv, int cot) {
        return switch (cot) {
            case 0 -> tv.getTenNhanKhau();
            case 1 -> tv.getSoCanHo() == null ? "" : tv.getSoCanHo();
            case 2 -> CurrencyUtil.ngay(tv.getTuNgay());
            case 3 -> CurrencyUtil.ngay(tv.getDenNgay());
            case 4 -> tv.getNoiDen() == null ? "" : tv.getNoiDen();
            case 5 -> tv.getLyDo() == null ? "" : tv.getLyDo();
            default -> "";
        };
    }
}
