package com.bluemoon.view;

import com.bluemoon.config.DatabaseConnection;
import com.bluemoon.service.AuthService;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

/** Man hinh dang nhap. Cua so dau tien nguoi dung thay. */
public class LoginFrame extends JFrame {

    private final JTextField txtTenDangNhap = new JTextField(18);
    private final JPasswordField txtMatKhau = new JPasswordField(18);
    private final JLabel lblTrangThai = new JLabel(" ");

    private final AuthService authService = new AuthService();

    public LoginFrame() {
        setTitle("BlueMoon — Đăng nhập");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        setLayout(new BorderLayout());
        add(dungBangHieu(), BorderLayout.NORTH);
        add(dungForm(), BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);       // hien giua man hinh
        txtTenDangNhap.requestFocus();

        kiemTraKetNoiNen();
    }

    private JPanel dungBangHieu() {
        JPanel bang = new JPanel(new BorderLayout());
        bang.setBackground(UiUtil.XANH_DAM);
        bang.setBorder(BorderFactory.createEmptyBorder(20, 26, 20, 26));

        JLabel ten = new JLabel("BlueMoon");
        ten.setForeground(Color.WHITE);
        ten.setFont(ten.getFont().deriveFont(Font.BOLD, 26f));

        JLabel phu = new JLabel("Phần mềm quản lý thu phí chung cư");
        phu.setForeground(new Color(0xB9CBDC));

        bang.add(ten, BorderLayout.NORTH);
        bang.add(phu, BorderLayout.SOUTH);
        return bang;
    }

    private JPanel dungForm() {
        Form form = new Form();
        form.them("Tên đăng nhập:", txtTenDangNhap);
        form.them("Mật khẩu:", txtMatKhau);

        lblTrangThai.setForeground(new Color(0xB3261E));
        form.themCaDong(lblTrangThai);

        JButton btnDangNhap = UiUtil.nutChinh("Đăng nhập");
        JButton btnThoat    = UiUtil.nut("Thoát");

        btnDangNhap.addActionListener(e -> dangNhap());
        btnThoat.addActionListener(e -> System.exit(0));

        JPanel p = new JPanel(new BorderLayout());
        p.add(form, BorderLayout.CENTER);
        p.add(Form.thanhNut(btnDangNhap, btnThoat), BorderLayout.SOUTH);

        getRootPane().setDefaultButton(btnDangNhap);   // go Enter la dang nhap
        return p;
    }

    /**
     * Thu ket noi CSDL ngay khi mo man hinh.
     *
     * Bao som va bao ro con hon de nguoi dung go mat khau xong moi bao "khong
     * ket noi duoc", luc do ho se tuong minh go sai mat khau.
     */
    private void kiemTraKetNoiNen() {
        UiUtil.chayNen(this, () -> {
            try {
                DatabaseConnection.kiemTraKetNoi();
                return null;
            } catch (SQLException ex) {
                return ex.getMessage();
            }
        }, loi -> {
            if (loi != null) {
                lblTrangThai.setText("Chưa kết nối được cơ sở dữ liệu");
                JOptionPane.showMessageDialog(this,
                        "Không kết nối được tới MySQL.\n\n"
                      + "Hãy kiểm tra:\n"
                      + "  1. MySQL Server đã chạy chưa\n"
                      + "  2. Đã chạy file database/01_schema.sql chưa\n"
                      + "  3. Tài khoản và mật khẩu trong db.properties\n\n"
                      + "Chi tiết:\n" + UiUtil.ngatDong(loi, 64),
                        "Lỗi kết nối", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private void dangNhap() {
        String tenDangNhap = txtTenDangNhap.getText().trim();
        String matKhau = new String(txtMatKhau.getPassword());

        lblTrangThai.setText("Đang kiểm tra...");
        lblTrangThai.setForeground(new Color(0x51606E));

        UiUtil.chayNen(this,
                () -> authService.dangNhap(tenDangNhap, matKhau),
                taiKhoan -> {
                    dispose();
                    new MainFrame().setVisible(true);
                },
                ex -> {
                    // Xoa o mat khau va dat lai con tro de nguoi dung go lai ngay
                    lblTrangThai.setText(ex.getMessage());
                    lblTrangThai.setForeground(new Color(0xB3261E));
                    txtMatKhau.setText("");
                    txtMatKhau.requestFocus();

                    if (!(ex instanceof IllegalArgumentException)) {
                        UiUtil.hienLoi(this, ex);
                    }
                });
    }
}
