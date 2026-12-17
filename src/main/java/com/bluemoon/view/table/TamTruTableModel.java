package com.bluemoon.view.table;

import com.bluemoon.model.TamTru;
import com.bluemoon.util.CurrencyUtil;

/** Bang danh sach nguoi dang ky tam tru. */
public class TamTruTableModel extends BangModel<TamTru> {

    public TamTruTableModel() {
        super("Họ tên", "CCCD", "Căn hộ", "Từ ngày", "Đến ngày", "Hiệu lực", "Lý do");
    }

    @Override
    protected Object layGiaTri(TamTru tt, int cot) {
        return switch (cot) {
            case 0 -> tt.getHoTen();
            case 1 -> tt.getCccd() == null ? "" : tt.getCccd();
            case 2 -> tt.getSoCanHo();
            case 3 -> CurrencyUtil.ngay(tt.getTuNgay());
            case 4 -> CurrencyUtil.ngay(tt.getDenNgay());
            case 5 -> tt.conHieuLuc() ? "Còn hiệu lực" : "Hết hạn";
            case 6 -> tt.getLyDo() == null ? "" : tt.getLyDo();
            default -> "";
        };
    }
}
