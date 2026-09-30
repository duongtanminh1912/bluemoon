package com.bluemoon.view.dialog;

import com.bluemoon.service.AuthService;
import com.bluemoon.view.Form;
import com.bluemoon.view.UiUtil;

import javax.swing.*;
import java.awt.*;

/** Hop thoai doi mat khau cua chinh nguoi dang dang nhap. */
public class DoiMatKhauDialog extends JDialog {

    private final JPasswordField txtCu     = new JPasswordField(18);
    private final JPasswordField txtMoi    = new JPasswordField(18);
    private final JPasswordField txtXacNhan = new JPasswordField(18);

    private final AuthService authService = new AuthService();

    public DoiMatKhauDialog(Window cha) {
        super(cha, "Đổi mật khẩu", ModalityType.APPLICATION_MODAL);

        Form form = new Form();
        form.them("Mật khẩu hiện tại:", txtCu);
        form.them("Mật khẩu mới:", txtMoi);
        form.them("Nhập lại mật khẩu mới:", txtXacNhan);
        form.themGoiY("Mật khẩu từ 8 ký tự trở lên");

        JButton btnDoi = UiUtil.nutChinh("Đổi mật khẩu");
        JButton btnHuy = UiUtil.nut("Huỷ");
        btnDoi.addActionListener(e -> doiMatKhau());
        btnHuy.addActionListener(e -> dispose());

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(Form.thanhNut(btnDoi, btnHuy), BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(cha);
        getRootPane().setDefaultButton(btnDoi);
    }

    private void doiMatKhau() {
        String cu      = new String(txtCu.getPassword());
        String moi     = new String(txtMoi.getPassword());
        String xacNhan = new String(txtXacNhan.getPassword());

        try {
            authService.doiMatKhau(cu, moi, xacNhan);
            UiUtil.thongBao(this, "Đã đổi mật khẩu.");
            dispose();
        } catch (Exception ex) {
            UiUtil.hienLoi(this, ex);
            txtCu.setText("");
            txtMoi.setText("");
            txtXacNhan.setText("");
            txtCu.requestFocus();
        }
    }
}
