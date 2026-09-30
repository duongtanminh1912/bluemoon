package com.bluemoon.view.panel;

import com.bluemoon.model.TaiKhoan;
import com.bluemoon.service.AuthService;
import com.bluemoon.util.Session;
import com.bluemoon.view.UiUtil;
import com.bluemoon.view.dialog.DoiMatKhauDialog;
import com.bluemoon.view.dialog.TaiKhoanDialog;
import com.bluemoon.view.table.TaiKhoanTableModel;

import javax.swing.*;
import java.awt.*;

/**
 * Man hinh quan ly tai khoan Ban quan tri.
 *
 * Chi Truong ban duoc them, sua hay dat lai mat khau cho nguoi khac. Ke toan mo
 * tab nay chi de doi mat khau cua chinh minh.
 */
public class TaiKhoanPanel extends JPanel {

    private final AuthService service = new AuthService();
    private final TaiKhoanTableModel model = new TaiKhoanTableModel();
    private final JTable bang = new JTable(model);
    private final JLabel lblTomTat = UiUtil.dongTomTat();

    public TaiKhoanPanel() {
        setLayout(new BorderLayout());

        add(dungThanhCongCu(), BorderLayout.NORTH);
        add(new JScrollPane(bang), BorderLayout.CENTER);
        add(lblTomTat, BorderLayout.SOUTH);

        UiUtil.trangTriBang(bang);
        UiUtil.datDoRong(bang, 130, 190, 100, 110, 200, 100);

        napDanhSach();
    }

    private JPanel dungThanhCongCu() {
        JPanel thanh = UiUtil.thanhCongCu();

        boolean laTruongBan = Session.laTruongBan();

        JButton btnThem      = UiUtil.nutChinh("Thêm tài khoản");
        JButton btnSua       = UiUtil.nut("Sửa");
        JButton btnDatLai    = UiUtil.nut("Đặt lại mật khẩu");
        JButton btnDoiMatKhau = UiUtil.nut("Đổi mật khẩu của tôi");
        JButton btnLamMoi    = UiUtil.nut("Làm mới");

        btnThem.addActionListener(e -> themTaiKhoan());
        btnSua.addActionListener(e -> suaTaiKhoan());
        btnDatLai.addActionListener(e -> datLaiMatKhau());
        btnDoiMatKhau.addActionListener(e ->
                new DoiMatKhauDialog(SwingUtilities.getWindowAncestor(this))
                        .setVisible(true));
        btnLamMoi.addActionListener(e -> napDanhSach());

        // Ke toan khong duoc dung cac chuc nang quan ly nguoi khac
        btnThem.setEnabled(laTruongBan);
        btnSua.setEnabled(laTruongBan);
        btnDatLai.setEnabled(laTruongBan);

        thanh.add(btnThem);
        thanh.add(btnSua);
        thanh.add(btnDatLai);
        thanh.add(Box.createHorizontalStrut(16));
        thanh.add(btnDoiMatKhau);
        thanh.add(btnLamMoi);

        if (!laTruongBan) {
            thanh.add(Box.createHorizontalStrut(16));
            thanh.add(UiUtil.nhan("Chỉ Trưởng ban mới quản lý được tài khoản khác"));
        }
        return thanh;
    }

    public void napDanhSach() {
        UiUtil.chayNen(this, service::layDanhSach, ds -> {
            model.setDuLieu(ds);
            lblTomTat.setText("Tổng " + ds.size() + " tài khoản");
        });
    }

    // ---------------------------- Thao tac -----------------------------

    private void themTaiKhoan() {
        TaiKhoanDialog hop = new TaiKhoanDialog(
                SwingUtilities.getWindowAncestor(this), null);
        hop.setVisible(true);
        if (!hop.daLuu()) {
            return;
        }
        UiUtil.chayNen(this, () -> {
            service.dangKy(hop.getTaiKhoan(), hop.getMatKhau(), hop.getXacNhan());
            return null;
        }, khongDung -> {
            napDanhSach();
            UiUtil.thongBao(this, "Đã tạo tài khoản "
                    + hop.getTaiKhoan().getTenDangNhap());
        });
    }

    private void suaTaiKhoan() {
        TaiKhoan tk = model.getAt(UiUtil.dongDangChon(bang));
        if (tk == null) {
            UiUtil.canhBao(this, "Hãy chọn một tài khoản trong bảng");
            return;
        }

        TaiKhoanDialog hop = new TaiKhoanDialog(
                SwingUtilities.getWindowAncestor(this), tk);
        hop.setVisible(true);
        if (!hop.daLuu()) {
            return;
        }
        UiUtil.chayNen(this, () -> {
            service.capNhat(hop.getTaiKhoan());
            return null;
        }, khongDung -> napDanhSach());
    }

    private void datLaiMatKhau() {
        TaiKhoan tk = model.getAt(UiUtil.dongDangChon(bang));
        if (tk == null) {
            UiUtil.canhBao(this, "Hãy chọn một tài khoản trong bảng");
            return;
        }

        JPasswordField oMatKhau = new JPasswordField(18);
        int chon = JOptionPane.showConfirmDialog(this,
                new Object[]{"Mật khẩu mới cho " + tk.getTenDangNhap() + ":",
                             oMatKhau,
                             "Tối thiểu 8 ký tự"},
                "Đặt lại mật khẩu", JOptionPane.OK_CANCEL_OPTION);
        if (chon != JOptionPane.OK_OPTION) {
            return;
        }

        String matKhauMoi = new String(oMatKhau.getPassword());
        UiUtil.chayNen(this, () -> {
            service.datLaiMatKhau(tk.getId(), matKhauMoi);
            return null;
        }, khongDung -> UiUtil.thongBao(this,
                "Đã đặt lại mật khẩu cho " + tk.getTenDangNhap()));
    }
}
