package com.bluemoon;

import com.bluemoon.model.*;
import com.bluemoon.view.BieuDoCot;
import com.bluemoon.view.UiUtil;
import com.bluemoon.view.dialog.BienLaiDialog;
import com.bluemoon.view.dialog.KhoanThuDialog;
import com.bluemoon.view.dialog.ThuTienDialog;
import com.bluemoon.view.table.CongNoTableModel;
import com.bluemoon.view.table.ThongKeTableModel;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Dung cac man hinh voi du lieu gia roi chup lai thanh anh PNG.
 *
 * Muc dich la kiem tra phan ve: bang bieu, bieu do tu ve bang Java2D va cac hop
 * thoai co bo cuc dung khong, ma khong can co MySQL. Day khong phai mot phan
 * cua ung dung, chi la cong cu kiem tra.
 *
 * Cach chay (can mot man hinh ao tren may khong co giao dien):
 *     xvfb-run -a java -cp target/classes com.bluemoon.AnhManHinh thu_muc_luu
 */
public class AnhManHinh {

    public static void main(String[] args) throws Exception {
        File thuMuc = new File(args.length > 0 ? args[0] : "anh-man-hinh");
        thuMuc.mkdirs();

        SwingUtilities.invokeAndWait(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception boQua) {
                // Dung giao dien mac dinh
            }
        });

        chupBieuDo(thuMuc);
        chupBangCongNo(thuMuc);
        chupBangThongKe(thuMuc);
        chupHopThoai(thuMuc, "thu-tien.png", taoHopThuTien());
        chupHopThoai(thuMuc, "bien-lai.png", taoHopBienLai());
        chupHopThoai(thuMuc, "khoan-thu.png", taoHopKhoanThu());

        System.out.println("Da luu anh vao " + thuMuc.getAbsolutePath());
        System.exit(0);
    }

    // ------------------------- Cac man hinh ----------------------------

    private static void chupBieuDo(File thuMuc) throws Exception {
        BieuDoCot bieuDo = new BieuDoCot();
        bieuDo.setDuLieu("Phải thu và đã thu theo khoản — kỳ 2026-09", List.of(
                new BieuDoCot.Muc("Phí dịch vụ",
                        new BigDecimal("6853055"), new BigDecimal("3253750")),
                new BieuDoCot.Muc("Phí quản lý",
                        new BigDecimal("5643810"), new BigDecimal("1172500")),
                new BieuDoCot.Muc("Phí gửi xe máy",
                        new BigDecimal("350000"), new BigDecimal("350000")),
                new BieuDoCot.Muc("Phí gửi ô tô",
                        new BigDecimal("2400000"), new BigDecimal("1200000"))));

        chup(bieuDo, new Dimension(780, 260), new File(thuMuc, "bieu-do.png"));
    }

    private static void chupBangCongNo(File thuMuc) throws Exception {
        CongNoTableModel model = new CongNoTableModel();
        model.setDuLieu(taoDuLieuCongNo());

        JTable bang = new JTable(model);
        UiUtil.trangTriBang(bang);
        UiUtil.canPhai(bang, 3, 4, 5);
        UiUtil.datDoRong(bang, 200, 90, 100, 110, 110, 110, 150);

        chup(boc(bang, "Công nợ của hộ 0601"),
             new Dimension(950, 210), new File(thuMuc, "bang-cong-no.png"));
    }

    private static void chupBangThongKe(File thuMuc) throws Exception {
        ThongKeTableModel model = new ThongKeTableModel();
        model.setDuLieu(taoDuLieuThongKe());

        JTable bang = new JTable(model);
        UiUtil.trangTriBang(bang);
        UiUtil.canPhai(bang, 2, 3, 4, 5, 6, 7);
        UiUtil.datDoRong(bang, 190, 90, 70, 90, 110, 110, 110, 80);

        JPanel oSoLieu = new JPanel(new GridLayout(1, 4, 10, 0));
        oSoLieu.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        oSoLieu.setBackground(Color.WHITE);
        oSoLieu.add(UiUtil.oSoLieu("Tổng phải thu",
                new JLabel("12.846.865 đ"), UiUtil.XANH_NHAT));
        oSoLieu.add(UiUtil.oSoLieu("Đã thu",
                new JLabel("4.426.250 đ"), UiUtil.XANH_LA));
        oSoLieu.add(UiUtil.oSoLieu("Còn nợ",
                new JLabel("8.420.615 đ"), UiUtil.VANG_NHAT));
        oSoLieu.add(UiUtil.oSoLieu("Tỷ lệ hoàn thành",
                new JLabel("34,5%"), UiUtil.XANH_NHAT));

        JPanel tong = new JPanel(new BorderLayout());
        tong.setBackground(Color.WHITE);
        tong.add(oSoLieu, BorderLayout.NORTH);
        tong.add(boc(bang, "Thống kê theo khoản thu — kỳ 2026-09"),
                 BorderLayout.CENTER);

        chup(tong, new Dimension(980, 300), new File(thuMuc, "thong-ke.png"));
    }

    private static JDialog taoHopThuTien() {
        return new ThuTienDialog(null, taoDuLieuCongNo().get(0));
    }

    private static JDialog taoHopBienLai() {
        PhieuThu p = new PhieuThu();
        p.setMaPhieu("PT202609-0004");
        p.setNgayNop(LocalDate.of(2026, 9, 10));
        p.setSoCanHo("0603");
        p.setMaHoKhau("HK004");
        p.setTenChuHo("Vũ Thị Mai");
        p.setTenKhoanThu("Phí dịch vụ");
        p.setKyThu("2026-09");
        p.setHinhThuc(PhieuThu.TIEN_MAT);
        p.setSoTien(new BigDecimal("300000"));
        p.setGhiChu("Nộp trước một phần, phần còn lại hẹn cuối tháng");
        p.setTenNguoiThu("Trần Thị Kế");
        return new BienLaiDialog(null, p);
    }

    private static JDialog taoHopKhoanThu() {
        return new KhoanThuDialog(null, null);
    }

    // --------------------------- Du lieu gia ---------------------------

    private static List<PhaiThu> taoDuLieuCongNo() {
        List<PhaiThu> ds = new ArrayList<>();
        ds.add(taoPhaiThu("Phí dịch vụ", "2026-09", "641750", "0",
                LocalDate.of(2026, 9, 20), PhaiThu.CHUA_NOP));
        ds.add(taoPhaiThu("Phí quản lý", "2026-09", "528500", "200000",
                LocalDate.of(2026, 9, 20), PhaiThu.NOP_MOT_PHAN));
        ds.add(taoPhaiThu("Phí dịch vụ", "2026-08", "641750", "641750",
                LocalDate.of(2026, 8, 20), PhaiThu.DA_NOP_DU));
        ds.add(taoPhaiThu("Phí gửi xe máy", "2026-09", "140000", "0",
                LocalDate.of(2026, 9, 20), PhaiThu.CHUA_NOP));
        return ds;
    }

    private static PhaiThu taoPhaiThu(String ten, String ky, String phaiNop,
                                      String daNop, LocalDate hanNop,
                                      String trangThai) {
        PhaiThu p = new PhaiThu();
        p.setId(1);
        p.setTenKhoanThu(ten);
        p.setKyThu(ky);
        p.setHanNop(hanNop);
        p.setSoTienPhaiNop(new BigDecimal(phaiNop));
        p.setSoTienDaNop(new BigDecimal(daNop));
        p.setTrangThai(trangThai);
        p.setLoaiKhoanThu(KhoanThu.BAT_BUOC);
        p.setSoCanHo("0601");
        p.setTenChuHo("Phạm Minh Tuấn");
        return p;
    }

    private static List<ThongKeRow> taoDuLieuThongKe() {
        List<ThongKeRow> ds = new ArrayList<>();
        ds.add(taoDongThongKe("Phí dịch vụ", KhoanThu.BAT_BUOC, 9, 3,
                "6853055", "3253750"));
        ds.add(taoDongThongKe("Phí quản lý", KhoanThu.BAT_BUOC, 9, 2,
                "5643810", "1172500"));
        ds.add(taoDongThongKe("Quỹ vì người nghèo", KhoanThu.TU_NGUYEN, 0, 0,
                "0", "3000000"));
        return ds;
    }

    private static ThongKeRow taoDongThongKe(String ten, String loai, int soHo,
                                             int soHoDaNop, String phaiThu,
                                             String daThu) {
        ThongKeRow r = new ThongKeRow();
        r.setTenKhoanThu(ten);
        r.setLoai(loai);
        r.setKyThu("2026-09");
        r.setSoHo(soHo);
        r.setSoHoDaNop(soHoDaNop);
        r.setPhaiThu(new BigDecimal(phaiThu));
        r.setDaThu(new BigDecimal(daThu));
        return r;
    }

    // --------------------------- Ham chup ------------------------------

    private static JPanel boc(JTable bang, String tieuDe) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JScrollPane cuon = new JScrollPane(bang);
        cuon.setBorder(BorderFactory.createLineBorder(UiUtil.XAM_VIEN));

        p.add(UiUtil.nhanDam(tieuDe), BorderLayout.NORTH);
        p.add(cuon, BorderLayout.CENTER);
        return p;
    }

    /** Dat kich thuoc, bo tri roi ve thanh phan ra anh. */
    private static void chup(JComponent thanhPhan, Dimension kichThuoc, File file)
            throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            JFrame khung = new JFrame();
            khung.setUndecorated(true);
            khung.getContentPane().add(thanhPhan);
            khung.setSize(kichThuoc);
            khung.setVisible(true);
            ve(khung.getContentPane(), kichThuoc, file);
            khung.dispose();
        });
    }

    /**
     * Hop thoai duoc mo o che do khong chan (MODELESS).
     *
     * Che do mac dinh cua cac hop thoai la APPLICATION_MODAL, setVisible se
     * dung lai cho den khi nguoi dung dong - o day khong co ai bam nen phai doi
     * sang MODELESS.
     */
    private static void chupHopThoai(File thuMuc, String tenFile, JDialog hopThoai)
            throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            hopThoai.setModalityType(Dialog.ModalityType.MODELESS);
            hopThoai.pack();
            hopThoai.setVisible(true);
            Dimension d = hopThoai.getContentPane().getSize();
            ve(hopThoai.getContentPane(), d, new File(thuMuc, tenFile));
            hopThoai.dispose();
        });
    }

    private static void ve(Container thanhPhan, Dimension kichThuoc, File file) {
        BufferedImage anh = new BufferedImage(
                Math.max(1, kichThuoc.width), Math.max(1, kichThuoc.height),
                BufferedImage.TYPE_INT_RGB);

        Graphics2D g = anh.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, anh.getWidth(), anh.getHeight());
        thanhPhan.printAll(g);
        g.dispose();

        try {
            ImageIO.write(anh, "png", file);
            System.out.println("  " + file.getName()
                    + "  (" + anh.getWidth() + "x" + anh.getHeight() + ")");
        } catch (Exception ex) {
            System.err.println("Không lưu được " + file + ": " + ex.getMessage());
        }
    }
}
