package com.bluemoon.view.table;

import com.bluemoon.model.KhoanThu;
import com.bluemoon.util.CurrencyUtil;

/** Bang danh muc khoan thu. */
public class KhoanThuTableModel extends BangModel<KhoanThu> {

    public KhoanThuTableModel() {
        super("Tên khoản thu", "Loại", "Cách tính", "Đơn giá",
              "Kỳ thu", "Hạn nộp", "Trạng thái");
    }

    @Override
    protected Object layGiaTri(KhoanThu kt, int cot) {
        return switch (cot) {
            case 0 -> kt.getTenKhoanThu();
            case 1 -> kt.getTenLoai();
            case 2 -> kt.getTenCachTinh();
            case 3 -> kt.laBatBuoc() ? CurrencyUtil.so(kt.getDonGia()) : "—";
            case 4 -> kt.getKyThu();
            case 5 -> CurrencyUtil.ngay(kt.getHanNop());
            case 6 -> KhoanThu.DANG_THU.equals(kt.getTrangThai())
                      ? "Đang thu" : "Đã đóng";
            default -> "";
        };
    }
}
