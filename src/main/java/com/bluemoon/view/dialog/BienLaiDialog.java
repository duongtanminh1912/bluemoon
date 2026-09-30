package com.bluemoon.view.dialog;

import com.bluemoon.model.PhieuThu;
import com.bluemoon.util.CurrencyUtil;
import com.bluemoon.util.DocSoUtil;
import com.bluemoon.view.Form;
import com.bluemoon.view.UiUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.print.PrinterException;

/**
 * Bien lai thu tien, xem truoc va in.
 *
 * Dung JTextArea voi font deu chieu ngang (monospaced) de cac cot thang hang
 * khi in ra giay, va goi thang ham print san co cua Swing - khong can them thu
 * vien nao.
 */
public class BienLaiDialog extends JDialog {

    private final JTextArea vungBienLai = new JTextArea(22, 50);

    public BienLaiDialog(Window cha, PhieuThu p) {
        super(cha, "Biên lai " + p.getMaPhieu(), ModalityType.APPLICATION_MODAL);

        vungBienLai.setFont(fontDeuChieuNgang());
        vungBienLai.setEditable(false);
        vungBienLai.setText(dungNoiDung(p));
        vungBienLai.setCaretPosition(0);
        vungBienLai.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JButton btnIn    = UiUtil.nutChinh("In biên lai");
        JButton btnDong  = UiUtil.nut("Đóng");

        btnIn.addActionListener(e -> {
            try {
                vungBienLai.print();
            } catch (PrinterException ex) {
                UiUtil.baoLoi(this, "Không in được: " + ex.getMessage());
            }
        });
        btnDong.addActionListener(e -> dispose());

        setLayout(new BorderLayout());
        add(new JScrollPane(vungBienLai), BorderLayout.CENTER);
        add(Form.thanhNut(btnIn, btnDong), BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(cha);
    }

    private String dungNoiDung(PhieuThu p) {
        StringBuilder s = new StringBuilder();
        s.append("      BAN QUẢN TRỊ CHUNG CƯ BLUEMOON\n");
        s.append("        Ngã tư Văn Phú, Hà Nội\n");
        s.append("\n");
        s.append("           BIÊN LAI THU TIỀN\n");
        s.append("\n");
        s.append("Mã phiếu    : ").append(p.getMaPhieu()).append('\n');
        s.append("Ngày nộp    : ").append(CurrencyUtil.ngay(p.getNgayNop())).append('\n');
        s.append("\n");
        s.append("Căn hộ      : ").append(p.getSoCanHo()).append('\n');
        s.append("Mã hộ khẩu  : ").append(p.getMaHoKhau()).append('\n');
        s.append("Chủ hộ      : ")
         .append(p.getTenChuHo() == null ? "" : p.getTenChuHo()).append('\n');
        s.append("\n");
        s.append("Khoản thu   : ").append(p.getTenKhoanThu()).append('\n');
        s.append("Kỳ thu      : ").append(p.getKyThu()).append('\n');
        s.append("Hình thức   : ").append(p.getTenHinhThuc()).append('\n');
        if (p.getGhiChu() != null && !p.getGhiChu().isBlank()) {
            s.append(xuongDong("Ghi chú     : ", p.getGhiChu()));
        }
        s.append("\n");
        s.append("----------------------------------------------\n");
        s.append("SỐ TIỀN     : ").append(CurrencyUtil.tien(p.getSoTien())).append('\n');
        s.append(xuongDong("Bằng chữ    : ", DocSoUtil.docTien(p.getSoTien())));
        s.append("----------------------------------------------\n");
        s.append("\n");
        s.append("Người nộp tiền              Người thu tiền\n");
        s.append("  (ký, ghi rõ họ tên)      ")
         .append(p.getTenNguoiThu() == null ? "" : p.getTenNguoiThu()).append('\n');
        return s.toString();
    }

    /**
     * Ngat noi dung dai thanh nhieu dong cho vua kho giay.
     *
     * Khong dung setLineWrap cua JTextArea vi no ngat theo be rong cua so, lam
     * lech cac cot da can le bang khoang trang. O day ngat theo so ky tu co dinh
     * va thut le cac dong tiep theo cho thang hang voi dong dau.
     */
    private static String xuongDong(String nhan, String noiDung) {
        StringBuilder s = new StringBuilder();
        String thutLe = " ".repeat(nhan.length());
        int conLai = RONG_BIEN_LAI - nhan.length();

        String dongHienTai = nhan;
        int daDung = 0;

        for (String tu : noiDung.trim().split("\\s+")) {
            if (daDung > 0 && daDung + 1 + tu.length() > conLai) {
                s.append(dongHienTai).append('\n');
                dongHienTai = thutLe;
                daDung = 0;
            }
            if (daDung > 0) {
                dongHienTai += " ";
                daDung++;
            }
            dongHienTai += tu;
            daDung += tu.length();
        }
        s.append(dongHienTai).append('\n');
        return s.toString();
    }

    /** Be rong bien lai tinh bang so ky tu, khop voi duong ke ngang o tren. */
    private static final int RONG_BIEN_LAI = 46;

    /** Cac chu co dau kho nhat, dung de thu xem font co hien duoc khong. */
    private static final String CHU_THU = "ăâđêôơưẦỀỒỚỬỰỸạọụỵ";

    /**
     * Chon font deu chieu ngang hien duoc day du chu tieng Viet.
     *
     * Font.MONOSPACED khong phai mot font that ma la ten logic, Java tu ghep tu
     * nhieu font cua may: chu nao font chinh khong co thi no muon tu font khac.
     * Mot font that duoc goi thang bang ten khong co co che do - thieu chu nao
     * la hien o vuong chu do.
     *
     * Vi vay chi nhan mot font co ten khi da thu thay no hien du chu co dau;
     * khong thi quay ve font logic de con co che thay the tung chu.
     */
    private static Font fontDeuChieuNgang() {
        String[] uuTien = {"Consolas", "Courier New", "DejaVu Sans Mono",
                           "Liberation Mono", "Noto Sans Mono"};

        for (String ten : uuTien) {
            Font font = new Font(ten, Font.PLAIN, 13);

            // getFamily tra ve ten that duoc dung; khac ten yeu cau nghia la
            // may khong co font do va Java da thay bang font mac dinh
            if (!font.getFamily().equalsIgnoreCase(ten)) {
                continue;
            }
            if (font.canDisplayUpTo(CHU_THU) < 0) {
                return font;
            }
        }
        return new Font(Font.MONOSPACED, Font.PLAIN, 13);
    }
}
