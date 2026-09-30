package com.bluemoon.view;

import com.bluemoon.util.CurrencyUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.math.BigDecimal;
import java.util.function.Consumer;

/** Cac ham dung chung cho toan bo giao dien. */
public final class UiUtil {

    public static final Color XANH_DAM  = new Color(0x1B3A5C);
    public static final Color XANH_NHAT = new Color(0xE8F0F7);
    public static final Color VANG_NHAT = new Color(0xFFF6D9);
    public static final Color DO_NHAT   = new Color(0xFCE4E4);
    public static final Color XANH_LA   = new Color(0xE3F5E8);
    public static final Color XAM_VIEN  = new Color(0xD5D9DE);

    private UiUtil() {
    }

    // --------------------------- Thong bao -----------------------------

    public static void baoLoi(Component cha, String noiDung) {
        JOptionPane.showMessageDialog(cha, noiDung, "Lỗi",
                JOptionPane.ERROR_MESSAGE);
    }

    public static void canhBao(Component cha, String noiDung) {
        JOptionPane.showMessageDialog(cha, noiDung, "Chưa hợp lệ",
                JOptionPane.WARNING_MESSAGE);
    }

    public static void thongBao(Component cha, String noiDung) {
        JOptionPane.showMessageDialog(cha, noiDung, "Thành công",
                JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean xacNhan(Component cha, String noiDung) {
        return JOptionPane.showConfirmDialog(cha, noiDung, "Xác nhận",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /**
     * Hien loi tu mot ngoai le, phan biet hai nhom.
     *
     * IllegalArgumentException va IllegalStateException la loi nguoi dung nhap
     * sai, hien canh bao nhe nhang. Cac loi con lai la loi he thong, hien thong
     * bao khac va in stack trace ra console de con go loi duoc.
     */
    public static void hienLoi(Component cha, Exception ex) {
        if (ex instanceof IllegalArgumentException
                || ex instanceof IllegalStateException) {
            canhBao(cha, ex.getMessage());
        } else {
            ex.printStackTrace();
            baoLoi(cha, "Không thao tác được với cơ sở dữ liệu.\n\n"
                      + "Chi tiết: " + ex.getMessage());
        }
    }

    // ------------------------ Chay viec nang -------------------------

    /**
     * Chay mot viec cham o luong nen roi tra ket qua ve luong giao dien.
     *
     * Truy van CSDL chay thang trong su kien bam nut se lam dong bang toan bo
     * cua so cho den khi xong. SwingWorker tach viec do sang luong khac.
     */
    public static <T> void chayNen(Component cha,
                                   ViecNen<T> viec,
                                   Consumer<T> khiXong) {
        chayNen(cha, viec, khiXong, ex -> hienLoi(cha, ex));
    }

    /**
     * Nhu tren, nhung tu quyet dinh xu ly khi co loi.
     *
     * Dung khi man hinh can lam them viec gi do sau khi bao loi, vi du xoa o mat
     * khau va dat lai con tro o man hinh dang nhap.
     */
    public static <T> void chayNen(Component cha,
                                   ViecNen<T> viec,
                                   Consumer<T> khiXong,
                                   Consumer<Exception> khiLoi) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return viec.chay();
            }

            @Override
            protected void done() {
                T ketQua;
                try {
                    // get() boc ngoai le that trong ExecutionException, phai
                    // lay getCause ra thi thong bao moi dung y nghia
                    ketQua = get();
                } catch (Exception ex) {
                    Throwable that = (ex.getCause() == null) ? ex : ex.getCause();
                    khiLoi.accept(that instanceof Exception e
                                  ? e : new Exception(that));
                    return;
                }
                // Loi phat sinh trong khiXong khong duoc lan sang nhanh bao loi
                // cua tac vu nen, neu khong thong bao se gay hieu nham
                khiXong.accept(ketQua);
            }
        }.execute();
    }

    /** Viec chay o luong nen, duoc phep nem ngoai le. */
    @FunctionalInterface
    public interface ViecNen<T> {
        T chay() throws Exception;
    }

    // ---------------------------- Thanh phan ---------------------------

    public static JLabel nhan(String chu) {
        JLabel l = new JLabel(chu);
        l.setFont(l.getFont().deriveFont(Font.PLAIN));
        return l;
    }

    public static JLabel nhanDam(String chu) {
        JLabel l = new JLabel(chu);
        l.setFont(l.getFont().deriveFont(Font.BOLD));
        return l;
    }

    public static JButton nut(String chu) {
        JButton b = new JButton(chu);
        b.setFocusPainted(false);
        return b;
    }

    public static JButton nutChinh(String chu) {
        JButton b = nut(chu);
        b.setBackground(XANH_DAM);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setBorderPainted(false);
        return b;
    }

    /** Thanh cong cu o phia tren cac panel danh sach. */
    public static JPanel thanhCongCu() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        p.setBackground(XANH_NHAT);
        return p;
    }

