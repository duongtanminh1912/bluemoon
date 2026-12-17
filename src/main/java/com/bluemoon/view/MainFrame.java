package com.bluemoon.view;

import com.bluemoon.model.TaiKhoan;
import com.bluemoon.util.Session;
import com.bluemoon.view.dialog.DoiMatKhauDialog;
import com.bluemoon.view.panel.*;

import javax.swing.*;
import java.awt.*;

/**
 * Cua so chinh: mot JFrame chua JTabbedPane, moi nghiep vu la mot tab.
 *
 * Khong mo moi chuc nang mot cua so rieng. Voi chuc nang, nguoi dung se lac
 * giua mot dong cua so chong len nhau, va chuong trinh phai quan ly vong doi
 * cua tat ca chung.
 */
public class MainFrame extends JFrame {

    private final HoKhauPanel   panelHoKhau   = new HoKhauPanel();
    private final NhanKhauPanel panelNhanKhau = new NhanKhauPanel();
    private final TamTruTamVangPanel panelTamTruTamVang = new TamTruTamVangPanel();
    private final PhuongTienPanel panelPhuongTien = new PhuongTienPanel();
    private final KhoanThuPanel panelKhoanThu = new KhoanThuPanel();
    private final ThuPhiPanel   panelThuPhi   = new ThuPhiPanel();
    private final HoaDonDichVuPanel panelHoaDon = new HoaDonDichVuPanel();
    private final ThongKePanel  panelThongKe  = new ThongKePanel();
    private final TaiKhoanPanel panelTaiKhoan = new TaiKhoanPanel();

    private final JTabbedPane tab = new JTabbedPane();

    public MainFrame() {
        setTitle("BlueMoon — Quản lý thu phí chung cư");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1180, 720);
        setMinimumSize(new Dimension(1000, 600));
        setLocationRelativeTo(null);

        tab.addTab("Hộ khẩu", panelHoKhau);
        tab.addTab("Nhân khẩu", panelNhanKhau);
        tab.addTab("Tạm trú / Tạm vắng", panelTamTruTamVang);
        tab.addTab("Phương tiện", panelPhuongTien);
        tab.addTab("Khoản thu", panelKhoanThu);
        tab.addTab("Thu phí", panelThuPhi);
        tab.addTab("Điện nước", panelHoaDon);
        tab.addTab("Thống kê", panelThongKe);
        tab.addTab("Tài khoản", panelTaiKhoan);

        // Nap lai du lieu moi lan chuyen tab, de so lieu khong bi cu sau khi
        // nguoi dung vua sua o tab khac
        tab.addChangeListener(e -> napLaiTabDangXem());

        setLayout(new BorderLayout());
        add(dungThanhTren(), BorderLayout.NORTH);
        add(tab, BorderLayout.CENTER);
        add(dungThanhTrangThai(), BorderLayout.SOUTH);
    }

    private JPanel dungThanhTren() {
        JPanel thanh = new JPanel(new BorderLayout());
        thanh.setBackground(UiUtil.XANH_DAM);
        thanh.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        JLabel ten = new JLabel("BlueMoon — Ban quản trị chung cư");
        ten.setForeground(Color.WHITE);
        ten.setFont(ten.getFont().deriveFont(Font.BOLD, 15f));

        TaiKhoan tk = Session.getTaiKhoan();
        JLabel nguoiDung = new JLabel(tk == null ? ""
                : tk.getHoTen() + "  ·  " + tk.getTenVaiTro());
        nguoiDung.setForeground(new Color(0xC7D6E3));

        JButton btnDoiMatKhau = UiUtil.nut("Đổi mật khẩu");
        JButton btnDangXuat   = UiUtil.nut("Đăng xuất");

        btnDoiMatKhau.addActionListener(e ->
                new DoiMatKhauDialog(this).setVisible(true));
        btnDangXuat.addActionListener(e -> dangXuat());

        JPanel phai = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        phai.setOpaque(false);
        phai.add(nguoiDung);
        phai.add(btnDoiMatKhau);
        phai.add(btnDangXuat);

        thanh.add(ten, BorderLayout.WEST);
        thanh.add(phai, BorderLayout.EAST);
        return thanh;
    }

    private JPanel dungThanhTrangThai() {
        JPanel thanh = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        thanh.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0,
                new Color(0xE0E4E8)));

        JLabel l = new JLabel("Chung cư BlueMoon · ngã tư Văn Phú · 30 tầng");
        l.setForeground(new Color(0x7C8A97));
        thanh.add(l);
        return thanh;
    }

    private void napLaiTabDangXem() {
        Component dangXem = tab.getSelectedComponent();

        if (dangXem == panelHoKhau) {
            panelHoKhau.napDanhSach();
        } else if (dangXem == panelNhanKhau) {
            panelNhanKhau.napDanhSach();
        } else if (dangXem == panelTamTruTamVang) {
            panelTamTruTamVang.napDanhSach();
        } else if (dangXem == panelPhuongTien) {
            panelPhuongTien.napDanhSach();
        } else if (dangXem == panelHoaDon) {
            panelHoaDon.napDanhSach();
        } else if (dangXem == panelKhoanThu) {
            panelKhoanThu.napDanhSach();
        } else if (dangXem == panelThuPhi) {
            panelThuPhi.napDanhSachHo();
        } else if (dangXem == panelThongKe) {
            panelThongKe.napDanhSachKy();
        } else if (dangXem == panelTaiKhoan) {
            panelTaiKhoan.napDanhSach();
        }
    }

    private void dangXuat() {
        if (!UiUtil.xacNhan(this, "Đăng xuất khỏi hệ thống?")) {
            return;
        }
        Session.dangXuat();
        dispose();
        new LoginFrame().setVisible(true);
    }
}
