package com.bluemoon.view.table;

import com.bluemoon.model.ThongKeRow;
import com.bluemoon.util.CurrencyUtil;

import java.math.BigDecimal;

/** Bang thong ke theo tung khoan thu. */
public class ThongKeTableModel extends BangModel<ThongKeRow> {

    public ThongKeTableModel() {
        super("Khoản thu", "Loại", "Số hộ", "Đã nộp đủ",
              "Phải thu", "Đã thu", "Còn nợ", "Tỷ lệ");
    }

    @Override
    protected Object layGiaTri(ThongKeRow r, int cot) {
        // Khoan tu nguyen khong co so phai thu nen cac cot lien quan de trong.
        // Hien 0 se bi hieu nham la khong ai nop.
        boolean tuNguyen = r.laTuNguyen();

        return switch (cot) {
            case 0 -> r.getTenKhoanThu();
            case 1 -> tuNguyen ? "Tự nguyện" : "Bắt buộc";
            case 2 -> tuNguyen ? "—" : String.valueOf(r.getSoHo());
            case 3 -> tuNguyen ? "—" : String.valueOf(r.getSoHoDaNop());
            case 4 -> tuNguyen ? "—" : CurrencyUtil.so(r.getPhaiThu());
            case 5 -> CurrencyUtil.so(r.getDaThu());
            case 6 -> tuNguyen ? "—" : CurrencyUtil.so(r.getConNo());
            case 7 -> {
                BigDecimal tyLe = r.getTyLe();
                yield tyLe == null ? "—" : tyLe.toPlainString() + "%";
            }
            default -> "";
        };
    }
}