    /** O tom tat o phia duoi cac panel danh sach. */
    public static JLabel dongTomTat() {
        JLabel l = new JLabel(" ");
        l.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        l.setForeground(new Color(0x51606E));
        return l;
    }

    /** O so lieu lon tren man hinh thong ke. */
    public static JPanel oSoLieu(String tieuDe, JLabel oGiaTri, Color mauNen) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setBackground(mauNen);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(XAM_VIEN),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)));

        JLabel l = new JLabel(tieuDe);
        l.setForeground(new Color(0x51606E));
        oGiaTri.setFont(oGiaTri.getFont().deriveFont(Font.BOLD, 19f));

        p.add(l, BorderLayout.NORTH);
        p.add(oGiaTri, BorderLayout.CENTER);
        return p;
    }

    // ----------------------------- Bang --------------------------------

    /** Chinh bang cho de doc: chieu cao dong, mau dong chon, khong keo cot lung tung. */
    public static void trangTriBang(JTable bang) {
        bang.setRowHeight(26);
        bang.setSelectionBackground(XANH_NHAT);
        bang.setSelectionForeground(Color.BLACK);
        bang.setGridColor(new Color(0xE6E9EC));
        bang.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        bang.getTableHeader().setReorderingAllowed(false);
        bang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    }

    /** Can phai cho cac cot tien va so. Cot so can trai doc rat kho so sanh. */
    public static void canPhai(JTable bang, int... cotSo) {
        DefaultTableCellRenderer r = new DefaultTableCellRenderer();
        r.setHorizontalAlignment(SwingConstants.RIGHT);
        for (int cot : cotSo) {
            bang.getColumnModel().getColumn(cot).setCellRenderer(r);
        }
    }

    public static void datDoRong(JTable bang, int... doRong) {
        for (int i = 0; i < doRong.length && i < bang.getColumnCount(); i++) {
            bang.getColumnModel().getColumn(i).setPreferredWidth(doRong[i]);
        }
    }

    /**
     * Doc dong dang duoc chon, da doi sang chi so cua model.
     *
     * convertRowIndexToModel la bat buoc khi bang co sap xep hoac loc. Quen dong
     * nay la loi kinh dien: nguoi dung bam sap xep theo tang, chon dong thu ba,
     * va phan mem sua nham sang ho khac.
     *
     * @return -1 neu chua chon dong nao
     */
    public static int dongDangChon(JTable bang) {
        int dong = bang.getSelectedRow();
        return dong < 0 ? -1 : bang.convertRowIndexToModel(dong);
    }

    public static String tien(BigDecimal soTien) {
        return CurrencyUtil.tien(soTien);
    }

    /**
     * Ngat mot doan chu dai thanh nhieu dong.
     *
     * JOptionPane khong tu xuong dong, nen mot thong bao loi co chua chuoi ket
     * noi dai se keo hop thoai rong ra het man hinh.
     */
    public static String ngatDong(String chu, int soKyTuMoiDong) {
        if (chu == null || chu.length() <= soKyTuMoiDong) {
            return chu == null ? "" : chu;
        }
        StringBuilder ketQua = new StringBuilder();
        int daDung = 0;

        for (String tu : chu.split(" ")) {
            // Tu qua dai (vi du chuoi ket noi JDBC) thi cat cung giua chung
            while (tu.length() > soKyTuMoiDong) {
                if (daDung > 0) {
                    ketQua.append('\n');
                    daDung = 0;
                }
                ketQua.append(tu, 0, soKyTuMoiDong).append('\n');
                tu = tu.substring(soKyTuMoiDong);
            }
            if (daDung > 0 && daDung + 1 + tu.length() > soKyTuMoiDong) {
                ketQua.append('\n');
                daDung = 0;
            } else if (daDung > 0) {
                ketQua.append(' ');
                daDung++;
            }
            ketQua.append(tu);
            daDung += tu.length();
        }
        return ketQua.toString();
    }
}
