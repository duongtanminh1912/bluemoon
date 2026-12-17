package com.bluemoon.view.panel;

import com.bluemoon.model.PhuongTien;
import com.bluemoon.service.DichVuService;
import com.bluemoon.service.HoKhauService;
import com.bluemoon.util.CurrencyUtil;
import com.bluemoon.view.UiUtil;
import com.bluemoon.view.dialog.PhuongTienDialog;
import com.bluemoon.view.table.PhuongTienTableModel;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

/**
 * Man hinh quan ly phuong tien (v2.0).
 *
 * So xe dang gui cua moi ho la dau vao cua khoan thu tinh THEO_SO_LUONG (phi
 * gui xe). Xe ngung gui duoc giu lai voi ngay ngung thay vi xoa.
 */
public class PhuongTienPanel extends JPanel {

    private final DichVuService service = new DichVuService();
    private final HoKhauService hoKhauService = new HoKhauService();

    private final PhuongTienTableModel model = new PhuongTienTableModel();
    private final JTable bang = new JTable(model);

    private final JTextField txtTimKiem = new JTextField(18);
    private final JLabel lblTomTat = UiUtil.dongTomTat();

    public PhuongTienPanel() {
        setLayout(new BorderLayout());

        JPanel thanh = UiUtil.thanhCongCu();
        JButton btnTim    = UiUtil.nut("Tìm");
        JButton btnThem   = UiUtil.nutChinh("Đăng ký xe");
        JButton btnSua    = UiUtil.nut("Sửa");
        JButton btnNgung  = UiUtil.nut("Ngừng gửi");
        JButton btnXoa    = UiUtil.nut("Xoá");
        JButton btnLamMoi = UiUtil.nut("Làm mới");

        btnTim.addActionListener(e -> napDanhSach());
        txtTimKiem.addActionListener(e -> napDanhSach());
        btnThem.addActionListener(e -> them());
        btnSua.addActionListener(e -> sua());
        btnNgung.addActionListener(e -> ngungGui());
        btnXoa.addActionListener(e -> xoa());
        btnLamMoi.addActionListener(e -> {
            txtTimKiem.setText("");
            napDanhSach();
        });

        thanh.add(UiUtil.nhan("Tìm theo biển số, căn hộ, mã hộ:"));
        thanh.add(txtTimKiem);
        thanh.add(btnTim);
        thanh.add(Box.createHorizontalStrut(16));
        thanh.add(btnThem);
        thanh.add(btnSua);
        thanh.add(btnNgung);
        thanh.add(btnXoa);
        thanh.add(btnLamMoi);

        add(thanh, BorderLayout.NORTH);
        add(new JScrollPane(bang), BorderLayout.CENTER);
        add(lblTomTat, BorderLayout.SOUTH);

        UiUtil.trangTriBang(bang);
        bang.setAutoCreateRowSorter(true);
        UiUtil.datDoRong(bang, 120, 80, 70, 80, 100, 100, 90);

        napDanhSach();
    }

    public void napDanhSach() {
        String tuKhoa = txtTimKiem.getText().trim();
        UiUtil.chayNen(this, () -> service.timPhuongTien(tuKhoa), ds -> {
            model.setDuLieu(ds);
            capNhatTomTat(ds);
        });
    }

    private void capNhatTomTat(List<PhuongTien> ds) {
        long xeMay = ds.stream().filter(pt -> pt.dangGui()
                && PhuongTien.XE_MAY.equals(pt.getLoaiXe())).count();
        long oTo = ds.stream().filter(pt -> pt.dangGui()
                && PhuongTien.O_TO.equals(pt.getLoaiXe())).count();
        lblTomTat.setText(ds.size() + " phương tiện  ·  đang gửi: "
                + xeMay + " xe máy, " + oTo + " ô tô");
    }

    private void them() {
        UiUtil.chayNen(this, hoKhauService::layHoDangO, dsHo -> {
            if (dsHo.isEmpty()) {
                UiUtil.canhBao(this, "Chưa có hộ nào đang ở");
                return;
            }
            PhuongTienDialog hop = new PhuongTienDialog(
                    SwingUtilities.getWindowAncestor(this), null, dsHo);
            hop.setVisible(true);
            if (!hop.daLuu()) {
                return;
            }
            UiUtil.chayNen(this, () -> {
                service.themPhuongTien(hop.getPhuongTien());
                return null;
            }, khongDung -> napDanhSach());
        });
    }

    private void sua() {
        PhuongTien pt = model.getAt(UiUtil.dongDangChon(bang));
        if (pt == null) {
            UiUtil.canhBao(this, "Hãy chọn một xe trong bảng");
            return;
        }
        UiUtil.chayNen(this, hoKhauService::layDanhSachHo, dsHo -> {
            PhuongTienDialog hop = new PhuongTienDialog(
                    SwingUtilities.getWindowAncestor(this), pt, dsHo);
            hop.setVisible(true);
            if (!hop.daLuu()) {
                napDanhSach();   // hop thoai co the da sua doi tuong, nap lai cho dung
                return;
            }
            UiUtil.chayNen(this, () -> {
                service.capNhatPhuongTien(hop.getPhuongTien());
                return null;
            }, khongDung -> napDanhSach(), ex -> {
                UiUtil.hienLoi(this, ex);
                napDanhSach();
            });
        });
    }

    private void ngungGui() {
        PhuongTien pt = model.getAt(UiUtil.dongDangChon(bang));
        if (pt == null) {
            UiUtil.canhBao(this, "Hãy chọn một xe trong bảng");
            return;
        }
        if (!pt.dangGui()) {
            UiUtil.canhBao(this, "Xe này đã ngừng gửi từ "
                    + CurrencyUtil.ngay(pt.getNgayNgung()));
            return;
        }
        String nhap = JOptionPane.showInputDialog(this,
                "Ngừng gửi xe " + pt.getBienSo() + " từ ngày (dd/MM/yyyy):",
                CurrencyUtil.ngay(LocalDate.now()));
        if (nhap == null) {
            return;
        }
        LocalDate ngay;
        try {
            ngay = CurrencyUtil.docNgay(nhap);
        } catch (IllegalArgumentException ex) {
            UiUtil.canhBao(this, ex.getMessage());
            return;
        }
        UiUtil.chayNen(this, () -> {
            service.ngungGuiXe(pt, ngay);
            return null;
        }, khongDung -> napDanhSach(), ex -> {
            UiUtil.hienLoi(this, ex);
            napDanhSach();
        });
    }

    private void xoa() {
        PhuongTien pt = model.getAt(UiUtil.dongDangChon(bang));
        if (pt == null) {
            UiUtil.canhBao(this, "Hãy chọn một xe trong bảng");
            return;
        }
        if (!UiUtil.xacNhan(this, "Xoá hẳn xe " + pt.getBienSo() + "?\n"
                + "Nếu xe chỉ thôi không gửi nữa, hãy dùng nút Ngừng gửi để giữ lịch sử.")) {
            return;
        }
        UiUtil.chayNen(this, () -> {
            service.xoaPhuongTien(pt.getId());
            return null;
        }, khongDung -> napDanhSach());
    }
}
