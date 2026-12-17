package com.bluemoon.view.dialog;

import com.bluemoon.model.HoKhau;
import com.bluemoon.model.PhuongTien;
import com.bluemoon.util.CurrencyUtil;
import com.bluemoon.view.Form;
import com.bluemoon.view.UiUtil;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

/** Hop thoai them hoac sua mot phuong tien. */
public class PhuongTienDialog extends JDialog {

    private final JComboBox<HoKhau> cbHoKhau = new JComboBox<>();
    private final JTextField txtBienSo = new JTextField(16);
    private final JComboBox<String> cbLoaiXe =
            new JComboBox<>(new String[]{"Xe máy", "Ô tô"});
    private final JTextField txtNgayDangKy = new JTextField(12);
    private final JTextField txtNgayNgung  = new JTextField(12);

    private final PhuongTien phuongTien;
    private boolean daLuu = false;

    public PhuongTienDialog(Window cha, PhuongTien sanCo, List<HoKhau> dsHo) {
        super(cha, sanCo == null ? "Đăng ký phương tiện" : "Sửa phương tiện",
              ModalityType.APPLICATION_MODAL);

        this.phuongTien = (sanCo == null) ? new PhuongTien() : sanCo;

        for (HoKhau h : dsHo) {
            cbHoKhau.addItem(h);
        }

        Form form = new Form();
        form.them("Hộ gia đình:", cbHoKhau);
        form.them("Biển số:", txtBienSo);
        form.themGoiY("Ví dụ 29A1-12345 hoặc 30G-888.88");
        form.them("Loại xe:", cbLoaiXe);
        form.them("Ngày đăng ký:", txtNgayDangKy);
        form.them("Ngày ngừng gửi:", txtNgayNgung);
        form.themGoiY("Để trống nếu xe vẫn đang gửi. Ngày ghi dạng dd/MM/yyyy");

        if (sanCo == null) {
            txtNgayDangKy.setText(CurrencyUtil.ngay(LocalDate.now()));
        } else {
            for (int i = 0; i < cbHoKhau.getItemCount(); i++) {
                if (cbHoKhau.getItemAt(i).getId() == sanCo.getHoKhauId()) {
                    cbHoKhau.setSelectedIndex(i);
                    break;
                }
            }
            txtBienSo.setText(sanCo.getBienSo());
            cbLoaiXe.setSelectedIndex(PhuongTien.O_TO.equals(sanCo.getLoaiXe()) ? 1 : 0);
            txtNgayDangKy.setText(CurrencyUtil.ngay(sanCo.getNgayDangKy()));
            txtNgayNgung.setText(CurrencyUtil.ngay(sanCo.getNgayNgung()));
        }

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
            HoKhau ho = (HoKhau) cbHoKhau.getSelectedItem();
            if (ho == null) {
                throw new IllegalArgumentException("Chưa chọn hộ gia đình");
            }
            phuongTien.setHoKhauId(ho.getId());
            phuongTien.setBienSo(txtBienSo.getText());
            phuongTien.setLoaiXe(cbLoaiXe.getSelectedIndex() == 1
                    ? PhuongTien.O_TO : PhuongTien.XE_MAY);
            phuongTien.setNgayDangKy(CurrencyUtil.docNgay(txtNgayDangKy.getText()));
            String ngung = txtNgayNgung.getText().trim();
            phuongTien.setNgayNgung(ngung.isEmpty() ? null : CurrencyUtil.docNgay(ngung));

            daLuu = true;
            dispose();
        } catch (RuntimeException ex) {
            UiUtil.canhBao(this, ex.getMessage());
        }
    }

    public boolean daLuu() {
        return daLuu;
    }

    public PhuongTien getPhuongTien() {
        return phuongTien;
    }
}
