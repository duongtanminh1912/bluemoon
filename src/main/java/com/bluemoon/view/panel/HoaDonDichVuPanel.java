package com.bluemoon.view.panel;

import com.bluemoon.model.HoaDonDichVu;
import com.bluemoon.service.DichVuService;
import com.bluemoon.service.HoKhauService;
import com.bluemoon.view.UiUtil;
import com.bluemoon.view.dialog.HoaDonDialog;
import com.bluemoon.view.table.HoaDonTableModel;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Man hinh hoa don dien, nuoc, internet thu ho (v2.0).
 *
 * Loc theo ky; dong tom tat hien tong tien tung loai cua ky dang xem.
 */
public class HoaDonDichVuPanel extends JPanel {

    private static final String TAT_CA = "Tất cả các kỳ";

    private final DichVuService service = new DichVuService();
    private final HoKhauService hoKhauService = new HoKhauService();

    private final HoaDonTableModel model = new HoaDonTableModel();
    private final JTable bang = new JTable(model);

    private final JComboBox<String> cbKy = new JComboBox<>();
    private final JLabel lblTomTat = UiUtil.dongTomTat();

    /** Dang nap lai o chon ky thi khong phan ung voi su kien chon. */
    private boolean dangNapKy = false;

    public HoaDonDichVuPanel() {
        setLayout(new BorderLayout());

        JPanel thanh = UiUtil.thanhCongCu();
        JButton btnThem   = UiUtil.nutChinh("Nhập hóa đơn");
        JButton btnSua    = UiUtil.nut("Sửa");
        JButton btnXoa    = UiUtil.nut("Xoá");
        JButton btnLamMoi = UiUtil.nut("Làm mới");

        cbKy.addActionListener(e -> {
            if (!dangNapKy) {
                napHoaDon();
            }
        });
        btnThem.addActionListener(e -> them());
        btnSua.addActionListener(e -> sua());
        btnXoa.addActionListener(e -> xoa());
        btnLamMoi.addActionListener(e -> napDanhSach());

        thanh.add(UiUtil.nhan("Kỳ:"));
        thanh.add(cbKy);
        thanh.add(Box.createHorizontalStrut(16));
        thanh.add(btnThem);
        thanh.add(btnSua);
        thanh.add(btnXoa);
        thanh.add(btnLamMoi);

        add(thanh, BorderLayout.NORTH);
        add(new JScrollPane(bang), BorderLayout.CENTER);
        add(lblTomTat, BorderLayout.SOUTH);

        UiUtil.trangTriBang(bang);
        bang.setAutoCreateRowSorter(true);
        UiUtil.datDoRong(bang, 80, 70, 80, 80, 120, 110);
        UiUtil.canPhai(bang, 4);

        napDanhSach();
    }

    /** Nap lai danh sach ky, giu ky dang chon neu van con, roi nap hoa don. */
    public void napDanhSach() {
        Object dangChon = cbKy.getSelectedItem();
        UiUtil.chayNen(this, service::layDanhSachKyHoaDon, dsKy -> {
            dangNapKy = true;
            cbKy.removeAllItems();
            cbKy.addItem(TAT_CA);
            for (String ky : dsKy) {
                cbKy.addItem(ky);
            }
            if (dangChon != null) {
                cbKy.setSelectedItem(dangChon);
            }
            dangNapKy = false;
            napHoaDon();
        });
    }

    private String kyDangChon() {
        Object chon = cbKy.getSelectedItem();
        return (chon == null || TAT_CA.equals(chon)) ? null : chon.toString();
    }

    private void napHoaDon() {
        String ky = kyDangChon();
        UiUtil.chayNen(this,
                () -> new Object[]{service.layHoaDon(ky),
                                   ky == null ? null : service.tongHoaDonTheoLoai(ky)},
                duLieu -> {
                    @SuppressWarnings("unchecked")
                    List<HoaDonDichVu> ds = (List<HoaDonDichVu>) duLieu[0];
                    @SuppressWarnings("unchecked")
                    Map<String, BigDecimal> tong = (Map<String, BigDecimal>) duLieu[1];

                    model.setDuLieu(ds);
                    if (tong == null) {
                        lblTomTat.setText(ds.size() + " hóa đơn. Chọn một kỳ để xem tổng tiền.");
                    } else {
                        StringBuilder sb = new StringBuilder(
                                ds.size() + " hóa đơn kỳ " + ky + "  ·  ");
                        BigDecimal tatCa = BigDecimal.ZERO;
                        for (Map.Entry<String, BigDecimal> e : tong.entrySet()) {
                            sb.append(HoaDonDichVu.tenLoai(e.getKey())).append(": ")
                              .append(UiUtil.tien(e.getValue())).append("   ");
                            tatCa = tatCa.add(e.getValue());
                        }
                        sb.append("·  Tổng: ").append(UiUtil.tien(tatCa));
                        lblTomTat.setText(sb.toString());
                    }
                });
    }

    private void them() {
        UiUtil.chayNen(this, hoKhauService::layHoDangO, dsHo -> {
            if (dsHo.isEmpty()) {
                UiUtil.canhBao(this, "Chưa có hộ nào đang ở");
                return;
            }
            HoaDonDialog hop = new HoaDonDialog(
                    SwingUtilities.getWindowAncestor(this), null, dsHo, kyDangChon());
            hop.setVisible(true);
            if (!hop.daLuu()) {
                return;
            }
            UiUtil.chayNen(this, () -> {
                service.themHoaDon(hop.getHoaDon());
                return null;
            }, khongDung -> napDanhSach());
        });
    }

    private void sua() {
        HoaDonDichVu hd = model.getAt(UiUtil.dongDangChon(bang));
        if (hd == null) {
            UiUtil.canhBao(this, "Hãy chọn một hóa đơn trong bảng");
            return;
        }
        UiUtil.chayNen(this, hoKhauService::layDanhSachHo, dsHo -> {
            HoaDonDialog hop = new HoaDonDialog(
                    SwingUtilities.getWindowAncestor(this), hd, dsHo, null);
            hop.setVisible(true);
            if (!hop.daLuu()) {
                napHoaDon();
                return;
            }
            UiUtil.chayNen(this, () -> {
                service.capNhatHoaDon(hop.getHoaDon());
                return null;
            }, khongDung -> napDanhSach(), ex -> {
                UiUtil.hienLoi(this, ex);
                napHoaDon();
            });
        });
    }

    private void xoa() {
        HoaDonDichVu hd = model.getAt(UiUtil.dongDangChon(bang));
        if (hd == null) {
            UiUtil.canhBao(this, "Hãy chọn một hóa đơn trong bảng");
            return;
        }
        if (!UiUtil.xacNhan(this, "Xoá hóa đơn " + hd.getTenLoai().toLowerCase()
                + " kỳ " + hd.getKy() + " của căn " + hd.getSoCanHo() + "?")) {
            return;
        }
        UiUtil.chayNen(this, () -> {
            service.xoaHoaDon(hd.getId());
            return null;
        }, khongDung -> napDanhSach());
    }
}
