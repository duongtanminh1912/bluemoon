package com.bluemoon.view.panel;

import com.bluemoon.dao.ThongKeDAO;
import com.bluemoon.model.PhaiThu;
import com.bluemoon.model.ThongKeRow;
import com.bluemoon.service.KhoanThuService;
import com.bluemoon.service.ThongKeService;
import com.bluemoon.util.CurrencyUtil;
import com.bluemoon.view.BieuDoCot;
import com.bluemoon.view.UiUtil;
import com.bluemoon.view.table.ThongKeTableModel;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Man hinh thong ke.
 *
 * Bon o so lieu o tren tra loi cau hoi "ky nay thu duoc bao nhieu", bang o giua
 * tach theo tung khoan, bieu do so sanh phai thu voi da thu. Bam mot khoan roi
 * bam "Xem ho chua nop" de ra danh sach di nhac.
 */
public class ThongKePanel extends JPanel {

    private final ThongKeService  thongKeService  = new ThongKeService();
    private final KhoanThuService khoanThuService = new KhoanThuService();

    private final ThongKeTableModel model = new ThongKeTableModel();
    private final JTable bang = new JTable(model);

    private final JComboBox<String> cbKy = new JComboBox<>();
    private final BieuDoCot bieuDo = new BieuDoCot();

    private final JLabel lblPhaiThu = new JLabel("—");
    private final JLabel lblDaThu   = new JLabel("—");
    private final JLabel lblConNo   = new JLabel("—");
    private final JLabel lblTyLe    = new JLabel("—");
    private final JLabel lblDongGop = UiUtil.dongTomTat();

    public ThongKePanel() {
        setLayout(new BorderLayout());

        add(dungThanhCongCu(), BorderLayout.NORTH);
        add(dungThanChinh(), BorderLayout.CENTER);
        add(lblDongGop, BorderLayout.SOUTH);

        UiUtil.trangTriBang(bang);
        UiUtil.canPhai(bang, 2, 3, 4, 5, 6, 7);
        UiUtil.datDoRong(bang, 220, 90, 70, 90, 120, 120, 120, 80);

        napDanhSachKy();
    }

    private JPanel dungThanhCongCu() {
        JPanel thanh = UiUtil.thanhCongCu();

        JButton btnXem       = UiUtil.nutChinh("Xem thống kê");
        JButton btnHoChuaNop = UiUtil.nut("Xem hộ chưa nộp");
        JButton btnXuat      = UiUtil.nut("Xuất báo cáo");

        btnXem.addActionListener(e -> napThongKe());
        btnHoChuaNop.addActionListener(e -> xemHoChuaNop());
        btnXuat.addActionListener(e -> xuatBaoCao());
        cbKy.addActionListener(e -> napThongKe());

        thanh.add(UiUtil.nhan("Kỳ thu:"));
        thanh.add(cbKy);
        thanh.add(btnXem);
        thanh.add(Box.createHorizontalStrut(16));
        thanh.add(btnHoChuaNop);
        thanh.add(btnXuat);
        return thanh;
    }

    private JPanel dungThanChinh() {
        JPanel giua = new JPanel(new BorderLayout(0, 10));
        giua.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        giua.add(dungOSoLieu(), BorderLayout.NORTH);

        JSplitPane chia = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(bang), bieuDo);
        chia.setResizeWeight(0.52);
        chia.setDividerLocation(230);
        giua.add(chia, BorderLayout.CENTER);

