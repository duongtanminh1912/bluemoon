package com.bluemoon.view.dialog;

import com.bluemoon.model.HoKhau;
import com.bluemoon.model.TamTru;
import com.bluemoon.util.CurrencyUtil;
import com.bluemoon.view.Form;
import com.bluemoon.view.UiUtil;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

/** Hop thoai dang ky tam tru cho mot nguoi ngoai o nho tai mot ho. */
public class TamTruDialog extends JDialog {

    private final JTextField txtHoTen  = new JTextField(24);
    private final JTextField txtCccd   = new JTextField(16);
    private final JComboBox<HoKhau> cbHoKhau = new JComboBox<>();
    private final JTextField txtTuNgay  = new JTextField(12);
    private final JTextField txtDenNgay = new JTextField(12);
    private final JTextField txtLyDo   = new JTextField(24);

    private final TamTru tamTru = new TamTru();
    private boolean daLuu = false;

    public TamTruDialog(Window cha, List<HoKhau> dsHo) {
        super(cha, "Đăng ký tạm trú", ModalityType.APPLICATION_MODAL);

        for (HoKhau h : dsHo) {
            cbHoKhau.addItem(h);
        }

        Form form = new Form();
        form.them("Họ tên:", txtHoTen);
        form.them("CCCD:", txtCccd);
        form.themGoiY("Đúng 12 chữ số, để trống nếu chưa có");
        form.them("Ở tại hộ:", cbHoKhau);
        form.them("Từ ngày:", txtTuNgay);
        form.them("Đến ngày:", txtDenNgay);
        form.themGoiY("Ngày ghi dạng dd/MM/yyyy");
        form.them("Lý do:", txtLyDo);

        LocalDate homNay = LocalDate.now();
        txtTuNgay.setText(CurrencyUtil.ngay(homNay));
        txtDenNgay.setText(CurrencyUtil.ngay(homNay.plusMonths(6)));

        JButton btnLuu = UiUtil.nutChinh("Đăng ký");
        JButton btnHuy = UiUtil.nut("Huỷ");
        btnLuu.addActionListener(e -> luu());
        btnHuy.addActionListener(e -> dispose());

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(Form.thanhNut(btnLuu, btnHuy), BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(cha);
        getRootPane().setDefaultButton(btnLuu);
    }

    private void luu() {
        try {
            HoKhau ho = (HoKhau) cbHoKhau.getSelectedItem();
            if (ho == null) {
                throw new IllegalArgumentException("Chưa chọn hộ gia đình");
            }
            String cccd = txtCccd.getText().trim();
            if (!cccd.isEmpty() && !cccd.matches("^\\d{12}$")) {
                throw new IllegalArgumentException("CCCD phải gồm đúng 12 chữ số");
            }
            tamTru.setHoTen(txtHoTen.getText().trim());
            tamTru.setCccd(cccd.isEmpty() ? null : cccd);
            tamTru.setHoKhauId(ho.getId());
            tamTru.setTuNgay(CurrencyUtil.docNgay(txtTuNgay.getText()));
            tamTru.setDenNgay(CurrencyUtil.docNgay(txtDenNgay.getText()));
            tamTru.setLyDo(txtLyDo.getText().trim());

            daLuu = true;
            dispose();
        } catch (RuntimeException ex) {
            UiUtil.canhBao(this, ex.getMessage());
        }
    }

    public boolean daLuu() {
        return daLuu;
    }

    public TamTru getTamTru() {
        return tamTru;
    }
}
