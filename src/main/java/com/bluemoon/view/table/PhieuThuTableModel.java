package com.bluemoon.view.table;

import com.bluemoon.model.PhieuThu;
import com.bluemoon.util.CurrencyUtil;

/** Bang lich su phieu thu. */
public class PhieuThuTableModel extends BangModel<PhieuThu> {

    public PhieuThuTableModel() {
        super("Mã phiếu", "Ngày nộp", "Căn hộ", "Khoản thu",
              "Số tiền", "Hình thức", "Người thu", "Tình trạng");
    }

    @Override
    protected Object layGiaTri(PhieuThu p, int cot) {
        return switch (cot) {
            case 0 -> p.getMaPhieu();
            case 1 -> CurrencyUtil.ngay(p.getNgayNop());
            case 2 -> p.getSoCanHo();
            case 3 -> p.getTenKhoanThu() + " (" + p.getKyThu() + ")";
            case 4 -> CurrencyUtil.so(p.getSoTien());
            case 5 -> p.getTenHinhThuc();
            case 6 -> p.getTenNguoiThu();
            case 7 -> !p.isDaHuy() ? "Hợp lệ"
                    : (p.getLyDoHuy() == null || p.getLyDoHuy().isBlank())
                      ? "Đã huỷ" : "Đã huỷ: " + p.getLyDoHuy();
            default -> "";
        };
    }
}
