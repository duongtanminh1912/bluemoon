package com.bluemoon.view.dialog;

import com.bluemoon.model.BienDongNhanKhau;
import com.bluemoon.model.HoKhau;
import com.bluemoon.model.NhanKhau;
import com.bluemoon.util.CurrencyUtil;
import com.bluemoon.view.Form;
import com.bluemoon.view.UiUtil;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

/** Hop thoai ghi nhan mot bien dong nhan khau. */
public class BienDongDialog extends JDialog {

    private final JComboBox<NhanKhau> cbNhanKhau = new JComboBox<>();
    private final JComboBox<String> cbLoai = new JComboBox<>(new String[]{
            "Chuyển đến", "Chuyển đi", "Sinh", "Tử", "Tách hộ"});
    private final JTextField txtNgay = new JTextField(12);
    private final JComboBox<HoKhau> cbHoMoi = new JComboBox<>();
    private final JTextField txtGhiChu = new JTextField(24);

    private final BienDongNhanKhau bienDong = new BienDongNhanKhau();
    private boolean daLuu = false;

    public BienDongDialog(Window cha, List<NhanKhau> dsNhanKhau, List<HoKhau> dsHo) {
        super(cha, "Ghi nhận biến động nhân khẩu",
              ModalityType.APPLICATION_MODAL);

        for (NhanKhau nk : dsNhanKhau) {
            cbNhanKhau.addItem(nk);
        }
        cbHoMoi.addItem(null);
        for (HoKhau h : dsHo) {
            cbHoMoi.addItem(h);
        }
        cbHoMoi.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> ds, Object giaTri, int chiSo,
                    boolean daChon, boolean coTieuDiem) {
                Object hienThi = (giaTri == null) ? "(không áp dụng)" : giaTri;
                return super.getListCellRendererComponent(
                        ds, hienThi, chiSo, daChon, coTieuDiem);
            }
        });

        Form form = new Form();
        form.them("Nhân khẩu:", cbNhanKhau);
        form.them("Loại biến động:", cbLoai);
        form.them("Ngày biến động:", txtNgay);
        form.them("Hộ mới:", cbHoMoi);
        form.themGoiY("Chỉ cần chọn khi chuyển đến hoặc tách hộ");
        form.them("Ghi chú:", txtGhiChu);

        txtNgay.setText(CurrencyUtil.ngay(LocalDate.now()));

        JButton btnLuu = UiUtil.nutChinh("Ghi nhận");
        JButton btnHuy = UiUtil.nut("Huỷ");
        btnLuu.addActionListener(e -> luu());
        btnHuy.addActionListener(e -> dispose());

        cbLoai.addActionListener(e -> {
            int loai = cbLoai.getSelectedIndex();
            cbHoMoi.setEnabled(loai == 0 || loai == 4);   // chuyển đến, tách hộ
        });
        cbHoMoi.setEnabled(true);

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

            bienDong.setNhanKhauId(nk.getId());
            bienDong.setLoaiBienDong(switch (cbLoai.getSelectedIndex()) {
                case 0  -> BienDongNhanKhau.CHUYEN_DEN;
                case 1  -> BienDongNhanKhau.CHUYEN_DI;
                case 2  -> BienDongNhanKhau.SINH;
                case 3  -> BienDongNhanKhau.TU;
                default -> BienDongNhanKhau.TACH_HO;
            });
            bienDong.setNgayBienDong(CurrencyUtil.docNgay(txtNgay.getText()));
            bienDong.setHoKhauCuId(nk.getHoKhauId());

            HoKhau hoMoi = (HoKhau) cbHoMoi.getSelectedItem();
            bienDong.setHoKhauMoiId(hoMoi == null ? null : hoMoi.getId());
            bienDong.setGhiChu(txtGhiChu.getText().trim());

            daLuu = true;
            dispose();

        } catch (RuntimeException ex) {
            UiUtil.canhBao(this, ex.getMessage());
        }
    }

    public boolean daLuu() {
        return daLuu;
    }

    public BienDongNhanKhau getBienDong() {
        return bienDong;
    }
}
