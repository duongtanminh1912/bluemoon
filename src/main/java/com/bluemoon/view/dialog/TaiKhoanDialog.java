package com.bluemoon.view.dialog;

import com.bluemoon.model.TaiKhoan;
import com.bluemoon.view.Form;
import com.bluemoon.view.UiUtil;

import javax.swing.*;
import java.awt.*;

/** Hop thoai them tai khoan moi hoac sua thong tin tai khoan. */
public class TaiKhoanDialog extends JDialog {

    private final JTextField txtTenDangNhap = new JTextField(18);
    private final JTextField txtHoTen       = new JTextField(24);
    private final JTextField txtDienThoai   = new JTextField(16);
    private final JTextField txtEmail       = new JTextField(24);
    private final JComboBox<String> cbVaiTro =
            new JComboBox<>(new String[]{"Kế toán", "Trưởng ban"});
    private final JCheckBox chkHoatDong = new JCheckBox("Tài khoản đang hoạt động", true);
    private final JPasswordField txtMatKhau = new JPasswordField(18);
    private final JPasswordField txtXacNhan = new JPasswordField(18);

    private final TaiKhoan taiKhoan;
    private final boolean themMoi;
    private boolean daLuu = false;

    public TaiKhoanDialog(Window cha, TaiKhoan sanCo) {
        super(cha, sanCo == null ? "Thêm tài khoản" : "Sửa tài khoản",
              ModalityType.APPLICATION_MODAL);

        this.themMoi  = (sanCo == null);
        this.taiKhoan = themMoi ? new TaiKhoan() : sanCo;

        Form form = new Form();
        form.them("Tên đăng nhập:", txtTenDangNhap);
        form.them("Họ tên:", txtHoTen);
        form.them("Điện thoại:", txtDienThoai);
        form.them("Email:", txtEmail);
        form.them("Vai trò:", cbVaiTro);
        form.themCaDong(chkHoatDong);

        if (themMoi) {
            form.themCaDong(new JSeparator());
            form.them("Mật khẩu:", txtMatKhau);
            form.them("Nhập lại:", txtXacNhan);
            form.themGoiY("Mật khẩu từ 8 ký tự trở lên");
        } else {
            txtTenDangNhap.setEditable(false);
            txtTenDangNhap.setBackground(new Color(0xF0F2F4));
            form.themGoiY("Đổi mật khẩu bằng nút Đặt lại mật khẩu ở màn hình danh sách");
        }

        JButton btnLuu = UiUtil.nutChinh("Lưu");
        JButton btnHuy = UiUtil.nut("Huỷ");
        btnLuu.addActionListener(e -> luu());
        btnHuy.addActionListener(e -> dispose());

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(Form.thanhNut(btnLuu, btnHuy), BorderLayout.SOUTH);

        if (!themMoi) {
            txtTenDangNhap.setText(sanCo.getTenDangNhap());
            txtHoTen.setText(sanCo.getHoTen());
            txtDienThoai.setText(sanCo.getSoDienThoai());
            txtEmail.setText(sanCo.getEmail());
            cbVaiTro.setSelectedIndex(
                    TaiKhoan.TRUONG_BAN.equals(sanCo.getVaiTro()) ? 1 : 0);
            chkHoatDong.setSelected(sanCo.isHoatDong());
        }

        pack();
        setLocationRelativeTo(cha);
        getRootPane().setDefaultButton(btnLuu);
    }

    private void luu() {
        taiKhoan.setTenDangNhap(txtTenDangNhap.getText().trim());
        taiKhoan.setHoTen(txtHoTen.getText().trim());
        taiKhoan.setSoDienThoai(txtDienThoai.getText().trim());
        taiKhoan.setEmail(txtEmail.getText().trim());
        taiKhoan.setVaiTro(cbVaiTro.getSelectedIndex() == 1
                           ? TaiKhoan.TRUONG_BAN : TaiKhoan.KE_TOAN);
        taiKhoan.setHoatDong(chkHoatDong.isSelected());

        daLuu = true;
        dispose();
    }

    public boolean daLuu() {
        return daLuu;
    }

    public boolean laThemMoi() {
        return themMoi;
    }

    public TaiKhoan getTaiKhoan() {
        return taiKhoan;
    }

    public String getMatKhau() {
        return new String(txtMatKhau.getPassword());
    }

    public String getXacNhan() {
        return new String(txtXacNhan.getPassword());
    }
}
