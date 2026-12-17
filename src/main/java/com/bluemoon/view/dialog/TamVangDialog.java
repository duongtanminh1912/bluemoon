package com.bluemoon.view.dialog;

import com.bluemoon.model.NhanKhau;
import com.bluemoon.model.TamVang;
import com.bluemoon.util.CurrencyUtil;
import com.bluemoon.view.Form;
import com.bluemoon.view.UiUtil;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

/** Hop thoai dang ky tam vang cho mot nhan khau dang thuong tru. */
public class TamVangDialog extends JDialog {

    private final JComboBox<NhanKhau> cbNhanKhau = new JComboBox<>();
    private final JTextField txtTuNgay  = new JTextField(12);
    private final JTextField txtDenNgay = new JTextField(12);
    private final JTextField txtNoiDen  = new JTextField(24);
    private final JTextField txtLyDo    = new JTextField(24);

    private final TamVang tamVang = new TamVang();
    private boolean daLuu = false;

    /** @param dsNhanKhau chi nen truyen nhung nguoi dang thuong tru */
    public TamVangDialog(Window cha, List<NhanKhau> dsNhanKhau) {
        super(cha, "Đăng ký tạm vắng", ModalityType.APPLICATION_MODAL);

        for (NhanKhau nk : dsNhanKhau) {
            cbNhanKhau.addItem(nk);
        }

        Form form = new Form();
        form.them("Nhân khẩu:", cbNhanKhau);
        form.them("Từ ngày:", txtTuNgay);
        form.them("Đến ngày:", txtDenNgay);
        form.themGoiY("Ngày ghi dạng dd/MM/yyyy");
        form.them("Nơi đến:", txtNoiDen);
        form.them("Lý do:", txtLyDo);
        form.themGoiY("Nhân khẩu sẽ chuyển sang trạng thái Tạm vắng");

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
            NhanKhau nk = (NhanKhau) cbNhanKhau.getSelectedItem();
            if (nk == null) {
                throw new IllegalArgumentException("Chưa chọn nhân khẩu");
            }
            tamVang.setNhanKhauId(nk.getId());
            tamVang.setTuNgay(CurrencyUtil.docNgay(txtTuNgay.getText()));
            tamVang.setDenNgay(CurrencyUtil.docNgay(txtDenNgay.getText()));
            tamVang.setNoiDen(txtNoiDen.getText().trim());
            tamVang.setLyDo(txtLyDo.getText().trim());

            daLuu = true;
            dispose();
        } catch (RuntimeException ex) {
            UiUtil.canhBao(this, ex.getMessage());
        }
    }

    public boolean daLuu() {
        return daLuu;
    }

    public TamVang getTamVang() {
        return tamVang;
    }
}
