package com.bluemoon.service;

import com.bluemoon.dao.TaiKhoanDAO;
import com.bluemoon.model.TaiKhoan;
import com.bluemoon.util.PasswordUtil;
import com.bluemoon.util.Session;

import java.sql.SQLException;
import java.util.List;
import java.util.regex.Pattern;

/** Luong 1: dang ky, dang nhap, doi mat khau, quan ly tai khoan. */
public class AuthService {

    private static final Pattern EMAIL =
            Pattern.compile("^[\\w.+-]+@[\\w-]+\\.[\\w.-]+$");
    private static final int DO_DAI_MAT_KHAU_TOI_THIEU = 8;

    private final TaiKhoanDAO dao = new TaiKhoanDAO();

    /**
     * Dang nhap.
     *
     * Thong bao loi co y gop chung "ten dang nhap hoac mat khau khong dung".
     * Neu tach ra thanh hai thong bao khac nhau, ke xau se biet duoc tai khoan
     * nao co that va chi tap trung do mat khau cua tai khoan do.
     */
    public TaiKhoan dangNhap(String tenDangNhap, String matKhau) throws SQLException {
        if (tenDangNhap == null || tenDangNhap.isBlank()) {
            throw new IllegalArgumentException("Chưa nhập tên đăng nhập");
        }
        if (matKhau == null || matKhau.isEmpty()) {
            throw new IllegalArgumentException("Chưa nhập mật khẩu");
        }

        TaiKhoan tk = dao.findByTenDangNhap(tenDangNhap.trim());
        if (tk == null || !PasswordUtil.check(matKhau, tk.getMatKhauHash())) {
            throw new IllegalArgumentException(
                    "Tên đăng nhập hoặc mật khẩu không đúng");
        }
        if (!tk.isHoatDong()) {
            throw new IllegalArgumentException(
                    "Tài khoản đã bị khoá, liên hệ Trưởng ban quản trị");
        }

        Session.dangNhap(tk);
        return tk;
    }

    /**
     * Dang ky tai khoan moi cho thanh vien Ban quan tri. Chi Truong ban duoc
     * goi. Truoc day chi giao dien chan, goi thang service thi Ke toan van tao
     * duoc tai khoan Truong ban (BUG-09).
     */
    public void dangKy(TaiKhoan tk, String matKhau, String xacNhan)
            throws SQLException {
        if (!Session.laTruongBan()) {
            throw new IllegalStateException(
                    "Chỉ Trưởng ban mới được tạo tài khoản");
        }
        kiemTraThongTin(tk);
        kiemTraMatKhau(matKhau, xacNhan);

        if (dao.findByTenDangNhap(tk.getTenDangNhap()) != null) {
            throw new IllegalArgumentException(
                    "Tên đăng nhập đã tồn tại, hãy chọn tên khác");
        }

        tk.setMatKhauHash(PasswordUtil.hash(matKhau));
        dao.insert(tk);
    }

    /** Doi mat khau cua chinh nguoi dang dang nhap. */
    public void doiMatKhau(String matKhauCu, String matKhauMoi, String xacNhan)
            throws SQLException {
        TaiKhoan tk = Session.getTaiKhoan();
        if (tk == null) {
            throw new IllegalStateException("Chưa đăng nhập");
        }
        if (!PasswordUtil.check(matKhauCu, tk.getMatKhauHash())) {
            throw new IllegalArgumentException("Mật khẩu cũ không đúng");
        }
        kiemTraMatKhau(matKhauMoi, xacNhan);
        if (matKhauCu.equals(matKhauMoi)) {
            throw new IllegalArgumentException(
                    "Mật khẩu mới phải khác mật khẩu cũ");
        }

        String hash = PasswordUtil.hash(matKhauMoi);
        dao.updateMatKhau(tk.getId(), hash);
        tk.setMatKhauHash(hash);
    }

