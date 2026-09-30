package com.bluemoon.view.panel;

import com.bluemoon.model.HoKhau;
import com.bluemoon.model.KhoanThu;
import com.bluemoon.model.PhaiThu;
import com.bluemoon.model.PhieuThu;
import com.bluemoon.service.HoKhauService;
import com.bluemoon.service.KhoanThuService;
import com.bluemoon.service.ThuPhiService;
import com.bluemoon.view.UiUtil;
import com.bluemoon.view.dialog.BienLaiDialog;
import com.bluemoon.view.dialog.DongGopDialog;
import com.bluemoon.view.dialog.ThuTienDialog;
import com.bluemoon.view.table.CongNoTableModel;
import com.bluemoon.view.table.PhieuThuTableModel;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Man hinh thu phi - man hinh duoc dung nhieu nhat.
 *
 * Quy trinh: tim ho, xem cac khoan con no, chon mot khoan, nhap so tien, ghi
 * nhan, in bien lai. Moi buoc deu o tren cung mot man hinh de nhan vien thu tien
 * khong phai chuyen qua lai.
 */
public class ThuPhiPanel extends JPanel {

    private final HoKhauService   hoKhauService   = new HoKhauService();
    private final ThuPhiService   thuPhiService   = new ThuPhiService();
    private final KhoanThuService khoanThuService = new KhoanThuService();

    private final CongNoTableModel modelCongNo = new CongNoTableModel();
    private final PhieuThuTableModel modelLichSu = new PhieuThuTableModel();

    private final JTable bangCongNo = new JTable(modelCongNo);
    private final JTable bangLichSu = new JTable(modelLichSu);

    private final JComboBox<HoKhau> cbHo = new JComboBox<>();
    private final JLabel lblThongTinHo = UiUtil.nhanDam("Chọn một hộ để bắt đầu");
    private final JLabel lblTongNo = UiUtil.dongTomTat();

    private HoKhau hoDangChon;

    public ThuPhiPanel() {
        setLayout(new BorderLayout());

        add(dungThanhTren(), BorderLayout.NORTH);
        add(dungThanChinh(), BorderLayout.CENTER);
        add(lblTongNo, BorderLayout.SOUTH);

        UiUtil.trangTriBang(bangCongNo);
        UiUtil.trangTriBang(bangLichSu);
        UiUtil.canPhai(bangCongNo, 3, 4, 5);
        UiUtil.canPhai(bangLichSu, 4);
        UiUtil.datDoRong(bangCongNo, 220, 100, 100, 120, 120, 120, 140);

        napDanhSachHo();
    }

    private JPanel dungThanhTren() {
        JPanel tren = new JPanel(new BorderLayout());

        JPanel thanh = UiUtil.thanhCongCu();
        JButton btnLamMoi = UiUtil.nut("Làm mới danh sách hộ");
        btnLamMoi.addActionListener(e -> napDanhSachHo());

        cbHo.addActionListener(e -> chonHo());

        thanh.add(UiUtil.nhan("Hộ gia đình:"));
        thanh.add(cbHo);
        thanh.add(btnLamMoi);

        lblThongTinHo.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        tren.add(thanh, BorderLayout.NORTH);
        tren.add(lblThongTinHo, BorderLayout.SOUTH);
        return tren;
    }

