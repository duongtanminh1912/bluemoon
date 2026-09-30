package com.bluemoon.view.dialog;

import com.bluemoon.model.HoKhau;
import com.bluemoon.model.KhoanThu;
import com.bluemoon.util.CurrencyUtil;
import com.bluemoon.view.Form;
import com.bluemoon.view.UiUtil;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Hop thoai ghi nhan mot khoan dong gop tu nguyen.
 *
 * Khac voi thu phi bat buoc: khong co so phai nop de doi chieu, nen o so tien
 * de trong cho nguoi thu go dung so ho dua.
 */
public class DongGopDialog extends JDialog {

    private final JComboBox<KhoanThu> cbKhoanThu = new JComboBox<>();
    private final JTextField txtSoTien  = new JTextField(14);
    private final JTextField txtNgayNop = new JTextField(12);
    private final JComboBox<String> cbHinhThuc =
            new JComboBox<>(new String[]{"Tiền mặt", "Chuyển khoản"});
    private final JTextField txtGhiChu = new JTextField(24);

    private boolean daXacNhan = false;

    public DongGopDialog(Window cha, HoKhau ho, List<KhoanThu> dsTuNguyen) {
        super(cha, "Ghi nhận khoản đóng góp", ModalityType.APPLICATION_MODAL);

        for (KhoanThu kt : dsTuNguyen) {
            cbKhoanThu.addItem(kt);
        }

        Form form = new Form();
        form.themCaDong(UiUtil.nhanDam(
                ho.getSoCanHo() + " — "
                + (ho.getTenChuHo() == null ? "chưa có chủ hộ" : ho.getTenChuHo())));
        form.themCaDong(new JSeparator());
        form.them("Khoản đóng góp:", cbKhoanThu);
        form.them("Số tiền:", txtSoTien);
        form.themGoiY("Hộ đóng bao nhiêu ghi bấy nhiêu, không có định mức");
        form.them("Ngày nộp:", txtNgayNop);
        form.them("Hình thức:", cbHinhThuc);
        form.them("Ghi chú:", txtGhiChu);

        txtNgayNop.setText(CurrencyUtil.ngay(LocalDate.now()));

        JButton btnGhi = UiUtil.nutChinh("Ghi nhận");
        JButton btnHuy = UiUtil.nut("Huỷ");
        btnGhi.addActionListener(e -> xacNhan());
        btnHuy.addActionListener(e -> dispose());

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(Form.thanhNut(btnGhi, btnHuy), BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(cha);
        getRootPane().setDefaultButton(btnGhi);
    }

    private void xacNhan() {
        try {
            if (cbKhoanThu.getSelectedItem() == null) {
                throw new IllegalArgumentException(
                        "Kỳ này chưa có khoản đóng góp tự nguyện nào");
            }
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

    public KhoanThu getKhoanThu() {
        return (KhoanThu) cbKhoanThu.getSelectedItem();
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
