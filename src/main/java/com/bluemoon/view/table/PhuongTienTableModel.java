package com.bluemoon.view.table;

import com.bluemoon.model.PhuongTien;
import com.bluemoon.util.CurrencyUtil;

/** Bang danh sach phuong tien. */
public class PhuongTienTableModel extends BangModel<PhuongTien> {

    public PhuongTienTableModel() {
        super("Biển số", "Loại xe", "Căn hộ", "Mã hộ", "Ngày đăng ký",
              "Ngày ngừng", "Trạng thái");
    }

    @Override
    protected Object layGiaTri(PhuongTien pt, int cot) {
        return switch (cot) {
            case 0 -> pt.getBienSo();
            case 1 -> pt.getTenLoaiXe();
            case 2 -> pt.getSoCanHo();
            case 3 -> pt.getMaHoKhau();
            case 4 -> CurrencyUtil.ngay(pt.getNgayDangKy());
            case 5 -> CurrencyUtil.ngay(pt.getNgayNgung());
            case 6 -> pt.dangGui() ? "Đang gửi" : "Đã ngừng";
            default -> "";
        };
    }
}
