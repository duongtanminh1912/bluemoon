package com.bluemoon.view.table;

import com.bluemoon.model.PhaiThu;
import com.bluemoon.util.CurrencyUtil;

/** Bang cong no cua mot ho: khoan nao con phai nop bao nhieu. */
public class CongNoTableModel extends BangModel<PhaiThu> {

    public CongNoTableModel() {
        super("Khoản thu", "Kỳ", "Hạn nộp", "Phải nộp",
              "Đã nộp", "Còn nợ", "Trạng thái");
    }

    @Override
    protected Object layGiaTri(PhaiThu p, int cot) {
        return switch (cot) {
            case 0 -> p.getTenKhoanThu();
            case 1 -> p.getKyThu();
            case 2 -> CurrencyUtil.ngay(p.getHanNop());
            case 3 -> CurrencyUtil.so(p.getSoTienPhaiNop());
            case 4 -> CurrencyUtil.so(p.getSoTienDaNop());
            case 5 -> CurrencyUtil.so(p.getConNo());
            case 6 -> p.quaHan() ? p.getTenTrangThai() + " (quá hạn)"
                                 : p.getTenTrangThai();
            default -> "";
        };
    }
}
