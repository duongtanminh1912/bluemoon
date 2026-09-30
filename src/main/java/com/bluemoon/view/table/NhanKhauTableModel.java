package com.bluemoon.view.table;

import com.bluemoon.model.NhanKhau;
import com.bluemoon.util.CurrencyUtil;

/** Bang danh sach nhan khau. */
public class NhanKhauTableModel extends BangModel<NhanKhau> {

    public NhanKhauTableModel() {
        super("Họ tên", "Ngày sinh", "Giới tính", "CCCD",
              "Điện thoại", "Căn hộ", "Quan hệ chủ hộ", "Trạng thái");
    }

    @Override
    protected Object layGiaTri(NhanKhau nk, int cot) {
        return switch (cot) {
            case 0 -> nk.getHoTen();
            case 1 -> CurrencyUtil.ngay(nk.getNgaySinh());
            case 2 -> tenGioiTinh(nk.getGioiTinh());
            case 3 -> nk.getCccd() == null ? "" : nk.getCccd();
            case 4 -> nk.getSoDienThoai() == null ? "" : nk.getSoDienThoai();
            case 5 -> nk.getSoCanHo() == null ? "(chưa vào hộ)" : nk.getSoCanHo();
            case 6 -> nk.getQuanHeChuHo() == null ? "" : nk.getQuanHeChuHo();
            case 7 -> tenTrangThai(nk.getTrangThai());
            default -> "";
        };
    }

    private String tenGioiTinh(String gioiTinh) {
        if (gioiTinh == null) {
            return "";
        }
        return switch (gioiTinh) {
            case "NAM" -> "Nam";
            case "NU"  -> "Nữ";
            default    -> "Khác";
        };
    }

    private String tenTrangThai(String trangThai) {
        if (trangThai == null) {
            return "";
        }
        return switch (trangThai) {
            case NhanKhau.THUONG_TRU   -> "Thường trú";
            case NhanKhau.TAM_VANG     -> "Tạm vắng";
            case NhanKhau.DA_CHUYEN_DI -> "Đã chuyển đi";
            case NhanKhau.DA_MAT       -> "Đã mất";
            default                    -> trangThai;
        };
    }
}
