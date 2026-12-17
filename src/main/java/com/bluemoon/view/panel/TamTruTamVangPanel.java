package com.bluemoon.view.panel;

import com.bluemoon.model.NhanKhau;
import com.bluemoon.model.TamTru;
import com.bluemoon.model.TamVang;
import com.bluemoon.service.HoKhauService;
import com.bluemoon.view.UiUtil;
import com.bluemoon.view.dialog.TamTruDialog;
import com.bluemoon.view.dialog.TamVangDialog;
import com.bluemoon.view.table.TamTruTableModel;
import com.bluemoon.view.table.TamVangTableModel;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Man hinh dang ky tam tru (nguoi ngoai o nho) va tam vang (nhan khau vang
 * mat co thoi han).
 *
 * Dang ky tam vang doi trang thai nhan khau sang TAM_VANG; xoa dang ky thi
 * nguoi do tro lai THUONG_TRU. Logic nay nam trong HoKhauService.
 */
public class TamTruTamVangPanel extends JPanel {

    private final HoKhauService service = new HoKhauService();

    private final TamTruTableModel  modelTamTru  = new TamTruTableModel();
    private final TamVangTableModel modelTamVang = new TamVangTableModel();

    private final JTable bangTamTru  = new JTable(modelTamTru);
    private final JTable bangTamVang = new JTable(modelTamVang);

    private final JLabel lblTomTat = UiUtil.dongTomTat();

    public TamTruTamVangPanel() {
        setLayout(new BorderLayout());

        JTabbedPane tab = new JTabbedPane();
        tab.addTab("Tạm trú", dungTabTamTru());
        tab.addTab("Tạm vắng", dungTabTamVang());

        add(tab, BorderLayout.CENTER);
        add(lblTomTat, BorderLayout.SOUTH);

        UiUtil.trangTriBang(bangTamTru);
        UiUtil.trangTriBang(bangTamVang);
        bangTamTru.setAutoCreateRowSorter(true);
        bangTamVang.setAutoCreateRowSorter(true);
        UiUtil.datDoRong(bangTamTru, 170, 110, 70, 90, 90, 100, 240);
        UiUtil.datDoRong(bangTamVang, 170, 70, 90, 90, 180, 240);

        napDanhSach();
    }

    private JPanel dungTabTamTru() {
        JPanel p = new JPanel(new BorderLayout());
        JPanel thanh = UiUtil.thanhCongCu();

        JButton btnThem   = UiUtil.nutChinh("Đăng ký tạm trú");
        JButton btnXoa    = UiUtil.nut("Xoá");
        JButton btnLamMoi = UiUtil.nut("Làm mới");

        btnThem.addActionListener(e -> themTamTru());
        btnXoa.addActionListener(e -> xoaTamTru());
        btnLamMoi.addActionListener(e -> napDanhSach());

        thanh.add(btnThem);
        thanh.add(btnXoa);
        thanh.add(btnLamMoi);

        p.add(thanh, BorderLayout.NORTH);
        p.add(new JScrollPane(bangTamTru), BorderLayout.CENTER);
        return p;
    }

    private JPanel dungTabTamVang() {
        JPanel p = new JPanel(new BorderLayout());
        JPanel thanh = UiUtil.thanhCongCu();

        JButton btnThem   = UiUtil.nutChinh("Đăng ký tạm vắng");
        JButton btnXoa    = UiUtil.nut("Kết thúc / Xoá");
        JButton btnLamMoi = UiUtil.nut("Làm mới");

        btnThem.addActionListener(e -> themTamVang());
        btnXoa.addActionListener(e -> xoaTamVang());
        btnLamMoi.addActionListener(e -> napDanhSach());

        thanh.add(btnThem);
        thanh.add(btnXoa);
        thanh.add(btnLamMoi);
        thanh.add(Box.createHorizontalStrut(16));
        thanh.add(UiUtil.nhan("Xoá đăng ký sẽ đưa nhân khẩu về trạng thái Thường trú"));

        p.add(thanh, BorderLayout.NORTH);
        p.add(new JScrollPane(bangTamVang), BorderLayout.CENTER);
        return p;
    }

