package com.bluemoon.view.dialog;

import com.bluemoon.model.CanHo;
import com.bluemoon.util.CurrencyUtil;
import com.bluemoon.view.Form;
import com.bluemoon.view.UiUtil;

import javax.swing.*;
import java.awt.*;

/** Hop thoai them mot can ho vat ly moi (chua co ho nao o). */
public class CanHoDialog extends JDialog {

    private static final String[] MA_LOAI = {CanHo.CAN_HO, CanHo.KIOT, CanHo.PENTHOUSE};

    private final JTextField txtSoCanHo = new JTextField(10);
    private final JSpinner spTang = new JSpinner(new SpinnerNumberModel(1, 1, 30, 1));
    private final JTextField txtDienTich = new JTextField(10);
    private final JComboBox<String> cbLoai =
            new JComboBox<>(new String[]{"Căn hộ", "Kiot", "Penthouse"});

    private final CanHo canHo = new CanHo();
    private boolean daLuu = false;

    public CanHoDialog(Window cha) {
        super(cha, "Thêm căn hộ", ModalityType.APPLICATION_MODAL);

        Form form = new Form();
        form.them("Số căn hộ:", txtSoCanHo);
        form.themGoiY("Ví dụ 1802, K102");
        form.them("Tầng:", spTang);
        form.them("Diện tích (m²):", txtDienTich);
        form.themGoiY("Dùng dấu phẩy cho phần lẻ, ví dụ 75,5");
        form.them("Loại:", cbLoai);

        JButton btnLuu = UiUtil.nutChinh("Lưu");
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
            canHo.setSoCanHo(txtSoCanHo.getText().trim());
            canHo.setTang((Integer) spTang.getValue());
            canHo.setDienTich(CurrencyUtil.docDienTich(txtDienTich.getText()));
            canHo.setLoai(MA_LOAI[cbLoai.getSelectedIndex()]);
            canHo.setTrangThai("TRONG");
            daLuu = true;
            dispose();
        } catch (RuntimeException ex) {
            UiUtil.canhBao(this, ex.getMessage());
        }
    }

    public boolean daLuu() {
        return daLuu;
    }

    public CanHo getCanHo() {
        return canHo;
    }
}
