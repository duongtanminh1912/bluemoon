package com.bluemoon.view.panel;

import com.bluemoon.model.HoKhau;
import com.bluemoon.model.NhanKhau;
import com.bluemoon.service.HoKhauService;
import com.bluemoon.view.UiUtil;
import com.bluemoon.view.dialog.BienDongDialog;
import com.bluemoon.view.dialog.NhanKhauDialog;
import com.bluemoon.view.table.BienDongTableModel;
import com.bluemoon.view.table.NhanKhauTableModel;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Man hinh quan ly nhan khau.
 *
 * Hai tab: danh sach nhan khau va lich su bien dong. De canh nhau vi moi lan
 * ghi nhan bien dong deu keo theo thay doi trang thai nhan khau, nguoi dung can
 * kiem tra lai ngay.
 */
public class NhanKhauPanel extends JPanel {

    private final HoKhauService service = new HoKhauService();

    private final NhanKhauTableModel modelNhanKhau = new NhanKhauTableModel();
    private final BienDongTableModel modelBienDong = new BienDongTableModel();

    private final JTable bangNhanKhau = new JTable(modelNhanKhau);
    private final JTable bangBienDong = new JTable(modelBienDong);

    private final JTextField txtTimKiem = new JTextField(20);
    private final JLabel lblTomTat = UiUtil.dongTomTat();

    public NhanKhauPanel() {
        setLayout(new BorderLayout());

        JTabbedPane tab = new JTabbedPane();
        tab.addTab("Danh sách nhân khẩu", dungTabNhanKhau());
        tab.addTab("Lịch sử biến động", dungTabBienDong());

        add(tab, BorderLayout.CENTER);
        add(lblTomTat, BorderLayout.SOUTH);

        UiUtil.trangTriBang(bangNhanKhau);
        UiUtil.trangTriBang(bangBienDong);
        UiUtil.datDoRong(bangNhanKhau, 170, 90, 70, 110, 100, 80, 110, 100);
        UiUtil.datDoRong(bangBienDong, 90, 180, 120, 300);

        napDanhSach();
    }

    private JPanel dungTabNhanKhau() {
        JPanel p = new JPanel(new BorderLayout());

        JPanel thanh = UiUtil.thanhCongCu();
        JButton btnTim   = UiUtil.nut("Tìm");
        JButton btnThem  = UiUtil.nutChinh("Thêm nhân khẩu");
        JButton btnSua   = UiUtil.nut("Sửa");
        JButton btnXoa   = UiUtil.nut("Xoá");
        JButton btnLamMoi = UiUtil.nut("Làm mới");

        btnTim.addActionListener(e -> timKiem());
        txtTimKiem.addActionListener(e -> timKiem());
        btnThem.addActionListener(e -> themNhanKhau());
        btnSua.addActionListener(e -> suaNhanKhau());
        btnXoa.addActionListener(e -> xoaNhanKhau());
        btnLamMoi.addActionListener(e -> {
            txtTimKiem.setText("");
            napDanhSach();
        });

        thanh.add(UiUtil.nhan("Tìm theo tên, CCCD, căn hộ:"));
        thanh.add(txtTimKiem);
        thanh.add(btnTim);
        thanh.add(Box.createHorizontalStrut(16));
        thanh.add(btnThem);
        thanh.add(btnSua);
        thanh.add(btnXoa);
        thanh.add(btnLamMoi);

        p.add(thanh, BorderLayout.NORTH);
        p.add(new JScrollPane(bangNhanKhau), BorderLayout.CENTER);
        return p;
    }

    private JPanel dungTabBienDong() {
        JPanel p = new JPanel(new BorderLayout());

        JPanel thanh = UiUtil.thanhCongCu();
        JButton btnGhiNhan = UiUtil.nutChinh("Ghi nhận biến động");
        JButton btnLamMoi  = UiUtil.nut("Làm mới");

        btnGhiNhan.addActionListener(e -> ghiNhanBienDong());
        btnLamMoi.addActionListener(e -> napBienDong());

        thanh.add(btnGhiNhan);
        thanh.add(btnLamMoi);
        thanh.add(Box.createHorizontalStrut(16));
        thanh.add(UiUtil.nhan(
                "Chuyển đi và Tử sẽ tự đổi trạng thái nhân khẩu tương ứng"));

        p.add(thanh, BorderLayout.NORTH);
        p.add(new JScrollPane(bangBienDong), BorderLayout.CENTER);
        return p;
    }