        return giua;
    }

    private JPanel dungOSoLieu() {
        JPanel p = new JPanel(new GridLayout(1, 4, 10, 0));
        p.add(UiUtil.oSoLieu("Tổng phải thu", lblPhaiThu, UiUtil.XANH_NHAT));
        p.add(UiUtil.oSoLieu("Đã thu", lblDaThu, UiUtil.XANH_LA));
        p.add(UiUtil.oSoLieu("Còn nợ", lblConNo, UiUtil.VANG_NHAT));
        p.add(UiUtil.oSoLieu("Tỷ lệ hoàn thành", lblTyLe, UiUtil.XANH_NHAT));
        return p;
    }

    // --------------------------- Nap du lieu ---------------------------

    /** Nap danh sach ky vao o chon roi hien thong ke cua ky moi nhat. */
    public void napDanhSachKy() {
        UiUtil.chayNen(this, khoanThuService::layDanhSachKy, dsKy -> {
            cbKy.removeAllItems();
            for (String ky : dsKy) {
                cbKy.addItem(ky);
            }
            if (dsKy.isEmpty()) {
                cbKy.addItem(KhoanThuService.kyThuHienTai());
            }
            napThongKe();
        });
    }

    private void napThongKe() {
        String ky = (String) cbKy.getSelectedItem();
        if (ky == null) {
            return;
        }

        UiUtil.chayNen(this,
                () -> thongKeService.tongQuan(ky),
                tongQuan -> {
                    lblPhaiThu.setText(CurrencyUtil.tien(tongQuan.tongPhaiThu()));
                    lblDaThu.setText(CurrencyUtil.tien(tongQuan.tongDaThu()));
                    lblConNo.setText(CurrencyUtil.tien(tongQuan.tongConNo()));
                    lblTyLe.setText(tongQuan.tyLe().toPlainString() + "%");
                });

        UiUtil.chayNen(this,
                () -> thongKeService.chiTietTheoKhoanThu(ky),
                ds -> {
                    model.setDuLieu(ds);
                    veBieuDo(ky, ds);
                });

        napThongKeDongGop(ky);
    }

    /** Ky tu nguyen duoc thong ke rieng vi khong co so phai thu de so sanh. */
    private void napThongKeDongGop(String ky) {
        UiUtil.chayNen(this,
                () -> thongKeService.thongKeDongGop(ky),
                ds -> {
                    if (ds.isEmpty()) {
                        lblDongGop.setText(" ");
                        return;
                    }
                    StringBuilder s = new StringBuilder("Đóng góp tự nguyện:  ");
                    for (ThongKeDAO.DongGop d : ds) {
                        s.append(d.tenKhoanThu()).append(": ")
                         .append(d.soHoDongGop()).append(" hộ, thu ")
                         .append(CurrencyUtil.tien(d.tongThu()))
                         .append(", trung bình ")
                         .append(CurrencyUtil.tien(d.mucTrungBinh()))
                         .append("   ·   ");
                    }
                    lblDongGop.setText(s.toString());
                });
    }

    private void veBieuDo(String ky, List<ThongKeRow> ds) {
        List<BieuDoCot.Muc> dsMuc = new ArrayList<>();
        for (ThongKeRow r : ds) {
            // Khoan tu nguyen khong co so phai thu, dua vao bieu do se lech truc
            if (!r.laTuNguyen()) {
                dsMuc.add(new BieuDoCot.Muc(
                        r.getTenKhoanThu(), r.getPhaiThu(), r.getDaThu()));
            }
        }
        bieuDo.setDuLieu("Phải thu và đã thu theo khoản — kỳ " + ky, dsMuc);
    }

    // ---------------------------- Thao tac -----------------------------

    private void xemHoChuaNop() {
        int dong = UiUtil.dongDangChon(bang);
        ThongKeRow r = model.getAt(dong);
        if (r == null) {
            UiUtil.canhBao(this, "Hãy chọn một khoản thu trong bảng");
            return;
        }
        if (r.laTuNguyen()) {
            UiUtil.canhBao(this,
                    "Khoản tự nguyện không có danh sách hộ chưa nộp,\n"
                  + "vì hộ không bị ràng buộc phải đóng.");
            return;
        }

        String ky = (String) cbKy.getSelectedItem();
        UiUtil.chayNen(this,
                () -> {
                    // Tim id khoan thu theo ten trong ky dang chon
                    var dsKhoan = khoanThuService.layTheoKy(ky);
                    for (var kt : dsKhoan) {
                        if (kt.getTenKhoanThu().equals(r.getTenKhoanThu())) {
                            return thongKeService.hoChuaNop(kt.getId());
                        }
                    }
                    return new ArrayList<PhaiThu>();
                },
                dsHo -> hienBangHoChuaNop(r.getTenKhoanThu(), dsHo));
    }

    private void hienBangHoChuaNop(String tenKhoanThu, List<PhaiThu> dsHo) {
        if (dsHo.isEmpty()) {
            UiUtil.thongBao(this, "Mọi hộ đã nộp đủ khoản này.");
            return;
        }

        var modelPhu = new com.bluemoon.view.table.CongNoTableModel();
        modelPhu.setDuLieu(dsHo);

        JTable bangPhu = new JTable(modelPhu);
        UiUtil.trangTriBang(bangPhu);
        UiUtil.canPhai(bangPhu, 3, 4, 5);

        JScrollPane cuon = new JScrollPane(bangPhu);
        cuon.setPreferredSize(new Dimension(820, 340));

        JButton btnXuat = UiUtil.nut("Xuất danh sách này");
        btnXuat.addActionListener(e -> xuatHoChuaNop(dsHo));

        JPanel noiDung = new JPanel(new BorderLayout(0, 8));
        noiDung.add(new JLabel(dsHo.size() + " hộ chưa nộp đủ khoản \""
                + tenKhoanThu + "\""), BorderLayout.NORTH);
        noiDung.add(cuon, BorderLayout.CENTER);
        JPanel duoi = new JPanel(new FlowLayout(FlowLayout.LEFT));
        duoi.add(btnXuat);
        noiDung.add(duoi, BorderLayout.SOUTH);

        JOptionPane.showMessageDialog(this, noiDung,
                "Danh sách hộ chưa nộp", JOptionPane.PLAIN_MESSAGE);
    }

    private void xuatHoChuaNop(List<PhaiThu> dsHo) {
        File file = chonNoiLuu("ho_chua_nop.csv");
        if (file == null) {
            return;
        }
        UiUtil.chayNen(this, () -> {
            thongKeService.xuatHoChuaNop(file, dsHo);
            return null;
        }, khongDung -> UiUtil.thongBao(this,
                "Đã lưu: " + file.getAbsolutePath()));
    }

    private void xuatBaoCao() {
        if (model.getRowCount() == 0) {
            UiUtil.canhBao(this, "Kỳ này chưa có dữ liệu để xuất");
            return;
        }
        String ky = (String) cbKy.getSelectedItem();
        File file = chonNoiLuu("thong_ke_" + ky + ".csv");
        if (file == null) {
            return;
        }

        List<ThongKeRow> ds = model.getDuLieu();
        UiUtil.chayNen(this, () -> {
            thongKeService.xuatThongKe(file, ky, ds);
            return null;
        }, khongDung -> UiUtil.thongBao(this,
                "Đã lưu: " + file.getAbsolutePath()
              + "\n\nMở bằng Excel để xem hoặc in."));
    }

    private File chonNoiLuu(String tenGoiY) {
        JFileChooser chon = new JFileChooser();
        chon.setSelectedFile(new File(tenGoiY));
        chon.setDialogTitle("Lưu báo cáo");

        if (chon.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        File file = chon.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getAbsolutePath() + ".csv");
        }
        if (file.exists() && !UiUtil.xacNhan(this,
                "File đã tồn tại. Ghi đè?")) {
            return null;
        }
        return file;
    }
}