    /** Cap nhat thong tin ca nhan va vai tro. Chi Truong ban duoc doi vai tro. */
    public void capNhat(TaiKhoan tk) throws SQLException {
        kiemTraThongTin(tk);

        // Truong ban sua duoc moi tai khoan. Nguoi khac chi sua thong tin ca
        // nhan cua chinh minh, khong tu doi vai tro hay trang thai (BUG-09).
        if (!Session.laTruongBan()) {
            TaiKhoan hienTai = Session.getTaiKhoan();
            if (hienTai == null || hienTai.getId() != tk.getId()) {
                throw new IllegalStateException(
                        "Chỉ Trưởng ban mới được sửa tài khoản của người khác");
            }
            TaiKhoan cu = dao.findById(tk.getId());
            if (cu == null
                    || !cu.getVaiTro().equals(tk.getVaiTro())
                    || cu.isHoatDong() != tk.isHoatDong()) {
                throw new IllegalStateException(
                        "Chỉ Trưởng ban mới được đổi vai trò hoặc khoá tài khoản");
            }
        }

        // Khong duoc khoa hoac ha cap Truong ban cuoi cung, neu khong se khong
        // con ai quan ly duoc tai khoan nua.
        boolean dangHaCap = !TaiKhoan.TRUONG_BAN.equals(tk.getVaiTro()) || !tk.isHoatDong();
        if (dangHaCap && dao.demTruongBanHoatDong() <= 1) {
            TaiKhoan cu = dao.findById(tk.getId());
            if (cu != null && TaiKhoan.TRUONG_BAN.equals(cu.getVaiTro()) && cu.isHoatDong()) {
                throw new IllegalArgumentException(
                        "Đây là Trưởng ban duy nhất đang hoạt động, "
                      + "không thể khoá hoặc đổi vai trò");
            }
        }

        dao.update(tk);
        TaiKhoan hienTai = Session.getTaiKhoan();
        if (hienTai != null && hienTai.getId() == tk.getId()) {
            Session.dangNhap(tk);
        }
    }

    /** Dat lai mat khau cho tai khoan khac. Chi Truong ban duoc goi. */
    public void datLaiMatKhau(int taiKhoanId, String matKhauMoi) throws SQLException {
        if (!Session.laTruongBan()) {
            throw new IllegalStateException(
                    "Chỉ Trưởng ban mới được đặt lại mật khẩu");
        }
        kiemTraMatKhau(matKhauMoi, matKhauMoi);
        dao.updateMatKhau(taiKhoanId, PasswordUtil.hash(matKhauMoi));
    }

    public List<TaiKhoan> layDanhSach() throws SQLException {
        return dao.findAll();
    }

    // ------------------------- Kiem tra hop le -------------------------

    private void kiemTraThongTin(TaiKhoan tk) {
        if (tk.getTenDangNhap() == null || tk.getTenDangNhap().isBlank()) {
            throw new IllegalArgumentException("Chưa nhập tên đăng nhập");
        }
        if (tk.getTenDangNhap().length() < 3) {
            throw new IllegalArgumentException(
                    "Tên đăng nhập phải từ 3 ký tự");
        }
        if (tk.getHoTen() == null || tk.getHoTen().isBlank()) {
            throw new IllegalArgumentException("Chưa nhập họ tên");
        }
        if (tk.getEmail() != null && !tk.getEmail().isBlank()
                && !EMAIL.matcher(tk.getEmail()).matches()) {
            throw new IllegalArgumentException("Email không đúng định dạng");
        }
        if (tk.getSoDienThoai() != null && !tk.getSoDienThoai().isBlank()
                && !tk.getSoDienThoai().matches("^0\\d{9,10}$")) {
            throw new IllegalArgumentException(
                    "Số điện thoại phải gồm 10 hoặc 11 chữ số, bắt đầu bằng 0");
        }
    }

    private void kiemTraMatKhau(String matKhau, String xacNhan) {
        if (matKhau == null || matKhau.length() < DO_DAI_MAT_KHAU_TOI_THIEU) {
            throw new IllegalArgumentException(
                    "Mật khẩu phải từ " + DO_DAI_MAT_KHAU_TOI_THIEU + " ký tự");
        }
        if (!matKhau.equals(xacNhan)) {
            throw new IllegalArgumentException(
                    "Hai lần nhập mật khẩu không khớp");
        }
    }
}