    // --------------------------- Nap du lieu ---------------------------

    public void napDanhSach() {
        UiUtil.chayNen(this,
                service::layDanhSachNhanKhau,
                ds -> {
                    modelNhanKhau.setDuLieu(ds);
                    lblTomTat.setText("Tổng " + ds.size() + " nhân khẩu");
                });
        napBienDong();
    }

    private void napBienDong() {
        UiUtil.chayNen(this, service::layDanhSachBienDong, modelBienDong::setDuLieu);
    }

    private void timKiem() {
        String tuKhoa = txtTimKiem.getText().trim();
        UiUtil.chayNen(this,
                () -> service.timNhanKhau(tuKhoa),
                ds -> {
                    modelNhanKhau.setDuLieu(ds);
                    lblTomTat.setText(tuKhoa.isEmpty()
                            ? "Tổng " + ds.size() + " nhân khẩu"
                            : "Tìm thấy " + ds.size() + " người khớp \"" + tuKhoa + "\"");
                });
    }

    // ---------------------------- Thao tac -----------------------------

    private void themNhanKhau() {
        UiUtil.chayNen(this, service::layDanhSachHo, dsHo -> {
            NhanKhauDialog hop = new NhanKhauDialog(
                    SwingUtilities.getWindowAncestor(this), null, dsHo);
            hop.setVisible(true);
            if (!hop.daLuu()) {
                return;
            }
            UiUtil.chayNen(this, () -> {
                service.themNhanKhau(hop.getNhanKhau());
                return null;
            }, khongDung -> napDanhSach());
        });
    }

    private void suaNhanKhau() {
        NhanKhau nk = modelNhanKhau.getAt(UiUtil.dongDangChon(bangNhanKhau));
        if (nk == null) {
            UiUtil.canhBao(this, "Hãy chọn một người trong bảng");
            return;
        }
        UiUtil.chayNen(this, service::layDanhSachHo, dsHo -> {
            NhanKhauDialog hop = new NhanKhauDialog(
                    SwingUtilities.getWindowAncestor(this), nk, dsHo);
            hop.setVisible(true);
            if (!hop.daLuu()) {
                return;
            }
            UiUtil.chayNen(this, () -> {
                service.capNhatNhanKhau(hop.getNhanKhau());
                return null;
            }, khongDung -> napDanhSach());
        });
    }

    private void xoaNhanKhau() {
        NhanKhau nk = modelNhanKhau.getAt(UiUtil.dongDangChon(bangNhanKhau));
        if (nk == null) {
            UiUtil.canhBao(this, "Hãy chọn một người trong bảng");
            return;
        }
        if (!UiUtil.xacNhan(this, "Xoá nhân khẩu " + nk.getHoTen() + "?")) {
            return;
        }
        UiUtil.chayNen(this, () -> {
            service.xoaNhanKhau(nk.getId());
            return null;
        }, khongDung -> napDanhSach());
    }

    private void ghiNhanBienDong() {
        UiUtil.chayNen(this,
                () -> new Object[]{service.layDanhSachNhanKhau(),
                                   service.layDanhSachHo()},
                duLieu -> {
                    @SuppressWarnings("unchecked")
                    List<NhanKhau> dsNhanKhau = (List<NhanKhau>) duLieu[0];
                    @SuppressWarnings("unchecked")
                    List<HoKhau> dsHo = (List<HoKhau>) duLieu[1];

                    if (dsNhanKhau.isEmpty()) {
                        UiUtil.canhBao(this, "Chưa có nhân khẩu nào để ghi nhận");
                        return;
                    }

                    BienDongDialog hop = new BienDongDialog(
                            SwingUtilities.getWindowAncestor(this),
                            dsNhanKhau, dsHo);
                    hop.setVisible(true);
                    if (!hop.daLuu()) {
                        return;
                    }
                    UiUtil.chayNen(this, () -> {
                        service.ghiNhanBienDong(hop.getBienDong());
                        return null;
                    }, khongDung -> napDanhSach());
                });
    }
}