    // --------------------------- Nap du lieu ---------------------------

    public void napDanhSach() {
        UiUtil.chayNen(this,
                () -> new Object[]{service.layDanhSachTamTru(),
                                   service.layDanhSachTamVang()},
                duLieu -> {
                    @SuppressWarnings("unchecked")
                    List<TamTru> dsTamTru = (List<TamTru>) duLieu[0];
                    @SuppressWarnings("unchecked")
                    List<TamVang> dsTamVang = (List<TamVang>) duLieu[1];

                    modelTamTru.setDuLieu(dsTamTru);
                    modelTamVang.setDuLieu(dsTamVang);

                    long conHieuLuc = dsTamTru.stream().filter(TamTru::conHieuLuc).count();
                    lblTomTat.setText(dsTamTru.size() + " đăng ký tạm trú ("
                            + conHieuLuc + " còn hiệu lực)  ·  "
                            + dsTamVang.size() + " đăng ký tạm vắng");
                });
    }

    // ---------------------------- Thao tac -----------------------------

    private void themTamTru() {
        UiUtil.chayNen(this, service::layHoDangO, dsHo -> {
            if (dsHo.isEmpty()) {
                UiUtil.canhBao(this, "Chưa có hộ nào đang ở");
                return;
            }
            TamTruDialog hop = new TamTruDialog(
                    SwingUtilities.getWindowAncestor(this), dsHo);
            hop.setVisible(true);
            if (!hop.daLuu()) {
                return;
            }
            UiUtil.chayNen(this, () -> {
                service.themTamTru(hop.getTamTru());
                return null;
            }, khongDung -> napDanhSach());
        });
    }

    private void xoaTamTru() {
        TamTru tt = modelTamTru.getAt(UiUtil.dongDangChon(bangTamTru));
        if (tt == null) {
            UiUtil.canhBao(this, "Hãy chọn một đăng ký tạm trú trong bảng");
            return;
        }
        if (!UiUtil.xacNhan(this, "Xoá đăng ký tạm trú của " + tt.getHoTen() + "?")) {
            return;
        }
        UiUtil.chayNen(this, () -> {
            service.xoaTamTru(tt.getId());
            return null;
        }, khongDung -> napDanhSach());
    }

    private void themTamVang() {
        UiUtil.chayNen(this, service::layDanhSachNhanKhau, dsNhanKhau -> {
            List<NhanKhau> thuongTru = dsNhanKhau.stream()
                    .filter(nk -> NhanKhau.THUONG_TRU.equals(nk.getTrangThai()))
                    .toList();
            if (thuongTru.isEmpty()) {
                UiUtil.canhBao(this, "Không có nhân khẩu thường trú nào");
                return;
            }
            TamVangDialog hop = new TamVangDialog(
                    SwingUtilities.getWindowAncestor(this), thuongTru);
            hop.setVisible(true);
            if (!hop.daLuu()) {
                return;
            }
            UiUtil.chayNen(this, () -> {
                service.themTamVang(hop.getTamVang());
                return null;
            }, khongDung -> napDanhSach());
        });
    }

    private void xoaTamVang() {
        TamVang tv = modelTamVang.getAt(UiUtil.dongDangChon(bangTamVang));
        if (tv == null) {
            UiUtil.canhBao(this, "Hãy chọn một đăng ký tạm vắng trong bảng");
            return;
        }
        if (!UiUtil.xacNhan(this, "Kết thúc tạm vắng của " + tv.getTenNhanKhau()
                + "?\nNgười này sẽ trở lại trạng thái Thường trú.")) {
            return;
        }
        UiUtil.chayNen(this, () -> {
            service.xoaTamVang(tv.getId());
            return null;
        }, khongDung -> napDanhSach());
    }
}
