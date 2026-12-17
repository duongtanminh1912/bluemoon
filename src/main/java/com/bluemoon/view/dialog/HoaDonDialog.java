package com.bluemoon.view.dialog;

import com.bluemoon.model.HoKhau;
import com.bluemoon.model.HoaDonDichVu;
import com.bluemoon.service.KhoanThuService;
import com.bluemoon.util.CurrencyUtil;
import com.bluemoon.view.Form;
import com.bluemoon.view.UiUtil;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

/** Hop thoai nhap hoac sua mot hoa don dien, nuoc, internet. */
public class HoaDonDialog extends JDialog {

    private static final String[] MA_LOAI = {
            HoaDonDichVu.DIEN, HoaDonDichVu.NUOC, HoaDonDichVu.INTERNET};

    private final JComboBox<HoKhau> cbHoKhau = new JComboBox<>();
    private final JComboBox<String> cbLoai =
            new JComboBox<>(new String[]{"Điện", "Nước", "Internet"});
    private final JTextField txtKy = new JTextField(10);
    private final JTextField txtSoTien = new JTextField(14);
    private final JTextField txtNgayThongBao = new JTextField(12);

    private final HoaDonDichVu hoaDon;
    private boolean daLuu = false;

    /** @param kyMacDinh ky dien san khi them moi; null thi lay thang hien tai */
    public HoaDonDialog(Window cha, HoaDonDichVu sanCo, List<HoKhau> dsHo,
                        String kyMacDinh) {
        super(cha, sanCo == null ? "Nhập hóa đơn dịch vụ" : "Sửa hóa đơn dịch vụ",
              ModalityType.APPLICATION_MODAL);

        this.hoaDon = (sanCo == null) ? new HoaDonDichVu() : sanCo;

        for (HoKhau h : dsHo) {
            cbHoKhau.addItem(h);
        }

        Form form = new Form();
        form.them("Hộ gia đình:", cbHoKhau);
        form.them("Loại:", cbLoai);
        form.them("Kỳ:", txtKy);
        form.themGoiY("Dạng năm-tháng, ví dụ 2026-09");
        form.them("Số tiền (đ):", txtSoTien);
        form.them("Ngày thông báo:", txtNgayThongBao);

        if (sanCo == null) {
            txtKy.setText(kyMacDinh != null ? kyMacDinh : KhoanThuService.kyThuHienTai());
            txtNgayThongBao.setText(CurrencyUtil.ngay(LocalDate.now()));
        } else {
            for (int i = 0; i < cbHoKhau.getItemCount(); i++) {
                if (cbHoKhau.getItemAt(i).getId() == sanCo.getHoKhauId()) {
                    cbHoKhau.setSelectedIndex(i);
                    break;
                }
            }
            for (int i = 0; i < MA_LOAI.length; i++) {
                if (MA_LOAI[i].equals(sanCo.getLoai())) {
                    cbLoai.setSelectedIndex(i);
                }
            }
            txtKy.setText(sanCo.getKy());
            txtSoTien.setText(CurrencyUtil.so(sanCo.getSoTien()));
            txtNgayThongBao.setText(CurrencyUtil.ngay(sanCo.getNgayThongBao()));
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
            hoaDon.setHoKhauId(ho.getId());
            hoaDon.setLoai(MA_LOAI[cbLoai.getSelectedIndex()]);
            hoaDon.setKy(txtKy.getText().trim());
            hoaDon.setSoTien(CurrencyUtil.docTien(txtSoTien.getText()));
            hoaDon.setNgayThongBao(CurrencyUtil.docNgay(txtNgayThongBao.getText()));

            daLuu = true;
            dispose();
        } catch (RuntimeException ex) {
            UiUtil.canhBao(this, ex.getMessage());
        }
    }

    public boolean daLuu() {
        return daLuu;
    }

    public HoaDonDichVu getHoaDon() {
        return hoaDon;
    }
}
