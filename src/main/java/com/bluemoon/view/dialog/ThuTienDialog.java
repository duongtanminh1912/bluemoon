package com.bluemoon.view.dialog;

import com.bluemoon.model.PhaiThu;
import com.bluemoon.util.CurrencyUtil;
import com.bluemoon.view.Form;
import com.bluemoon.view.UiUtil;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Hop thoai ghi nhan nop tien cho mot khoan bat buoc.
 *
 * O so tien duoc dien san bang so con no, vi phan lon truong hop ho nop du mot
 * lan - nhan viec thu chi con mot cu bam. Van cho sua de nhan nop mot phan.
 */
public class ThuTienDialog extends JDialog {

    private final JTextField txtSoTien = new JTextField(14);
    private final JTextField txtNgayNop = new JTextField(12);
    private final JComboBox<String> cbHinhThuc =
            new JComboBox<>(new String[]{"Tiền mặt", "Chuyển khoản"});
    private final JTextField txtGhiChu = new JTextField(24);
    private final JLabel lblConLai = new JLabel();

    private final PhaiThu phaiThu;
    private boolean daXacNhan = false;

    public ThuTienDialog(Window cha, PhaiThu phaiThu) {
        super(cha, "Ghi nhận nộp tiền", ModalityType.APPLICATION_MODAL);
        this.phaiThu = phaiThu;

        Form form = new Form();
        form.themCaDong(UiUtil.nhanDam(
                phaiThu.getSoCanHo() + " — "
                + (phaiThu.getTenChuHo() == null ? "chưa có chủ hộ"
                                                 : phaiThu.getTenChuHo())));
        form.themCaDong(new JSeparator());

        form.them("Khoản thu:", UiUtil.nhan(
                phaiThu.getTenKhoanThu() + " (" + phaiThu.getKyThu() + ")"));
        form.them("Phải nộp:", UiUtil.nhan(
                CurrencyUtil.tien(phaiThu.getSoTienPhaiNop())));
        form.them("Đã nộp:", UiUtil.nhan(
                CurrencyUtil.tien(phaiThu.getSoTienDaNop())));
        form.them("Còn nợ:", UiUtil.nhanDam(
                CurrencyUtil.tien(phaiThu.getConNo())));
        form.themCaDong(new JSeparator());

        form.them("Số tiền nộp:", txtSoTien);
        form.themCaDong(lblConLai);
        form.them("Ngày nộp:", txtNgayNop);
        form.them("Hình thức:", cbHinhThuc);
        form.them("Ghi chú:", txtGhiChu);

        txtSoTien.setText(CurrencyUtil.so(phaiThu.getConNo()));
        txtNgayNop.setText(CurrencyUtil.ngay(LocalDate.now()));

        JButton btnNopDu  = UiUtil.nut("Điền số còn nợ");
        JButton btnGhi    = UiUtil.nutChinh("Ghi nhận");
        JButton btnHuy    = UiUtil.nut("Huỷ");

        btnNopDu.addActionListener(e -> {
            txtSoTien.setText(CurrencyUtil.so(phaiThu.getConNo()));
            capNhatConLai();
        });
        btnGhi.addActionListener(e -> xacNhan());
        btnHuy.addActionListener(e -> dispose());

        // Cap nhat dong "sau khi nop con lai" theo tung ky tu go vao
        txtSoTien.getDocument().addDocumentListener(
                new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) {
                capNhatConLai();
            }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) {
                capNhatConLai();
            }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) {
                capNhatConLai();
            }
        });

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(Form.thanhNut(btnNopDu, btnGhi, btnHuy), BorderLayout.SOUTH);

        capNhatConLai();
        pack();
        setLocationRelativeTo(cha);
        getRootPane().setDefaultButton(btnGhi);
    }

    /** Cho nguoi thu thay ngay ho se con no bao nhieu sau lan nop nay. */
    private void capNhatConLai() {
        try {
            BigDecimal nop = CurrencyUtil.docTien(txtSoTien.getText());
            BigDecimal conLai = phaiThu.getConNo().subtract(nop);

            if (nop.signum() <= 0) {
                lblConLai.setText("Số tiền phải lớn hơn 0");
                lblConLai.setForeground(new Color(0xB3261E));
            } else if (conLai.signum() < 0) {
                lblConLai.setText("Vượt quá số còn nợ "
                        + CurrencyUtil.tien(phaiThu.getConNo()));
                lblConLai.setForeground(new Color(0xB3261E));
            } else if (conLai.signum() == 0) {
                lblConLai.setText("Nộp đủ, hết nợ khoản này");
                lblConLai.setForeground(new Color(0x1B7F3B));
            } else {
                lblConLai.setText("Sau khi nộp còn nợ "
                        + CurrencyUtil.tien(conLai));
                lblConLai.setForeground(new Color(0x9A6700));
            }
        } catch (RuntimeException ex) {
            lblConLai.setText(" ");
        }
    }

    private void xacNhan() {
        try {
            getSoTien();
            getNgayNop();
            daXacNhan = true;
            dispose();
        } catch (RuntimeException ex) {
            UiUtil.canhBao(this, ex.getMessage());
        }
    }

    public boolean daXacNhan() {
        return daXacNhan;
    }

    public BigDecimal getSoTien() {
        return CurrencyUtil.docTien(txtSoTien.getText());
    }

    public LocalDate getNgayNop() {
        return CurrencyUtil.docNgay(txtNgayNop.getText());
    }

    public String getHinhThuc() {
        return cbHinhThuc.getSelectedIndex() == 0 ? "TIEN_MAT" : "CHUYEN_KHOAN";
    }

    public String getGhiChu() {
        return txtGhiChu.getText().trim();
    }
}