    private JSplitPane dungThanChinh() {
        JPanel panelNo = new JPanel(new BorderLayout());
        panelNo.add(dungThanhThaoTac(), BorderLayout.NORTH);
        panelNo.add(new JScrollPane(bangCongNo), BorderLayout.CENTER);
        panelNo.setBorder(BorderFactory.createTitledBorder("Các khoản còn phải nộp"));

        JPanel panelLichSu = new JPanel(new BorderLayout());
        panelLichSu.add(dungThanhLichSu(), BorderLayout.NORTH);
        panelLichSu.add(new JScrollPane(bangLichSu), BorderLayout.CENTER);
        panelLichSu.setBorder(BorderFactory.createTitledBorder("Lịch sử nộp tiền của hộ"));

        JSplitPane chia = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                                         panelNo, panelLichSu);
        chia.setResizeWeight(0.55);
        chia.setDividerLocation(300);
        return chia;
    }

    private JPanel dungThanhThaoTac() {
        JPanel thanh = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));

        JButton btnThu     = UiUtil.nutChinh("Ghi nhận nộp tiền");
        JButton btnDongGop = UiUtil.nut("Ghi nhận đóng góp tự nguyện");

        btnThu.addActionListener(e -> ghiNhanNop());
        btnDongGop.addActionListener(e -> ghiNhanDongGop());

        thanh.add(btnThu);
        thanh.add(btnDongGop);
        return thanh;
    }

    private JPanel dungThanhLichSu() {
        JPanel thanh = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));

        JButton btnBienLai = UiUtil.nut("Xem và in biên lai");
        JButton btnHuy     = UiUtil.nut("Huỷ phiếu thu");

        btnBienLai.addActionListener(e -> inBienLai());
        btnHuy.addActionListener(e -> huyPhieu());

        thanh.add(btnBienLai);
        thanh.add(btnHuy);
        return thanh;
    }

    // --------------------------- Nap du lieu ---------------------------

    /** Nap lai danh sach ho vao o chon. Goi khi mo tab va khi bam Lam moi. */
    public void napDanhSachHo() {
        UiUtil.chayNen(this, hoKhauService::layHoDangO, ds -> {
            cbHo.removeAllItems();
            for (HoKhau h : ds) {
                cbHo.addItem(h);
            }
            if (ds.isEmpty()) {
                lblThongTinHo.setText("Chưa có hộ gia đình nào đang ở");
            }
        });
    }

    private void chonHo() {
        HoKhau ho = (HoKhau) cbHo.getSelectedItem();
        hoDangChon = ho;

        if (ho == null) {
            modelCongNo.setDuLieu(new ArrayList<>());
            modelLichSu.setDuLieu(new ArrayList<>());
            lblThongTinHo.setText("Chọn một hộ để bắt đầu");
            lblTongNo.setText(" ");
            return;
        }

        lblThongTinHo.setText(ho.getSoCanHo() + " — "
                + (ho.getTenChuHo() == null ? "chưa có chủ hộ" : ho.getTenChuHo())
                + "   ·   mã hộ " + ho.getMaHoKhau()
                + "   ·   " + ho.getDienTich() + " m²");

        napCongNo();
        napLichSu();
    }

    private void napCongNo() {
        if (hoDangChon == null) {
            return;
        }
        int hoId = hoDangChon.getId();
        UiUtil.chayNen(this,
                () -> thuPhiService.layCongNoConLai(hoId),
                ds -> {
                    modelCongNo.setDuLieu(ds);
                    lblTongNo.setText(ds.isEmpty()
                            ? "Hộ này không còn khoản nào phải nộp"
                            : "Còn " + ds.size() + " khoản chưa nộp đủ · tổng "
                              + UiUtil.tien(tinhTongNo(ds)));
                });
    }

    private void napLichSu() {
        if (hoDangChon == null) {
            return;
        }
        int hoId = hoDangChon.getId();
        UiUtil.chayNen(this,
                () -> thuPhiService.layLichSuNop(hoId),
                modelLichSu::setDuLieu);
    }

    private BigDecimal tinhTongNo(List<PhaiThu> ds) {
        BigDecimal tong = BigDecimal.ZERO;
        for (PhaiThu p : ds) {
            tong = tong.add(p.getConNo());
        }
        return tong;
    }

    // ---------------------------- Thao tac -----------------------------

    private void ghiNhanNop() {
        PhaiThu phaiThu = modelCongNo.getAt(UiUtil.dongDangChon(bangCongNo));
        if (phaiThu == null) {
            UiUtil.canhBao(this, "Hãy chọn một khoản trong bảng công nợ");
            return;
        }

        ThuTienDialog hop = new ThuTienDialog(
                SwingUtilities.getWindowAncestor(this), phaiThu);
        hop.setVisible(true);
        if (!hop.daXacNhan()) {
            return;
        }

        UiUtil.chayNen(this,
                () -> thuPhiService.ghiNhanNop(
                        phaiThu.getId(), hop.getSoTien(), hop.getNgayNop(),
                        hop.getHinhThuc(), hop.getGhiChu()),
                maPhieu -> {
                    napCongNo();
                    napLichSu();
                    UiUtil.thongBao(this, "Đã ghi nhận. Mã phiếu: " + maPhieu);
                });
    }

    private void ghiNhanDongGop() {
        if (hoDangChon == null) {
            UiUtil.canhBao(this, "Hãy chọn một hộ trước");
            return;
        }
        HoKhau ho = hoDangChon;

        UiUtil.chayNen(this, khoanThuService::layDanhSach, dsTatCa -> {
            List<KhoanThu> dsTuNguyen = new ArrayList<>();
            for (KhoanThu kt : dsTatCa) {
                if (!kt.laBatBuoc() && KhoanThu.DANG_THU.equals(kt.getTrangThai())) {
                    dsTuNguyen.add(kt);
                }
            }
            if (dsTuNguyen.isEmpty()) {
                UiUtil.canhBao(this,
                        "Chưa có khoản đóng góp tự nguyện nào đang mở.\n"
                      + "Hãy tạo ở tab Khoản thu trước.");
                return;
            }

            DongGopDialog hop = new DongGopDialog(
                    SwingUtilities.getWindowAncestor(this), ho, dsTuNguyen);
            hop.setVisible(true);
            if (!hop.daXacNhan()) {
                return;
            }

            UiUtil.chayNen(this,
                    () -> thuPhiService.ghiNhanDongGop(
                            hop.getKhoanThu().getId(), ho.getId(),
                            hop.getSoTien(), hop.getNgayNop(),
                            hop.getHinhThuc(), hop.getGhiChu()),
                    maPhieu -> {
                        napLichSu();
                        UiUtil.thongBao(this,
                                "Đã ghi nhận đóng góp. Mã phiếu: " + maPhieu);
                    });
        });
    }

    private void inBienLai() {
        PhieuThu p = modelLichSu.getAt(UiUtil.dongDangChon(bangLichSu));
        if (p == null) {
            UiUtil.canhBao(this, "Hãy chọn một phiếu thu trong lịch sử");
            return;
        }
        new BienLaiDialog(SwingUtilities.getWindowAncestor(this), p)
                .setVisible(true);
    }

    private void huyPhieu() {
        PhieuThu p = modelLichSu.getAt(UiUtil.dongDangChon(bangLichSu));
        if (p == null) {
            UiUtil.canhBao(this, "Hãy chọn một phiếu thu trong lịch sử");
            return;
        }
        if (p.isDaHuy()) {
            UiUtil.canhBao(this, "Phiếu này đã bị huỷ");
            return;
        }

        String lyDo = JOptionPane.showInputDialog(this,
                "Lý do huỷ phiếu " + p.getMaPhieu() + ":",
                "Huỷ phiếu thu", JOptionPane.QUESTION_MESSAGE);
        if (lyDo == null) {
            return;
        }

        UiUtil.chayNen(this, () -> {
            thuPhiService.huyPhieu(p.getId(), lyDo);
            return null;
        }, khongDung -> {
            napCongNo();
            napLichSu();
            UiUtil.thongBao(this,
                    "Đã huỷ phiếu. Phiếu vẫn được giữ lại trong lịch sử để đối chiếu.");
        });
    }
}
