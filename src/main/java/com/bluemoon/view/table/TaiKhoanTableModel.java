package com.bluemoon.view.table;

import com.bluemoon.model.TaiKhoan;

/** Bang danh sach tai khoan Ban quan tri. */
public class TaiKhoanTableModel extends BangModel<TaiKhoan> {

    public TaiKhoanTableModel() {
        super("Tên đăng nhập", "Họ tên", "Vai trò",
              "Điện thoại", "Email", "Trạng thái");
    }

    @Override
    protected Object layGiaTri(TaiKhoan tk, int cot) {
        return switch (cot) {
            case 0 -> tk.getTenDangNhap();
            case 1 -> tk.getHoTen();
            case 2 -> tk.getTenVaiTro();
            case 3 -> tk.getSoDienThoai() == null ? "" : tk.getSoDienThoai();
            case 4 -> tk.getEmail() == null ? "" : tk.getEmail();
            case 5 -> tk.isHoatDong() ? "Hoạt động" : "Đã khoá";
            default -> "";
        };
    }
}
