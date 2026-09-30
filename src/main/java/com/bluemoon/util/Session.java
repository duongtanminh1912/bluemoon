package com.bluemoon.util;

import com.bluemoon.model.TaiKhoan;

/**
 * Giu tai khoan dang dang nhap.
 *
 * Day la ung dung desktop mot nguoi dung nen mot lop tinh la du. Dong ung dung
 * la mat phien, dung yeu cau de bai.
 */
public final class Session {

    private static TaiKhoan hienTai;

    private Session() {
    }

    public static void dangNhap(TaiKhoan tk) {
        hienTai = tk;
    }

    public static void dangXuat() {
        hienTai = null;
    }

    public static TaiKhoan getTaiKhoan() {
        return hienTai;
    }

    public static boolean daDangNhap() {
        return hienTai != null;
    }

    /** Truong ban lam duoc moi thu; ke toan khong quan ly tai khoan nguoi khac. */
    public static boolean laTruongBan() {
        return hienTai != null && TaiKhoan.TRUONG_BAN.equals(hienTai.getVaiTro());
    }

    public static int getIdNguoiDung() {
        if (hienTai == null) {
            throw new IllegalStateException("Chua dang nhap");
        }
        return hienTai.getId();
    }
}
