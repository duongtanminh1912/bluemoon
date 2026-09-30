package com.bluemoon.view.table;

import com.bluemoon.model.HoKhau;

/** Bang danh sach ho gia dinh. */
public class HoKhauTableModel extends BangModel<HoKhau> {

    public HoKhauTableModel() {
        super("Mã hộ", "Căn hộ", "Tầng", "Diện tích (m²)",
              "Chủ hộ", "Số nhân khẩu", "Trạng thái");
    }

    @Override
    protected Object layGiaTri(HoKhau h, int cot) {
        return switch (cot) {
            case 0 -> h.getMaHoKhau();
            case 1 -> h.getSoCanHo();
            case 2 -> h.getTang();
            case 3 -> h.getDienTich();
            case 4 -> h.getTenChuHo() == null ? "(chưa có)" : h.getTenChuHo();
            case 5 -> h.getSoNhanKhau();
            case 6 -> HoKhau.DANG_O.equals(h.getTrangThai())
                      ? "Đang ở" : "Đã chuyển đi";
            default -> "";
        };
    }
}
