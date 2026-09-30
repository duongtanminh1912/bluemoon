package com.bluemoon.view.panel;

import com.bluemoon.model.KhoanThu;
import com.bluemoon.service.KhoanThuService;
import com.bluemoon.util.CurrencyUtil;
import com.bluemoon.view.UiUtil;
import com.bluemoon.view.dialog.KhoanThuDialog;
import com.bluemoon.view.table.KhoanThuTableModel;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import java.awt.*;

/**
 * Man hinh danh muc khoan thu.
 *
 * Tao mot khoan bat buoc se dong thoi phat sinh nghia vu nop cho toan bo ho
 * dang o, nen sau khi luu man hinh bao lai so ho va tong tien du kien de nguoi
 * dung kiem tra ngay - do la cach phat hien som neu chon nham don gia.
 */
public class KhoanThuPanel extends JPanel {

    private final KhoanThuService service = new KhoanThuService();
    private final KhoanThuTableModel model = new KhoanThuTableModel();
    private final JTable bang = new JTable(model);

    private final JLabel lblTomTat = UiUtil.dongTomTat();
    private final JLabel lblChiTiet = UiUtil.dongTomTat();

    public KhoanThuPanel() {
        setLayout(new BorderLayout());

        add(dungThanhCongCu(), BorderLayout.NORTH);
        add(new JScrollPane(bang), BorderLayout.CENTER);

        JPanel duoi = new JPanel(new BorderLayout());
        duoi.add(lblChiTiet, BorderLayout.NORTH);
        duoi.add(lblTomTat, BorderLayout.SOUTH);
        add(duoi, BorderLayout.SOUTH);

        UiUtil.trangTriBang(bang);
        UiUtil.canPhai(bang, 3);
        UiUtil.datDoRong(bang, 240, 90, 120, 110, 110, 100, 90);

        bang.getSelectionModel().addListSelectionListener(this::khiChonKhoanThu);

        napDanhSach();
    }

    private JPanel dungThanhCongCu() {
        JPanel thanh = UiUtil.thanhCongCu();

        JButton btnTao    = UiUtil.nutChinh("Tạo khoản thu mới");
        JButton btnSua    = UiUtil.nut("Sửa");
        JButton btnXoa    = UiUtil.nut("Xoá");
        JButton btnLamMoi = UiUtil.nut("Làm mới");

        btnTao.addActionListener(e -> taoKhoanThu());
        btnSua.addActionListener(e -> suaKhoanThu());
        btnXoa.addActionListener(e -> xoaKhoanThu());
        btnLamMoi.addActionListener(e -> napDanhSach());

        thanh.add(btnTao);
        thanh.add(btnSua);
        thanh.add(btnXoa);
        thanh.add(btnLamMoi);
        thanh.add(Box.createHorizontalStrut(16));
        thanh.add(UiUtil.nhan(
                "Khoản bắt buộc phát sinh nghĩa vụ cho mọi hộ ngay khi tạo"));
        return thanh;
    }

    public void napDanhSach() {
        UiUtil.chayNen(this, service::layDanhSach, ds -> {
            model.setDuLieu(ds);
            lblTomTat.setText("Tổng " + ds.size() + " khoản thu");
            lblChiTiet.setText(" ");
        });
    }

    private void khiChonKhoanThu(ListSelectionEvent e) {
        if (e.getValueIsAdjusting()) {
            return;
        }
        KhoanThu kt = model.getAt(UiUtil.dongDangChon(bang));
        if (kt == null) {
            lblChiTiet.setText(" ");
            return;
        }
        UiUtil.chayNen(this,
                () -> service.demHoPhatSinh(kt.getId()),
                soHo -> lblChiTiet.setText(kt.laBatBuoc()
                        ? "Khoản này đã phát sinh nghĩa vụ cho " + soHo + " hộ"
                        : "Khoản tự nguyện: không phát sinh nghĩa vụ, "
                          + "tiền chỉ ghi nhận khi hộ thực sự nộp"));
    }

    // ---------------------------- Thao tac -----------------------------

    private void taoKhoanThu() {
        KhoanThuDialog hop = new KhoanThuDialog(
                SwingUtilities.getWindowAncestor(this), null);
        hop.setVisible(true);
        if (!hop.daLuu()) {
            return;
        }

        UiUtil.chayNen(this,
                () -> service.taoKhoanThu(hop.getKhoanThu()),
                ketQua -> {
                    napDanhSach();
                    if (ketQua.soHoPhatSinh() > 0) {
                        UiUtil.thongBao(this,
                                "Đã tạo khoản thu và phát sinh cho "
                              + ketQua.soHoPhatSinh() + " hộ.\n"
                              + "Tổng phải thu dự kiến: "
                              + CurrencyUtil.tien(ketQua.tongDuKien()));
                    } else {
                        UiUtil.thongBao(this,
                                "Đã tạo khoản đóng góp tự nguyện.\n"
                              + "Tiền sẽ được ghi nhận khi từng hộ nộp.");
                    }
                });
    }

    private void suaKhoanThu() {
        KhoanThu kt = model.getAt(UiUtil.dongDangChon(bang));
        if (kt == null) {
            UiUtil.canhBao(this, "Hãy chọn một khoản thu trong bảng");
            return;
        }

        KhoanThuDialog hop = new KhoanThuDialog(
                SwingUtilities.getWindowAncestor(this), kt);
        hop.setVisible(true);
        if (!hop.daLuu()) {
            return;
        }
        UiUtil.chayNen(this, () -> {
            service.capNhat(hop.getKhoanThu());
            return null;
        }, khongDung -> napDanhSach());
    }

    private void xoaKhoanThu() {
        KhoanThu kt = model.getAt(UiUtil.dongDangChon(bang));
        if (kt == null) {
            UiUtil.canhBao(this, "Hãy chọn một khoản thu trong bảng");
            return;
        }
        if (!UiUtil.xacNhan(this,
                "Xoá khoản thu \"" + kt.getTenKhoanThu() + "\"?\n"
              + "Mọi dòng phải nộp của khoản này cũng bị xoá theo.")) {
            return;
        }
        UiUtil.chayNen(this, () -> {
            service.xoa(kt.getId());
            return null;
        }, khongDung -> napDanhSach());
    }
}
